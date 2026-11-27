package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.application.cognitouser.sync.model.SyncCognitoUsersResult
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CognitoUserSyncResponse
import java.time.ZoneOffset

/** Maps between the application layer's sync result and the generated OpenAPI response DTO. */
object CognitoUserSyncRestMapper {

    fun SyncCognitoUsersResult.toResponse(): CognitoUserSyncResponse =
        CognitoUserSyncResponse(
            totalFetched = this.totalFetched,
            totalSynced = this.totalSynced,
            totalFailed = this.totalFailed,
            syncedAt = this.syncedAt.atOffset(ZoneOffset.UTC),
        )
}
