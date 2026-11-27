package br.com.vertice.emerion_dashboard.application.outbound.port

import br.com.vertice.emerion_dashboard.domain.customercredit.model.CustomerCredit
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import java.time.LocalDate

interface CustomerCreditRepositoryPort {
    fun findById(id: Long): CustomerCredit?

    /** Looks up an existing entry by customer, date, and sequence. */
    fun findByCustomerExternalIdAndDataAndSequencia(customerExternalId: Long, data: LocalDate, sequencia: String): CustomerCredit?

    fun findAll(
        pageRequest: PageRequest,
        customerExternalId: Long?,
        tipo: String?,
        cnpjEmpresa: String?,
    ): Page<CustomerCredit>

    /** Insert or update (by customerExternalId, data, and sequencia when present) and return the persisted entry. */
    fun save(credit: CustomerCredit): CustomerCredit
}
