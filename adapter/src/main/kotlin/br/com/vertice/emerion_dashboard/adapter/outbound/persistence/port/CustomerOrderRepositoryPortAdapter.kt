package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerOrderRepositoryPort
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerOrderRepository
import org.springframework.data.domain.PageRequest as SpringPageRequest
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class CustomerOrderRepositoryPortAdapter(
    private val repository: CustomerOrderRepository,
    private val userService: UserService,
) : CustomerOrderRepositoryPort {

    override fun findById(id: Long): CustomerOrder? {
        val header = repository.findHeaderProjectionById(id, userService.getCurrentCompanyCnpj()) ?: return null
        val items = repository.findItemsByCustomerOrderIds(listOf(id))
        return header.toDomain(items)
    }

    override fun findByExternalId(externalId: Long): CustomerOrder? =
        repository.findByExternalId(externalId)?.toDomain()

    override fun findAll(
        pageRequest: PageRequest,
        codigoCliente: Int?,
        statusPedido: String?,
        codigoEmpresa: Int?,
        nomeFantasia: String?,
        numeroPedido: Long?,
        period: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
    ): Page<CustomerOrder> {
        val springPageable = SpringPageRequest.of(pageRequest.page, pageRequest.size)
        val headerPage = repository.searchHeaders(
            codigoCliente,
            statusPedido?.takeIf { it.isNotBlank() },
            codigoEmpresa,
            nomeFantasia?.trim()?.takeIf { it.isNotEmpty() }?.let { "%$it%" },
            numeroPedido,
            period?.takeIf { it.isNotBlank() },
            startDate,
            endDate,
            userService.getCurrentCompanyCnpj(),
            springPageable,
        )
        val headerIds = headerPage.content.map { it.id }
        val itemsByHeaderId = if (headerIds.isEmpty()) {
            emptyMap()
        } else {
            repository.findItemsByCustomerOrderIds(headerIds).groupBy { it.customerOrderId }
        }
        val content = headerPage.content.map { header ->
            header.toDomain(itemsByHeaderId[header.id].orEmpty())
        }
        return Page(
            content = content,
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = headerPage.totalElements,
        )
    }

    override fun save(order: CustomerOrder): CustomerOrder {
        val existing = repository.findByExternalId(order.externalId)
        val entity = order.toEntity(existing)
        val saved = repository.save(entity)
        return saved.toDomain()
    }
}
