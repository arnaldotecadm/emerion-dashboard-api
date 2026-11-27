package br.com.vertice.emerion_dashboard.application.customerorder.query

import br.com.vertice.emerion_dashboard.application.customerorder.query.model.ListCustomerOrdersQuery
import br.com.vertice.emerion_dashboard.domain.exception.CustomerOrderNotFoundException
import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerOrderRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomerOrderQueryService(
    private val customerOrderRepository: CustomerOrderRepositoryPort,
) {

    @Transactional(readOnly = true)
    fun getById(id: Long): CustomerOrder =
        customerOrderRepository.findById(id) ?: throw CustomerOrderNotFoundException(id)

    @Transactional(readOnly = true)
    fun list(query: ListCustomerOrdersQuery): Page<CustomerOrder> =
        customerOrderRepository.findAll(
            pageRequest = PageRequest(page = query.page, size = query.size),
            codigoCliente = query.codigoCliente,
            statusPedido = query.statusPedido,
            codigoEmpresa = query.codigoEmpresa,
            nomeFantasia = query.nomeFantasia,
            numeroPedido = query.numeroPedido,
            period = query.period,
            startDate = query.startDate,
            endDate = query.endDate,
        )
}
