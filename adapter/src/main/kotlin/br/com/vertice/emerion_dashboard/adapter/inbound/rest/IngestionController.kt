package br.com.vertice.emerion_dashboard.adapter.inbound.rest

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressIngestionRestMapper.toCommand as toCustomerAddressCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressIngestionRestMapper.toResponse as customerAddressResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditIngestionRestMapper.toCommand as toCustomerCreditCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditIngestionRestMapper.toResponse as customerCreditResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerIngestionRestMapper.toCommand as toCustomerCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerIngestionRestMapper.toResponse as customerResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderIngestionRestMapper.toCommand as toCustomerOrderCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderIngestionRestMapper.toResponse as customerOrderResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerQuotationIngestionRestMapper.toCommand as toCustomerQuotationCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerQuotationIngestionRestMapper.toResponse as customerQuotationResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.FincreIngestionRestMapper.toCommand as toFincreCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.FincreIngestionRestMapper.toResponse as fincreResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.IcmsIngestionRestMapper.toCommand as toIcmsCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.IcmsIngestionRestMapper.toResponse as icmsResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.IpiIngestionRestMapper.toCommand as toIpiCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.IpiIngestionRestMapper.toResponse as ipiResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.LiberacaoIngestionRestMapper.toCommands as toLiberacaoCommands
import br.com.vertice.emerion_dashboard.adapter.mapper.LiberacaoIngestionRestMapper.toResponse as liberacaoResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.ProductIngestionRestMapper.toCommand as toProductCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.ProductIngestionRestMapper.toResponse as productResponse
import br.com.vertice.emerion_dashboard.adapter.mapper.VendedorIngestionRestMapper.toCommand as toVendedorCommand
import br.com.vertice.emerion_dashboard.adapter.mapper.VendedorIngestionRestMapper.toResponse as vendedorResponse
import br.com.vertice.emerion_dashboard.application.customer.ingestion.IngestCustomersService
import br.com.vertice.emerion_dashboard.application.customeraddress.ingestion.IngestCustomerAddressesService
import br.com.vertice.emerion_dashboard.application.customercredit.ingestion.IngestCustomerCreditsService
import br.com.vertice.emerion_dashboard.application.customerorder.ingestion.IngestCustomerOrdersService
import br.com.vertice.emerion_dashboard.application.customerquotation.ingestion.IngestCustomerQuotationService
import br.com.vertice.emerion_dashboard.application.fincre.ingestion.IngestFincreService
import br.com.vertice.emerion_dashboard.application.icms.ingestion.IngestIcmsService
import br.com.vertice.emerion_dashboard.application.ipi.ingestion.IngestIpiService
import br.com.vertice.emerion_dashboard.application.liberacao.ingestion.IngestLiberacaoService
import br.com.vertice.emerion_dashboard.application.product.ingestion.IngestProductsService
import br.com.vertice.emerion_dashboard.application.vendedor.ingestion.IngestVendedoresService
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.api.IngestionApi
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CustomerAddressIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CustomerCreditIngestionItem
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CustomerIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CustomerOrderIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.CustomerQuotationIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.FincreIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.IcmsIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.IngestionResult
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.IpiIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.LiberacaoIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.ProductIngestionBatch
import br.com.vertice.emerion_dashboard.infrastructure.rest.generated.model.VendedorIngestionBatch
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class IngestionController(
    private val ingestCustomerAddressesService: IngestCustomerAddressesService,
    private val ingestCustomerCreditsService: IngestCustomerCreditsService,
    private val ingestCustomerOrdersService: IngestCustomerOrdersService,
    private val ingestCustomerQuotationService: IngestCustomerQuotationService,
    private val ingestCustomersService: IngestCustomersService,
    private val ingestFincreService: IngestFincreService,
    private val ingestIcmsService: IngestIcmsService,
    private val ingestIpiService: IngestIpiService,
    private val ingestLiberacaoService: IngestLiberacaoService,
    private val ingestProductsService: IngestProductsService,
    private val ingestVendedoresService: IngestVendedoresService,
) : IngestionApi {

    override fun ingestCustomerAddresses(
        customerAddressIngestionBatch: CustomerAddressIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestCustomerAddressesService.ingest(
                customerAddressIngestionBatch.toCustomerAddressCommand(),
            ).customerAddressResponse(),
        )

    override fun ingestCustomerCreditsBatch(
        customerCreditIngestionItem: List<CustomerCreditIngestionItem>,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestCustomerCreditsService.ingest(
                customerCreditIngestionItem.toCustomerCreditCommand(),
            ).customerCreditResponse(),
        )

    override fun ingestCustomerOrders(
        customerOrderIngestionBatch: CustomerOrderIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestCustomerOrdersService.ingest(
                customerOrderIngestionBatch.toCustomerOrderCommand(),
            ).customerOrderResponse(),
        )

    override fun ingestCustomerQuotations(
        customerQuotationIngestionBatch: CustomerQuotationIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestCustomerQuotationService.ingest(
                customerQuotationIngestionBatch.toCustomerQuotationCommand(),
            ).customerQuotationResponse(),
        )

    override fun ingestCustomers(
        customerIngestionBatch: CustomerIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestCustomersService.ingest(customerIngestionBatch.toCustomerCommand()).customerResponse(),
        )

    override fun ingestFincre(
        fincreIngestionBatch: FincreIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestFincreService.ingest(fincreIngestionBatch.toFincreCommand()).fincreResponse(),
        )

    override fun ingestIcms(
        icmsIngestionBatch: IcmsIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestIcmsService.ingest(icmsIngestionBatch.toIcmsCommand()).icmsResponse(),
        )

    override fun ingestIpi(
        ipiIngestionBatch: IpiIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestIpiService.ingest(ipiIngestionBatch.toIpiCommand()).ipiResponse(),
        )

    override fun ingestLiberacoes(
        liberacaoIngestionBatch: LiberacaoIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestLiberacaoService.ingest(
                liberacaoIngestionBatch.batchId,
                liberacaoIngestionBatch.toLiberacaoCommands(),
            ).liberacaoResponse(),
        )

    override fun ingestProducts(
        productIngestionBatch: ProductIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestProductsService.ingest(productIngestionBatch.toProductCommand()).productResponse(),
        )

    override fun ingestVendedores(
        vendedorIngestionBatch: VendedorIngestionBatch,
    ): ResponseEntity<IngestionResult> =
        ResponseEntity.ok(
            ingestVendedoresService.ingest(vendedorIngestionBatch.toVendedorCommand()).vendedorResponse(),
        )
}
