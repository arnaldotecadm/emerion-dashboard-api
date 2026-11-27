package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.notification

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationStatusJpa
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port.NotificationRepositoryPortAdapter
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.NotificationProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.NotificationRepository
import br.com.vertice.emerion_dashboard.domain.notification.model.Notification
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationCategory
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationStatus
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest as SpringPageRequest
import java.time.Instant
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NotificationRepositoryPortAdapterTest {
    private val repository = mockk<NotificationRepository>()
    private val adapter = NotificationRepositoryPortAdapter(repository)
    private val now = Instant.parse("2026-01-01T00:00:00Z")

    @Test
    fun `reads use user scope and translate filters and projections`() {
        val projection = mockk<NotificationProjection>(relaxed = true)
        every { projection.status } returns "READ"
        every { projection.category } returns "INGESTION"
        every { projection.priority } returns "HIGH"
        every { projection.createdAt } returns now
        every { projection.updatedAt } returns now
        every { repository.findProjectionByIdAndUserId(7, "other") } returns null
        every { repository.search("owner", "READ", "INGESTION", SpringPageRequest.of(0, 10)) } returns
            PageImpl(listOf(projection))

        assertNull(adapter.findByIdAndUserId(7, "other"))
        val result = adapter.findAll(PageRequest(0, 10), "owner", NotificationStatus.READ, NotificationCategory.INGESTION)
        assertEquals(NotificationStatus.READ, result.content.single().status)
        assertEquals(NotificationCategory.INGESTION, result.content.single().category)
        verify(exactly = 1) { repository.findProjectionByIdAndUserId(7, "other") }
        verify(exactly = 1) { repository.search("owner", "READ", "INGESTION", SpringPageRequest.of(0, 10)) }
    }

    @Test
    fun `saving a status update preserves the existing identity`() {
        val original = Notification.create("owner", "name", "description", NotificationCategory.SYSTEM, now = now)
            .copy(id = 7L)
        val savedEntity = slot<NotificationJpaEntity>()
        every { repository.findById(7L) } returns Optional.of(NotificationJpaEntity(id = 7L))
        every { repository.save(capture(savedEntity)) } answers { savedEntity.captured }

        val result = adapter.save(original.markAsRead(now.plusSeconds(60)))

        assertEquals(7L, savedEntity.captured.id)
        assertEquals(NotificationStatusJpa.READ, savedEntity.captured.status)
        assertEquals(NotificationStatus.READ, result.status)
        assertEquals(now.plusSeconds(60), result.readAt)
    }
}
