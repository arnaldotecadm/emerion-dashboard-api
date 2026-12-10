package br.com.vertice.emerion_dashboard.adapter.inbound.rest

import br.com.vertice.emerion_dashboard.adapter.mapper.IpiIngestionRestMapper.toCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.IpiIngestionRestMapper.toResponse
import br.com.vertice.emerion_dashboard.application.ipi.ingestion.IngestIpiService
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.api.IpiIngestionApi
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.IngestionResult
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.IpiIngestionBatch
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class IpiIngestionController(
    private val ingestIpiService: IngestIpiService,
) : IpiIngestionApi {
    override fun ingestIpi(ipiIngestionBatch: IpiIngestionBatch): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(ingestIpiService.ingest(ipiIngestionBatch.toCommand()).toResponse())
}
