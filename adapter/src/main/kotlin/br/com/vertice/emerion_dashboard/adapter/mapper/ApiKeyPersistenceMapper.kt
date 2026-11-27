package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.domain.apikey.model.ApiKey
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.ApiKeyJpaEntity

object ApiKeyPersistenceMapper {
    fun ApiKeyJpaEntity.toDomain(): ApiKey = ApiKey(
        id = this.id,
        keyValue = this.keyValue,
        serverName = this.serverName,
        enabled = this.enabled,
        description = this.description,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        lastUsedAt = this.lastUsedAt
    )
}
