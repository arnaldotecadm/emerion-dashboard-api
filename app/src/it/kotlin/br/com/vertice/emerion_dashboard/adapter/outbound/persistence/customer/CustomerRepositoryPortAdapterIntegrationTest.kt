package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customer

import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerRepositoryPort
import br.com.vertice.emerion_dashboard.domain.customer.Customer
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.Instant
import kotlin.test.assertEquals

/**
 * Exercises `CustomerRepositoryPortAdapter` against a real Postgres instance,
 * covering both the write path (JPA-entity-backed upsert via `save`) and the
 * read path (native-query + projection via `CustomerRepository`).
 */
@SpringBootTest
class CustomerRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var customerRepository: CustomerRepositoryPort
    @MockitoBean private lateinit var userService: UserService

    @BeforeEach
    fun mockCompany() {
        `when`(userService.getCurrentCompanyCnpj()).thenReturn("12345678000199")
    }

    @Test
    fun `saves a customer and reads it back through the native query projection`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        val saved = customerRepository.save(
            Customer.newFromIngestion(
                externalId = 1L,
                cnpjEmpresa = "12345678000199",
                nomeFantasia = "Fantasia 1",
                razaoSocial = "Razao 1",
                cpfCnpj = "12345678900",
                inscricaoEstadual = "IE-1",
                regimeTributario = "Simples",
                bloqueado = false,
                createdAt = null,
                now = now,
            ),
        )

        val found = customerRepository.findById(saved.id!!)

        assertEquals(saved, found)
    }

    @Test
    fun `searches customers with filters through the native query projection`() {
        val now = Instant.parse("2024-01-01T00:00:00Z")
        customerRepository.save(
            Customer.newFromIngestion(
                externalId = 2L,
                cnpjEmpresa = "12345678000199",
                nomeFantasia = "Blocked Customer",
                razaoSocial = "Razao Blocked",
                cpfCnpj = "11111111111",
                inscricaoEstadual = null,
                regimeTributario = null,
                bloqueado = true,
                createdAt = null,
                now = now,
            ),
        )
        customerRepository.save(
            Customer.newFromIngestion(
                externalId = 3L,
                cnpjEmpresa = "12345678000199",
                nomeFantasia = "Active Customer",
                razaoSocial = "Razao Active",
                cpfCnpj = "22222222222",
                inscricaoEstadual = null,
                regimeTributario = null,
                bloqueado = false,
                createdAt = null,
                now = now,
            ),
        )

        val page = customerRepository.findAll(
            pageRequest = PageRequest(page = 0, size = 10),
            bloqueado = false,
            nomeFantasiaContains = "Active",
            cnpjEmpresa = "12345678000199",
        )

        assertEquals(listOf(3L), page.content.map { it.externalId })
    }
}
