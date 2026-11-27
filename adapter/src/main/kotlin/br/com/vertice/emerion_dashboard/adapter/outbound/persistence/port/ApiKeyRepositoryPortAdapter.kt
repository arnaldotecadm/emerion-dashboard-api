package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.domain.apikey.model.ApiKey
import br.com.vertice.emerion_dashboard.adapter.mapper.ApiKeyPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.application.outbound.port.ApiKeyRepositoryPort
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.ApiKeyRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Component
class ApiKeyRepositoryPortAdapter(
    private val repository: ApiKeyRepository
) : ApiKeyRepositoryPort {
    
    override fun findByKeyValue(keyValue: String): ApiKey? {
        return repository.findByKeyValueAndEnabledTrue(keyValue)?.toDomain()
    }
    
    @Transactional
    override fun updateLastUsedAt(id: Long, timestamp: Instant) {
        repository.updateLastUsedAt(id, timestamp)
    }
}
