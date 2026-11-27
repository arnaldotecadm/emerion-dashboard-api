package br.com.vertice.emerion_dashboard.infrastructure.persistence.customerorder

import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrderItem
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerOrderRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals

/**
 * Exercises `CustomerOrderRepositoryPortAdapter` against a real Postgres
 * instance, covering both the write path (JPA-entity-backed upsert via
 * `save`) and the read path (header + item native-query projections via
 * `CustomerOrderRepository`).
 */
@SpringBootTest
class CustomerOrderRepositoryAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var customerOrderRepository: CustomerOrderRepositoryPort
    @MockitoBean private lateinit var userService: UserService

    @BeforeEach
    fun mockCompany() {
        `when`(userService.getCurrentCompanyCnpj()).thenReturn("12345678000199")
    }

    private fun item(produto: String, seqRe2: Int) = CustomerOrderItem(
        codEmp = 1,
        dteres = LocalDate.parse("2024-01-01"),
        numres = "order-test",
        produto = produto,
        descricao = "Descricao $produto",
        quantidade = BigDecimal("2.0000"),
        valorUnitario = BigDecimal("10.0000"),
        valorTotal = BigDecimal("20.0000"),
        seqRe2 = seqRe2,
    )

    @Test
    fun `saves a customer order and reads it back through the native query projections`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        val saved = customerOrderRepository.save(
            CustomerOrder.newFromIngestion(
                externalId = 1L,
                cnpjEmpresa = "12345678000199",
                codigoEmpresa = 1,
                codigoCliente = 1,
                cpfCnpj = null,
                numeroPedido = 1L,
                dataPedido = LocalDate.parse("2024-01-01"),
                statusPedido = "ABERTO",
                totalPedidoComImpostos = BigDecimal("100.0000"),
                totalPedidoSemImpostos = BigDecimal("90.0000"),
                totalIpi = BigDecimal("5.0000"),
                totalIcms = BigDecimal("0.0000"),
                totalPis = BigDecimal("0.0000"),
                totalCofins = BigDecimal("0.0000"),
                totalSubstituicaoTributaria = BigDecimal("95.0000"),
                totalDescontoIncondicional = BigDecimal("0.0000"),
                ufPedido = "SP",
                itens = listOf(item("1.1.1", 1), item("1.1.2", 2)),
                now = now,
            ),
        )

        val found = customerOrderRepository.findById(saved.id!!)

        assertEquals(saved, found)
        assertEquals("SP", found?.ufPedido)
    }

    @Test
    fun `searches customer orders with filters through the native query projections`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        customerOrderRepository.save(
            CustomerOrder.newFromIngestion(
                externalId = 2L,
                cnpjEmpresa = "12345678000199",
                codigoEmpresa = 2,
                codigoCliente = 2,
                cpfCnpj = null,
                numeroPedido = 2L,
                dataPedido = LocalDate.parse("2024-01-01"),
                statusPedido = "FECHADO",
                totalPedidoComImpostos = BigDecimal("10.0000"),
                totalPedidoSemImpostos = BigDecimal("10.0000"),
                totalIpi = BigDecimal("0.0000"),
                totalIcms = BigDecimal("0.0000"),
                totalPis = BigDecimal("0.0000"),
                totalCofins = BigDecimal("0.0000"),
                totalSubstituicaoTributaria = BigDecimal("10.0000"),
                totalDescontoIncondicional = BigDecimal("0.0000"),
                itens = listOf(item("2.1.1", 1)),
                now = now,
            ),
        )
        customerOrderRepository.save(
            CustomerOrder.newFromIngestion(
                externalId = 3L,
                cnpjEmpresa = "12345678000199",
                codigoEmpresa = 3,
                codigoCliente = 3,
                cpfCnpj = null,
                numeroPedido = 3L,
                dataPedido = LocalDate.parse("2024-01-01"),
                statusPedido = "ABERTO",
                totalPedidoComImpostos = BigDecimal("10.0000"),
                totalPedidoSemImpostos = BigDecimal("10.0000"),
                totalIpi = BigDecimal("0.0000"),
                totalIcms = BigDecimal("0.0000"),
                totalPis = BigDecimal("0.0000"),
                totalCofins = BigDecimal("0.0000"),
                totalSubstituicaoTributaria = BigDecimal("10.0000"),
                totalDescontoIncondicional = BigDecimal("0.0000"),
                itens = listOf(item("3.1.1", 1)),
                now = now,
            ),
        )

        val page = customerOrderRepository.findAll(
            pageRequest = PageRequest(page = 0, size = 10),
            codigoCliente = 3,
            statusPedido = "ABERTO",
            codigoEmpresa = 3,
        )

        assertEquals(listOf(3L), page.content.map { it.externalId })

        val byFragment = customerOrderRepository.findAll(
            pageRequest = PageRequest(page = 0, size = 10),
            codigoCliente = null,
            statusPedido = null,
            codigoEmpresa = null,
            numeroPedido = 3L,
        )
        assertEquals(listOf(3L), byFragment.content.map { it.externalId })
        assertEquals(1L, byFragment.totalElements)
    }

    @Test
    fun `re-ingesting the same order upserts its items by seqRe2 instead of failing`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        val later = Instant.parse("2024-02-01T00:00:00Z")
        val firstSave = customerOrderRepository.save(
            CustomerOrder.newFromIngestion(
                externalId = 4L,
                cnpjEmpresa = "12345678000199",
                codigoEmpresa = 4,
                codigoCliente = 4,
                cpfCnpj = null,
                numeroPedido = 4L,
                dataPedido = LocalDate.parse("2024-01-01"),
                statusPedido = "ABERTO",
                totalPedidoComImpostos = BigDecimal("10.0000"),
                totalPedidoSemImpostos = BigDecimal("10.0000"),
                totalIpi = BigDecimal("0.0000"),
                totalIcms = BigDecimal("0.0000"),
                totalPis = BigDecimal("0.0000"),
                totalCofins = BigDecimal("0.0000"),
                totalSubstituicaoTributaria = BigDecimal("10.0000"),
                totalDescontoIncondicional = BigDecimal("0.0000"),
                itens = listOf(item("4.1.1", 1), item("4.1.2", 2)),
                now = now,
            ),
        )

        val existing = customerOrderRepository.findByExternalId(4L)!!
        val resaved = customerOrderRepository.save(
            existing.mergeFromIngestion(
                codigoEmpresa = existing.codigoEmpresa,
                codigoCliente = existing.codigoCliente,
                cnpjEmpresa = existing.cnpjEmpresa,
                cpfCnpj = null,
                numeroPedido = existing.numeroPedido,
                dataPedido = existing.dataPedido,
                statusPedido = "FATURADO",
                totalPedidoComImpostos = existing.totalPedidoComImpostos,
                totalPedidoSemImpostos = existing.totalPedidoSemImpostos,
                totalIpi = existing.totalIpi,
                totalIcms = existing.totalIcms,
                totalPis = existing.totalPis,
                totalCofins = existing.totalCofins,
                totalSubstituicaoTributaria = existing.totalSubstituicaoTributaria,
                totalDescontoIncondicional = existing.totalDescontoIncondicional,
                // Same seqRe2 keys as before (upserted), same produto repeated
                // across two lines (only distinguishable by seqRe2), plus one
                // brand-new line.
                itens = listOf(
                    item("4.1.1", 1).copy(descricao = "Updated"),
                    item("4.1.1", 2),
                    item("4.1.3", 3),
                ),
                now = later,
            ),
        )

        val found = customerOrderRepository.findById(resaved.id!!)!!
        assertEquals(firstSave.id, resaved.id)
        assertEquals("FATURADO", found.statusPedido)
        assertEquals(3, found.itens.size)
        assertEquals(setOf(1, 2, 3), found.itens.map { it.seqRe2 }.toSet())
        assertEquals("Updated", found.itens.single { it.seqRe2 == 1 }.descricao)
    }
}
