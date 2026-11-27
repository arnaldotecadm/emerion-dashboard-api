package br.com.vertice.emerion_dashboard.support

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.parallel.ResourceLock
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

/**
 * Base class for integration tests that need a real PostgreSQL instance
 * (Flyway migrations + JPA repositories). `@ServiceConnection` wires the
 * container into Spring Boot's datasource autoconfiguration automatically,
 * so no manual `spring.datasource.*` properties are needed here.
 *
 * The container outlives individual classes so cached Spring contexts keep
 * their connection. Test data is removed after each class.
 */
@ResourceLock("postgres-integration-database")
@Execution(ExecutionMode.SAME_THREAD)
abstract class PostgresIntegrationTest {

    companion object {
        @ServiceConnection
        @JvmStatic
        val postgres: PostgreSQLContainer<*> =
            PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine")).apply { start() }

        @AfterAll
        @JvmStatic
        fun cleanDatabase() {
            postgres.createConnection("").use { connection ->
                val tables = connection.prepareStatement(
                    """
                    SELECT format('%I.%I', schemaname, tablename)
                    FROM pg_catalog.pg_tables
                    WHERE schemaname = ? AND tablename <> 'flyway_schema_history'
                    """.trimIndent(),
                ).use { statement ->
                    statement.setString(1, "emerion_dashboard")
                    statement.executeQuery().use { result ->
                        buildList {
                            while (result.next()) add(result.getString(1))
                        }
                    }
                }
                if (tables.isNotEmpty()) {
                    connection.createStatement().use { statement ->
                        statement.execute("TRUNCATE TABLE ${tables.joinToString(", ")} RESTART IDENTITY")
                    }
                }
            }
        }

        @JvmStatic
        @DynamicPropertySource
        fun overrideProperties(registry: DynamicPropertyRegistry) {
            // Integration tests spin up a full Spring context without real AWS
            // credentials/network access, so the startup Cognito user sync
            // (CognitoUserStartupSyncRunner) must not run here.
            registry.add("app.cognito-sync.enabled") { "false" }
            // CognitoAdminConfig still creates the AWS client bean at context
            // bootstrap time; provide non-blank dummy credentials so bean
            // construction succeeds without depending on real secrets.
            registry.add("app.aws.access-key-id") { "test-access-key" }
            registry.add("app.aws.secret-access-key") { "test-secret-key" }
        }
    }
}
