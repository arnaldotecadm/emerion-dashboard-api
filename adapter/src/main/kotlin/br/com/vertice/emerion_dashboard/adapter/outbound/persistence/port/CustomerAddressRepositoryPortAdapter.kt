package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.domain.customeraddress.model.CustomerAddress
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerAddressRepositoryPort
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressPersistenceMapper.applyTo
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressPersistenceMapper.toEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerAddressRepository
import org.springframework.data.domain.PageRequest as SpringPageRequest
import org.springframework.stereotype.Component

@Component
class CustomerAddressRepositoryPortAdapter(
    private val repository: CustomerAddressRepository,
    private val userService: UserService,
) : CustomerAddressRepositoryPort {

    override fun findById(id: Long): CustomerAddress? {
        val header = repository.findHeaderProjectionById(id, userService.getCurrentCompanyCnpj()) ?: return null
        val details = repository.findDetailsByCustomerAddressIds(listOf(id))
        return header.toDomain(details)
    }

    override fun findByExternalId(externalId: Long): CustomerAddress? =
        repository.findByExternalId(externalId)?.toDomain()

    override fun findAll(
        pageRequest: PageRequest,
        cpfCnpjContains: String?,
        cnpjEmpresa: String?,
    ): Page<CustomerAddress> {
        val springPageable = SpringPageRequest.of(pageRequest.page, pageRequest.size)
        val headerPage = repository.searchHeaders(
            cpfCnpjContains?.takeIf { it.isNotBlank() },
            userService.getCurrentCompanyCnpj(),
            springPageable,
        )
        val headerIds = headerPage.content.map { it.id }
        val detailsByHeaderId = if (headerIds.isEmpty()) {
            emptyMap()
        } else {
            repository.findDetailsByCustomerAddressIds(headerIds).groupBy { it.customerAddressId }
        }
        val content = headerPage.content.map { header ->
            header.toDomain(detailsByHeaderId[header.id].orEmpty())
        }
        return Page(
            content = content,
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = headerPage.totalElements,
        )
    }

    override fun save(address: CustomerAddress): CustomerAddress {
        val existing = address.id?.let(repository::findById)?.orElse(null)
            ?: repository.findByExternalId(address.externalId)

        val saved = if (existing == null) {
            repository.save(address.toEntity())
        } else {
            address.applyTo(existing)
            // Reuse rows by tipo: (customer_address_id, tipo) is unique and Hibernate inserts before deleting.
            val incomingByTipo = address.enderecos.associateBy { it.tipo }
            existing.enderecos.removeAll { it.tipo !in incomingByTipo }
            val existingByTipo = existing.enderecos.associateBy { it.tipo }
            incomingByTipo.forEach { (tipo, detail) ->
                val current = existingByTipo[tipo]
                if (current != null) detail.applyTo(current) else existing.enderecos.add(detail.toEntity(existing))
            }
            repository.save(existing)
        }
        return saved.toDomain()
    }
}
