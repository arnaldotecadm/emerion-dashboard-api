package br.com.vertice.emerion_dashboard.application.outbound.port

import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import java.time.LocalDate

interface CustomerOrderRepositoryPort {
    fun findById(id: Long): CustomerOrder?

    fun findByExternalId(externalId: Long): CustomerOrder?

    @Suppress("kotlin:S107")
    fun findAll(
        pageRequest: PageRequest,
        codigoCliente: Int?,
        statusPedido: String?,
        codigoEmpresa: Int?,
        nomeFantasia: String? = null,
        numeroPedido: Long? = null,
        period: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
    ): Page<CustomerOrder>

    /** Insert or update (by externalId), upserting line items by seqRe2, and return the persisted order. */
    fun save(order: CustomerOrder): CustomerOrder
}
