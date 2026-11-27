package br.com.vertice.emerion_dashboard.application.liberacao.ingestion

import br.com.vertice.emerion_dashboard.application.config.SQSProducer
import br.com.vertice.emerion_dashboard.application.liberacao.ingestion.model.IngestLiberacaoCommand
import br.com.vertice.emerion_dashboard.application.liberacao.ingestion.model.IngestLiberacaoDetalheCommand
import br.com.vertice.emerion_dashboard.application.liberacao.ingestion.model.IngestLiberacaoItemResult
import br.com.vertice.emerion_dashboard.domain.ingestion.IngestBatchResult
import br.com.vertice.emerion_dashboard.domain.ingestion.IngestItemResult
import br.com.vertice.emerion_dashboard.domain.ingestion.IngestOutcome
import br.com.vertice.emerion_dashboard.domain.liberacao.model.Liberacao
import br.com.vertice.emerion_dashboard.domain.liberacao.model.LiberacaoDetalhe
import br.com.vertice.emerion_dashboard.application.outbound.port.LiberacaoRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
class IngestLiberacaoService(
    private val liberacaoRepository: LiberacaoRepositoryPort,
    private val sqsProducer: SQSProducer,
    @Value($$"${app.aws.queues.ingestion-requests.pedlib-batch}") private val batchQueueUrl: String,
    private val clock: Clock = Clock.systemUTC(),
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun ingest(batchId: String, items: List<IngestLiberacaoCommand>): IngestBatchResult {
        logger.info("Queueing batch '{}' with {} PEDLIB release(s)", batchId, items.size)
        if (items.isNotEmpty()) {
            sqsProducer.sendMessageBatch(batchQueueUrl, items)
        }
        return IngestBatchResult(
            batchId = batchId,
            results = items.map { IngestItemResult(externalIdString = key(it), outcome = IngestOutcome.QUEUED, errorMessage = null) },
        )
    }

    @Transactional
    fun ingestSingle(command: IngestLiberacaoCommand): IngestLiberacaoItemResult {
        val key = key(command)
        return try {
            val now = Instant.now(clock)
            val existing = liberacaoRepository.findByNumeroPedidoAndNumeroLiberacao(
                command.numeroPedido,
                command.numeroLiberacao,
            )
            val detalhes = command.detalhes.map { it.toDomain() }
            val toSave = existing?.mergeFromIngestion(
                cnpjEmpresa = command.cnpjEmpresa,
                codigoEmpresa = command.codigoEmpresa,
                dataPedido = command.dataPedido,
                dataFaturamento = command.dataFaturamento,
                dataLiberacao = command.dataLiberacao,
                horaLiberacao = command.horaLiberacao,
                codigoCliente = command.codigoCliente,
                quantidadeSeparada = command.quantidadeSeparada,
                totalLiberadoSemImpostos = command.totalLiberadoSemImpostos,
                totalLiberadoComImpostos = command.totalLiberadoComImpostos,
                situacaoLiberacao = command.situacaoLiberacao,
                codigoVendedor = command.codigoVendedor,
                comissaoLiberacao = command.comissaoLiberacao,
                totalCusto = command.totalCusto,
                detalhes = detalhes,
                now = now,
            ) ?: Liberacao.newFromIngestion(
                cnpjEmpresa = command.cnpjEmpresa,
                codigoEmpresa = command.codigoEmpresa,
                dataPedido = command.dataPedido,
                dataFaturamento = command.dataFaturamento,
                numeroPedido = command.numeroPedido,
                numeroLiberacao = command.numeroLiberacao,
                dataLiberacao = command.dataLiberacao,
                horaLiberacao = command.horaLiberacao,
                codigoCliente = command.codigoCliente,
                quantidadeSeparada = command.quantidadeSeparada,
                totalLiberadoSemImpostos = command.totalLiberadoSemImpostos,
                totalLiberadoComImpostos = command.totalLiberadoComImpostos,
                situacaoLiberacao = command.situacaoLiberacao,
                codigoVendedor = command.codigoVendedor,
                comissaoLiberacao = command.comissaoLiberacao,
                totalCusto = command.totalCusto,
                detalhes = detalhes,
                now = now,
            )
            liberacaoRepository.save(toSave)
            IngestLiberacaoItemResult(
                externalIdString = key,
                outcome = if (existing == null) IngestOutcome.CREATED else IngestOutcome.UPDATED,
                errorMessage = null,
            )
        } catch (ex: Exception) {
            logger.error("Failed to ingest PEDLIB release '{}'", key, ex)
            IngestLiberacaoItemResult(externalIdString = key, outcome = IngestOutcome.FAILED, errorMessage = ex.message)
        }
    }

    private fun IngestLiberacaoDetalheCommand.toDomain() = LiberacaoDetalhe(
        numeroSequenciaLiberacao = numeroSequenciaLiberacao,
        classificacaoItem = classificacaoItem,
        codigoGrupo = codigoGrupo,
        codigoSubGrupo = codigoSubGrupo,
        codigoProduto = codigoProduto,
        descricaoItemLiberacao = descricaoItemLiberacao,
        quantidadeNoPedido = quantidadeNoPedido,
        totalSeparado = totalSeparado,
        quantidadeRestante = quantidadeRestante,
        totalValorLiquido = totalValorLiquido,
        totalValorBruto = totalValorBruto,
        percentualDesconto = percentualDesconto,
        totalCusto = totalCusto,
        percentualDeAcrescimo = percentualDeAcrescimo,
        precoVendaItem = precoVendaItem,
        precoPraticado = precoPraticado,
        custoPraticado = custoPraticado,
    )

    private fun key(command: IngestLiberacaoCommand) = "${command.numeroPedido}:${command.numeroLiberacao}"
}
