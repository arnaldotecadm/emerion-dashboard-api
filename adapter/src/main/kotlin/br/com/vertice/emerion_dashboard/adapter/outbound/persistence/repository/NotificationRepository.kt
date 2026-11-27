package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.NotificationJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.NotificationProjection
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.query.Param

interface NotificationRepository : JpaRepository<NotificationJpaEntity, Long> {

    @Query(
        nativeQuery = true,
        value = """
            SELECT
                id,
                user_id AS userId,
                name,
                description,
                status,
                category,
                priority,
                reference_type AS referenceType,
                reference_id AS referenceId,
                action_url AS actionUrl,
                created_at AS createdAt,
                updated_at AS updatedAt,
                read_at AS readAt,
                dismissed_at AS dismissedAt
            FROM notification
            WHERE id = :id
              AND user_id = :userId
        """,
    )
    fun findProjectionByIdAndUserId(@Param("id") id: Long, @Param("userId") userId: String): NotificationProjection?

    @Query(
        nativeQuery = true,
        value = """
            SELECT
                id,
                user_id AS userId,
                name,
                description,
                status,
                category,
                priority,
                reference_type AS referenceType,
                reference_id AS referenceId,
                action_url AS actionUrl,
                created_at AS createdAt,
                updated_at AS updatedAt,
                read_at AS readAt,
                dismissed_at AS dismissedAt
            FROM notification
            WHERE user_id = :userId
              AND (:status IS NULL OR status = :status)
              AND (:category IS NULL OR category = :category)
        """,
        countQuery = """
            SELECT count(*)
            FROM notification
            WHERE user_id = :userId
              AND (:status IS NULL OR status = :status)
              AND (:category IS NULL OR category = :category)
        """,
    )
    fun search(
        @Param("userId") userId: String,
        @Param("status") status: String?,
        @Param("category") category: String?,
        pageable: Pageable,
    ): Page<NotificationProjection>
}
