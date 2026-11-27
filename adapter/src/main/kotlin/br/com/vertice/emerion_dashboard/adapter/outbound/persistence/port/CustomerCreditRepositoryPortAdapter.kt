package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.domain.customercredit.model.CustomerCredit
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerCreditRepositoryPort
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditPersistenceMapper.toEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerCreditRepository
import org.springframework.stereotype.Component
import java.time.LocalDate
import org.springframework.data.domain.PageRequest as SpringPageRequest

@Component
class CustomerCreditRepositoryPortAdapter(
    private val repository: CustomerCreditRepository,
    private val userService: UserService,
) : CustomerCreditRepositoryPort {

    override fun findById(id: Long): CustomerCredit? =
        repository.findProjectionById(id, userService.getCurrentCompanyCnpj())?.toDomain()

    override fun findByCustomerExternalIdAndDataAndSequencia(
        customerExternalId: Long,
        data: LocalDate,
        sequencia: String
    ): CustomerCredit? =
        repository.findByCustomerExternalIdAndDataAndSequencia(customerExternalId, data, sequencia)
            ?.toDomain()

    override fun findAll(
        pageRequest: PageRequest,
        customerExternalId: Long?,
        tipo: String?,
        cnpjEmpresa: String?,
    ): Page<CustomerCredit> {
        val springPageable = SpringPageRequest.of(pageRequest.page, pageRequest.size)
        val result = repository.search(
            customerExternalId,
            tipo?.takeIf { it.isNotBlank() },
            userService.getCurrentCompanyCnpj(),
            springPageable,
        )
        return Page(
            content = result.content.map { it.toDomain() },
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = result.totalElements,
        )
    }

    override fun save(credit: CustomerCredit): CustomerCredit {
        val existing = credit.sequencia?.let {
            repository.findByCustomerExternalIdAndDataAndSequencia(credit.customerExternalId, credit.data, it)
        }
        val entity = credit.toEntity(existing)
        val saved = repository.save(entity)
        return saved.toDomain()
    }
}
