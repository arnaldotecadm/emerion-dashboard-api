package br.com.vertice.emerion_dashboard.application.outbound.port

import br.com.vertice.emerion_dashboard.domain.apikey.model.ApiKey
import java.time.Instant

interface ApiKeyRepositoryPort {
    fun findByKeyValue(keyValue: String): ApiKey?
    fun updateLastUsedAt(id: Long, timestamp: Instant)
}
