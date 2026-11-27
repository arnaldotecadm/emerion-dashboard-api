package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.notification

import br.com.vertice.emerion_dashboard.application.outbound.port.NotificationRepositoryPort
import br.com.vertice.emerion_dashboard.domain.notification.model.Notification
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationCategory
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationStatus
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull

@SpringBootTest
@Transactional
class NotificationRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var port: NotificationRepositoryPort

    @Test
    fun `persists notifications with user scoped reads and status updates`() {
        val now = Instant.parse("2026-01-01T00:00:00Z")
        val owner = port.save(Notification.create("owner", "notice", "description", NotificationCategory.SYSTEM, now = now))
        val other = port.save(Notification.create("other", "notice", "description", NotificationCategory.SYSTEM, now = now))

        assertNull(port.findByIdAndUserId(other.id!!, "owner"))
        assertEquals(listOf(owner.id), port.findAll(PageRequest(0, 10), "owner", NotificationStatus.UNREAD, NotificationCategory.SYSTEM).content.map { it.id })
        val updated = port.save(owner.markAsRead(now.plusSeconds(60)))
        assertEquals(owner.id, updated.id)
        assertEquals(NotificationStatus.READ, port.findByIdAndUserId(owner.id!!, "owner")?.status)
        assertEquals(now.plusSeconds(60), port.findByIdAndUserId(owner.id!!, "owner")?.readAt)
    }
}
