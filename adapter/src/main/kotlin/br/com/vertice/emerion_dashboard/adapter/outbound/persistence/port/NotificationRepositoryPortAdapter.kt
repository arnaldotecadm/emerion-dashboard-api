package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.domain.notification.model.Notification
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationCategory
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationStatus
import br.com.vertice.emerion_dashboard.application.outbound.port.NotificationRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.adapter.mapper.NotificationPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.NotificationPersistenceMapper.toEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.NotificationRepository
import org.springframework.data.domain.PageRequest as SpringPageRequest
import org.springframework.stereotype.Component

@Component
class NotificationRepositoryPortAdapter(
    private val repository: NotificationRepository,
) : NotificationRepositoryPort {

    override fun findByIdAndUserId(id: Long, userId: String): Notification? =
        repository.findProjectionByIdAndUserId(id, userId)?.toDomain()

    override fun findAll(
        pageRequest: PageRequest,
        userId: String,
        status: NotificationStatus?,
        category: NotificationCategory?,
    ): Page<Notification> {
        val springPageable = SpringPageRequest.of(pageRequest.page, pageRequest.size)
        val result = repository.search(
            userId,
            status?.name,
            category?.name,
            springPageable,
        )
        return Page(
            content = result.content.map { it.toDomain() },
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = result.totalElements,
        )
    }

    override fun save(notification: Notification): Notification {
        val existing = notification.id?.let { repository.findById(it).orElse(null) }
        val entity = notification.toEntity(existing)
        val saved = repository.save(entity)
        return saved.toDomain()
    }
}
