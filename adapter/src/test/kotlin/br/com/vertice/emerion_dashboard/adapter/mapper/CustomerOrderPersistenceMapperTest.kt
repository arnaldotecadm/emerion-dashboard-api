package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toEntity

import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals

class CustomerOrderPersistenceMapperTest {
    @Test
    fun `maps ufPedido between domain and persistence entity`() {
        val order = CustomerOrder.newFromIngestion(
            externalId = 123,
            cnpjEmpresa = "12345678000199",
            codigoEmpresa = 1,
            codigoCliente = 3206,
            cpfCnpj = null,
            numeroPedido = 456,
            dataPedido = LocalDate.parse("2026-10-11"),
            statusPedido = "ABERTO",
            totalPedidoComImpostos = BigDecimal.ZERO,
            totalPedidoSemImpostos = BigDecimal.ZERO,
            totalIpi = BigDecimal.ZERO,
            totalIcms = BigDecimal.ZERO,
            totalPis = BigDecimal.ZERO,
            totalCofins = BigDecimal.ZERO,
            totalSubstituicaoTributaria = BigDecimal.ZERO,
            totalDescontoIncondicional = BigDecimal.ZERO,
            ufPedido = "SP",
            itens = emptyList(),
            now = Instant.parse("2026-10-11T00:00:00Z"),
        )

        val entity = order.toEntity(null)

        assertEquals("SP", entity.ufPedido)
        assertEquals("SP", entity.toDomain().ufPedido)
    }
}
