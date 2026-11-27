package br.com.vertice.emerion_dashboard.infrastructure.persistence.customercredit

import br.com.vertice.emerion_dashboard.domain.customercredit.model.CustomerCredit
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerCreditRepositoryPort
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
 * Exercises `CustomerCreditRepositoryPortAdapter` against a real Postgres
 * instance, covering both the write path (JPA-entity-backed upsert via
 * `save`) and the read path (native-query + projection via
 * `CustomerCreditRepository`).
 */
@SpringBootTest
class CustomerCreditRepositoryAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var customerCreditRepository: CustomerCreditRepositoryPort
    @MockitoBean private lateinit var userService: UserService

    @BeforeEach
    fun mockCompany() {
        `when`(userService.getCurrentCompanyCnpj()).thenReturn("12345678000199")
    }

    @Test
    fun `saves a customer credit entry and reads it back through the native query projection`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        val saved = customerCreditRepository.save(
            CustomerCredit.newFromIngestion(
                customerExternalId = 1L,
                cnpjEmpresa = "12345678000199",
                sequencia = "1",
                data = LocalDate.now(),
                dataPedido = LocalDate.now(),
                valorUtilizado = BigDecimal("10.0000"),
                valorTotal = BigDecimal("100.0000"),
                saldo = BigDecimal("90.0000"),
                situacao = "ATIVO",
                tipo = "ENTRADA",
                now = now,
            ),
        )

        val found = customerCreditRepository.findById(saved.id!!)

        assertEquals(saved, found)
    }

    @Test
    fun `searches customer credit entries with filters through the native query projection`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        customerCreditRepository.save(
            CustomerCredit.newFromIngestion(
                customerExternalId = 2L,
                cnpjEmpresa = "12345678000198",
                sequencia = "1",
                data = LocalDate.now(),
                dataPedido = null,
                valorUtilizado = BigDecimal("5.0000"),
                valorTotal = BigDecimal("50.0000"),
                saldo = BigDecimal("45.0000"),
                situacao = null,
                tipo = "SAIDA",
                now = now,
            ),
        )
        customerCreditRepository.save(
            CustomerCredit.newFromIngestion(
                customerExternalId = 3L,
                cnpjEmpresa = "12345678000199",
                sequencia = "1",
                data = LocalDate.now(),
                dataPedido = null,
                valorUtilizado = BigDecimal("5.0000"),
                valorTotal = BigDecimal("50.0000"),
                saldo = BigDecimal("45.0000"),
                situacao = null,
                tipo = "ENTRADA",
                now = now,
            ),
        )

        val page = customerCreditRepository.findAll(
            pageRequest = PageRequest(page = 0, size = 10),
            customerExternalId = 3L,
            tipo = "ENTRADA",
            cnpjEmpresa = "12345678000199",
        )

        assertEquals(listOf(3L), page.content.map { it.customerExternalId })
    }
}
