package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationCategoryJpa
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationPriorityJpa
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationStatusJpa
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.NotificationProjection
import br.com.vertice.emerion_dashboard.domain.notification.model.Notification
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationCategory
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationPriority
import br.com.vertice.emerion_dashboard.domain.notification.model.NotificationStatus

object NotificationPersistenceMapper {

    /** Read path: native-query projection -> domain model. */
    fun NotificationProjection.toDomain(): Notification =
        Notification(
            id = id,
            userId = userId,
            name = name,
            description = description,
            status = NotificationStatus.valueOf(status),
            category = NotificationCategory.valueOf(category),
            priority = NotificationPriority.valueOf(priority),
            referenceType = referenceType,
            referenceId = referenceId,
            actionUrl = actionUrl,
            createdAt = createdAt,
            updatedAt = updatedAt,
            readAt = readAt,
            dismissedAt = dismissedAt,
        )

    /** Write path: JPA entity -> domain model. */
    fun NotificationJpaEntity.toDomain(): Notification =
        Notification(
            id = id,
            userId = userId,
            name = name,
            description = description,
            status = toDomainStatus(status),
            category = toDomainCategory(category),
            priority = toDomainPriority(priority),
            referenceType = referenceType,
            referenceId = referenceId,
            actionUrl = actionUrl,
            createdAt = createdAt,
            updatedAt = updatedAt,
            readAt = readAt,
            dismissedAt = dismissedAt,
        )

    /** Applies domain state onto a (possibly new) JPA entity, preserving the generated id. */
    fun Notification.toEntity(existing: NotificationJpaEntity?): NotificationJpaEntity =
        NotificationJpaEntity(
            id = existing?.id ?: id,
            userId = userId,
            name = name,
            description = description,
            status = toJpaStatus(status),
            category = toJpaCategory(category),
            priority = toJpaPriority(priority),
            referenceType = referenceType,
            referenceId = referenceId,
            actionUrl = actionUrl,
            createdAt = createdAt,
            updatedAt = updatedAt,
            readAt = readAt,
            dismissedAt = dismissedAt,
        )

    private fun toDomainStatus(status: NotificationStatusJpa): NotificationStatus = when (status) {
        NotificationStatusJpa.UNREAD -> NotificationStatus.UNREAD
        NotificationStatusJpa.READ -> NotificationStatus.READ
        NotificationStatusJpa.DISMISSED -> NotificationStatus.DISMISSED
    }

    private fun toJpaStatus(status: NotificationStatus): NotificationStatusJpa = when (status) {
        NotificationStatus.UNREAD -> NotificationStatusJpa.UNREAD
        NotificationStatus.READ -> NotificationStatusJpa.READ
        NotificationStatus.DISMISSED -> NotificationStatusJpa.DISMISSED
    }

    private fun toDomainCategory(category: NotificationCategoryJpa): NotificationCategory = when (category) {
        NotificationCategoryJpa.INGESTION -> NotificationCategory.INGESTION
        NotificationCategoryJpa.STATUS_UPDATE -> NotificationCategory.STATUS_UPDATE
        NotificationCategoryJpa.APPROVAL_NEEDED -> NotificationCategory.APPROVAL_NEEDED
        NotificationCategoryJpa.SYSTEM -> NotificationCategory.SYSTEM
    }

    private fun toJpaCategory(category: NotificationCategory): NotificationCategoryJpa = when (category) {
        NotificationCategory.INGESTION -> NotificationCategoryJpa.INGESTION
        NotificationCategory.STATUS_UPDATE -> NotificationCategoryJpa.STATUS_UPDATE
        NotificationCategory.APPROVAL_NEEDED -> NotificationCategoryJpa.APPROVAL_NEEDED
        NotificationCategory.SYSTEM -> NotificationCategoryJpa.SYSTEM
    }

    private fun toDomainPriority(priority: NotificationPriorityJpa): NotificationPriority = when (priority) {
        NotificationPriorityJpa.LOW -> NotificationPriority.LOW
        NotificationPriorityJpa.MEDIUM -> NotificationPriority.MEDIUM
        NotificationPriorityJpa.HIGH -> NotificationPriority.HIGH
    }

    private fun toJpaPriority(priority: NotificationPriority): NotificationPriorityJpa = when (priority) {
        NotificationPriority.LOW -> NotificationPriorityJpa.LOW
        NotificationPriority.MEDIUM -> NotificationPriorityJpa.MEDIUM
        NotificationPriority.HIGH -> NotificationPriorityJpa.HIGH
    }
}
