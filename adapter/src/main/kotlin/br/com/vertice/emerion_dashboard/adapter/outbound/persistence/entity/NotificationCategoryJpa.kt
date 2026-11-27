package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity

/** JPA-local mirror of `domain.notification.model.NotificationCategory` — kept separate so a domain enum rename never silently breaks persisted string values. */
enum class NotificationCategoryJpa {
    INGESTION,
    STATUS_UPDATE,
    APPROVAL_NEEDED,
    SYSTEM,
}
