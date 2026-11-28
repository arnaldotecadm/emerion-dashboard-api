package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.dashboard

import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.application.outbound.port.DashboardRepositoryPort
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import java.math.BigDecimal
import java.time.LocalDate
import javax.sql.DataSource
import kotlin.test.assertEquals

@SpringBootTest
class DashboardTotalsIntegrationTest(
    @Autowired private val dashboardRepository: DashboardRepositoryPort,
    @Autowired private val dataSource: DataSource,
) : PostgresIntegrationTest() {
    @MockitoBean
    private lateinit var userService: UserService

    @BeforeEach
    fun setUp() {
        `when`(userService.getCurrentCompanyCnpj()).thenReturn("trends-tenant")
    }

    @Test
    fun `counts distinct matching customers and sellers without changing order totals`() {
        dataSource.connection.use { connection ->
            connection.createStatement().use { statement ->
                statement.execute(
                    """
                    insert into emerion_dashboard.customer
                        (id, external_id, nome_fantasia, razao_social, cpf_cnpj, cnpj_empresa)
                    values
                        (301, 1001, 'A', 'A', '1', 'trends-tenant'),
                        (302, 1002, 'B', 'B', '2', 'trends-tenant'),
                        (303, 1003, 'C', 'C', '3', 'other-tenant')
                    """.trimIndent(),
                )
                statement.execute(
                    """
                    insert into emerion_dashboard.vendedor (id, external_id, nome, cnpj_empresa)
                    values (401, 41, 'A', 'trends-tenant'), (402, 42, 'B', 'other-tenant')
                    """.trimIndent(),
                )
                statement.execute(
                    """
                    insert into emerion_dashboard.customer_order
                        (external_id, numero_pedido, codigo_cliente, vendedor_external_id,
                         data_pedido, total_pedido_com_impostos, cnpj_empresa)
                    values
                        (1, 1, 301, 41, '2000-01-01', 10, 'trends-tenant'),
                        (2, 2, 301, 41, '2024-01-01', 20, 'trends-tenant'),
                        (3, 3, 302, null, '2024-06-01', 30, 'trends-tenant'),
                        (4, 4, 999, 999, '2024-07-01', 40, 'trends-tenant'),
                        (5, 5, 303, 42, '2024-12-31', 50, 'trends-tenant'),
                        (6, 6, 302, 41, '1999-12-31', 60, 'trends-tenant'),
                        (7, 7, 301, 41, '2024-01-01', 999, 'other-tenant')
                    """.trimIndent(),
                )
            }
        }

        fun assertTotals(start: String?, end: String?, orders: Int, customers: Int, sellers: Int, total: String) {
            val result = dashboardRepository.getDashboardTotais(
                years = null,
                startDate = start?.let(LocalDate::parse),
                endDate = end?.let(LocalDate::parse),
            )
            assertEquals(orders, result.quantidadePedidos)
            assertEquals(customers, result.quantidadeClientes)
            assertEquals(sellers, result.quantidadeVendedores)
            assertEquals(0, BigDecimal(total).compareTo(result.totalFaturado))
        }

        assertTotals("2000-01-01", "9999-12-31", 5, 2, 1, "150")
        assertTotals("2024-01-01", "2024-12-31", 4, 2, 1, "140")
        assertTotals(null, null, 6, 2, 1, "210")
        assertTotals("1980-01-01", "1980-12-31", 0, 0, 0, "0")

        val monthly = dashboardRepository.getDashboardMonthlyTrends(
            years = null,
            startDate = LocalDate.parse("2000-01-01"),
            endDate = LocalDate.parse("9999-12-31"),
        )
        assertEquals(96_000, monthly.size)
        assertEquals("2000-01", monthly.first().yearMonth)
        assertEquals("9999-12", monthly.last().yearMonth)
        assertEquals(1, monthly.first().customerOrders)
        assertEquals(4, monthly.sumOf { it.customerOrders } - monthly.first().customerOrders)
    }
}
