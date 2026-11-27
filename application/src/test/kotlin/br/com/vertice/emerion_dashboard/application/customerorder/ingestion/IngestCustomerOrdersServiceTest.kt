package br.com.vertice.emerion_dashboard.application.customerorder.ingestion

import br.com.vertice.emerion_dashboard.application.config.SQSProducer
import br.com.vertice.emerion_dashboard.application.customerorder.ingestion.model.IngestBatchCommand
import br.com.vertice.emerion_dashboard.application.customerorder.ingestion.model.IngestCustomerOrderCommand
import br.com.vertice.emerion_dashboard.application.customerorder.ingestion.model.IngestCustomerOrderItemCommand
import br.com.vertice.emerion_dashboard.application.notification.creation.CreateNotificationUseCase
import br.com.vertice.emerion_dashboard.application.notification.creation.model.CreateNotificationCommand
import br.com.vertice.emerion_dashboard.domain.cognitouser.model.CognitoUser
import br.com.vertice.emerion_dashboard.application.outbound.port.CognitoUserRepositoryPort
import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrder
import br.com.vertice.emerion_dashboard.domain.customerorder.model.CustomerOrderItem
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerOrderRepositoryPort
import br.com.vertice.emerion_dashboard.domain.ingestion.IngestOutcome
import br.com.vertice.emerion_dashboard.domain.notification.model.Notification
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationCategory
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.assertEquals

class IngestCustomerOrdersServiceTest {

    private val fixedClock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC)
    private val customerOrderRepository = mockk<CustomerOrderRepositoryPort>()
    private val cognitoUserRepository = mockk<CognitoUserRepositoryPort>()
    private val createNotificationUseCase = mockk<CreateNotificationUseCase>()
    private val sqsProducer = mockk<SQSProducer>(relaxed = true)
    private val service = IngestCustomerOrdersService(
        customerOrderRepository = customerOrderRepository,
        cognitoUserRepository = cognitoUserRepository,
        createNotificationUseCase = createNotificationUseCase,
        clock = fixedClock,
        sqsProducer = sqsProducer,
        ""
    )

    private fun itemCommand(produto: String) = IngestCustomerOrderItemCommand(
        codEmp = 1,
        dteres = LocalDate.parse("2025-06-01"),
        numres = "NUM-TEST",
        produto = produto,
        descricao = "Produto de teste",
        quantidade = BigDecimal("2"),
        valorUnitario = BigDecimal("10.00"),
        valorTotal = BigDecimal("20.00"),
        seqRe2 = 1,
    )

    private fun orderCommand(externalId: Long, itens: List<IngestCustomerOrderItemCommand>) =
        IngestCustomerOrderCommand(
            externalId = externalId,
            cnpjEmpresa = "12345678000100",
            codigoEmpresa = 1,
            codigoCliente = 100,
            cpfCnpj = null,
            numeroPedido = 1L,
            tipoPedido = "NORMAL",
            dataPedido = LocalDate.parse("2025-06-01"),
            statusPedido = "FATURADO",
            totalPedidoComImpostos = BigDecimal("20.00"),
            totalPedidoSemImpostos = BigDecimal("20.00"),
            totalIpi = BigDecimal.ZERO,
            totalIcms = BigDecimal.ZERO,
            totalPis = BigDecimal.ZERO,
            totalCofins = BigDecimal.ZERO,
            totalSubstituicaoTributaria = BigDecimal.ZERO,
            totalDescontoIncondicional = BigDecimal.ZERO,
            itens = itens,
            ufPedido = "SP",
        )

    @Test
    fun `creates a new order and creates notifications for active users`() {
        every { customerOrderRepository.findByExternalId(1L,) } returns null
        val savedSlot = slot<CustomerOrder>()
        every { customerOrderRepository.save(capture(savedSlot)) } answers { savedSlot.captured.copy(id = 1L) }
        every { cognitoUserRepository.findAll() } returns listOf(
            cognitoUser(sub = "active-1", enabled = true),
            cognitoUser(sub = "inactive-1", enabled = false),
            cognitoUser(sub = "active-2", enabled = true),
        )
        every { createNotificationUseCase.create(any()) } answers {
            Notification.create(
                userId = firstArg<CreateNotificationCommand>().userId,
                name = "n",
                description = "d",
                category = NotificationCategory.INGESTION,
                now = Instant.parse("2026-01-01T00:00:00Z"),
            )
        }

        val result = service.ingest(
            IngestBatchCommand(
                batchId = "batch-1",
                items = listOf(orderCommand(1L, listOf(itemCommand("1.1.1")))),
            ),
        )

        assertEquals(1, result.totalReceived)
        assertEquals(1, result.totalSucceeded)
        assertEquals(0, result.totalFailed)
        assertEquals(IngestOutcome.QUEUED, result.results.single().outcome)
    }

    @Test
    fun `updates an existing order when externalId is already known (idempotent re-run)`() {
        val existing = CustomerOrder(
            id = 42L,
            externalId = 2L,
            codigoEmpresa = 1,
            codigoCliente = 100,
            cnpjEmpresa = "12345678000100",
            cpfCnpj = null,
            numeroPedido = 2L,
            tipoPedido = "NORMAL",
            dataPedido = LocalDate.parse("2025-01-01"),
            statusPedido = "ABERTO",
            totalPedidoComImpostos = BigDecimal("10.00"),
            totalPedidoSemImpostos = BigDecimal("10.00"),
            totalIpi = BigDecimal.ZERO,
            totalIcms = BigDecimal.ZERO,
            totalPis = BigDecimal.ZERO,
            totalCofins = BigDecimal.ZERO,
            totalSubstituicaoTributaria = BigDecimal.ZERO,
            totalDescontoIncondicional = BigDecimal.ZERO,
            itens = listOf(
                CustomerOrderItem(
                    codEmp = 1,
                    dteres = LocalDate.parse("2025-01-01"),
                    numres = "NUM-2",
                    produto = "1.1.1",
                    descricao = "Old",
                    quantidade = BigDecimal.ONE,
                    valorUnitario = BigDecimal.TEN,
                    valorTotal = BigDecimal.TEN,
                    seqRe2 = 1,
                ),
            ),
            createdAt = Instant.parse("2025-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
        )
        every { customerOrderRepository.findByExternalId(2L,) } returns existing
        every { customerOrderRepository.save(any()) } answers { firstArg() }
        every { cognitoUserRepository.findAll() } returns listOf(cognitoUser(sub = "active-1", enabled = true))

        val result = service.ingest(
            IngestBatchCommand(
                batchId = "batch-2",
                items = listOf(orderCommand(2L, listOf(itemCommand("1.1.1"), itemCommand("2.2.2")))),
            ),
        )

        assertEquals(IngestOutcome.QUEUED, result.results.single().outcome)
    }

    @Test
    fun `records a failure for one item without aborting the rest of the batch`() {
        every { customerOrderRepository.findByExternalId(3L,) } returns null
        every { customerOrderRepository.findByExternalId(4L,) } throws RuntimeException("db down")
        every { customerOrderRepository.save(any()) } answers { firstArg<CustomerOrder>().copy(id = 1L) }
        every { cognitoUserRepository.findAll() } returns emptyList()

        val result = service.ingest(
            IngestBatchCommand(
                batchId = "batch-3",
                items = listOf(
                    orderCommand(3L, listOf(itemCommand("1.1.1"))),
                    orderCommand(4L, listOf(itemCommand("1.1.1"))),
                ),
            ),
        )

        assertEquals(2, result.totalReceived)
    }

    @Test
    fun `ingestSingle creates a new order when externalId is not known yet`() {
        every { customerOrderRepository.findByExternalId(5L,) } returns null
        val savedSlot = slot<CustomerOrder>()
        every { customerOrderRepository.save(capture(savedSlot)) } answers { savedSlot.captured.copy(id = 1L) }
        every { cognitoUserRepository.findAll() } returns emptyList()

        val result = service.ingestSingle(orderCommand(5L, listOf(itemCommand("1.1.1"))))

        assertEquals(IngestOutcome.CREATED, result.outcome)
        assertEquals(5L, result.externalId)
        assertEquals("SP", savedSlot.captured.ufPedido)
        verify(exactly = 1) { customerOrderRepository.save(any()) }
    }

    @Test
    fun `ingestSingle reports a failure without throwing when the item fails`() {
        every { customerOrderRepository.findByExternalId(6L,) } throws RuntimeException("db down")
        every { cognitoUserRepository.findAll() } returns emptyList()

        val result = service.ingestSingle(orderCommand(6L, listOf(itemCommand("1.1.1"))))

        assertEquals(IngestOutcome.FAILED, result.outcome)
        assertEquals("db down", result.errorMessage)
    }

    private fun cognitoUser(sub: String, enabled: Boolean) = CognitoUser(
        id = null,
        sub = sub,
        username = sub,
        email = null,
        enabled = enabled,
        cnpjEmpresa = "",
        groups = emptyList(),
        lastSyncedAt = Instant.parse("2026-01-01T00:00:00Z"),
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
    )
}
