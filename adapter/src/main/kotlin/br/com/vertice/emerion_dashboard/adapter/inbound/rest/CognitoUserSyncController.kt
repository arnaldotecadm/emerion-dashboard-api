package br.com.vertice.emerion_dashboard.adapter.inbound.rest

import br.com.vertice.emerion_dashboard.adapter.mapper.CognitoUserSyncRestMapper.toResponse
import br.com.vertice.emerion_dashboard.application.cognitouser.sync.SyncCognitoUsersService
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.api.AdminApi
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CognitoUserSyncResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

/**
 * Driving/inbound adapter for admin-only operational endpoints. Implements
 * the generated `AdminApi` contract, contains no business logic. Access is
 * restricted to the Cognito ADMIN group at the security-filter-chain level
 * (see SecurityConfig), not here.
 */
@RestController
class CognitoUserSyncController(
    private val syncCognitoUsersService: SyncCognitoUsersService,
) : AdminApi {

    override fun syncCognitoUsers(): ResponseEntity<CognitoUserSyncResponse> {
        val result = syncCognitoUsersService.sync()
        return ResponseEntity.ok(result.toResponse())
    }
}
