package br.com.vertice.emerion_dashboard.support

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest
class PostgresIntegrationTestCleanupTest : PostgresIntegrationTest() {
    @Test
    fun `cleanup removes related data and resets identities without removing flyway history`() {
        postgres.createConnection("").use { connection ->
            connection.createStatement().use { statement ->
                val historyCount = statement.executeQuery(
                    "SELECT count(*) FROM emerion_dashboard.flyway_schema_history",
                ).use { result ->
                    result.next()
                    result.getLong(1)
                }

                @SpringBootTest
                abstract class PostgresIntegrationIsolationCheck : PostgresIntegrationTest() {
                    @Test
                    fun `another test class leaves no committed rows behind`() {
                        postgres.createConnection("").use { connection ->
                            connection.createStatement().use { statement ->
                                statement.executeQuery(
                                    "SELECT count(*) FROM emerion_dashboard.customer_address WHERE external_id = 987654",
                                ).use { result ->
                                    result.next()
                                    assertEquals(0L, result.getLong(1))
                                }
                                statement.executeUpdate(
                                    """
                                    INSERT INTO emerion_dashboard.customer_address (external_id, cnpj_empresa)
                                    VALUES (987654, '12345678000199')
                                    """.trimIndent(),
                                )
                            }
                        }
                    }
                }

                class PostgresIntegrationIsolationFirstTest : PostgresIntegrationIsolationCheck()

                class PostgresIntegrationIsolationSecondTest : PostgresIntegrationIsolationCheck()
                assertTrue(historyCount > 0)

                val parentId = statement.executeQuery(
                    """
                    INSERT INTO emerion_dashboard.customer_address (external_id, cnpj_empresa)
                    VALUES (12345, '12345678000199') RETURNING id
                    """.trimIndent(),
                ).use { result ->
                    result.next()
                    result.getLong(1)
                }
                statement.executeUpdate(
                    """
                    INSERT INTO emerion_dashboard.customer_address_detail (customer_address_id, tipo)
                    VALUES ($parentId, 'MAIN')
                    """.trimIndent(),
                )

                cleanDatabase()

                for (table in listOf("customer_address", "customer_address_detail")) {
                    statement.executeQuery("SELECT count(*) FROM emerion_dashboard.$table").use { result ->
                        result.next()
                        assertEquals(0L, result.getLong(1))
                    }
                }
                statement.executeQuery("SELECT count(*) FROM emerion_dashboard.flyway_schema_history").use { result ->
                    result.next()
                    assertEquals(historyCount, result.getLong(1))
                }
                statement.executeQuery(
                    """
                    INSERT INTO emerion_dashboard.customer_address (external_id, cnpj_empresa)
                    VALUES (12345, '12345678000199') RETURNING id
                    """.trimIndent(),
                ).use { result ->
                    result.next()
                    assertEquals(1L, result.getLong(1))
                }
            }
        }
    }
}
