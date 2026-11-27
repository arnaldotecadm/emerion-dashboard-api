package br.com.vertice.emerion_dashboard.domain.customercredit.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * Domain model for a single customer credit ledger entry. Plain Kotlin, no
 * JPA/Jakarta/OpenAPI annotations — this is what use cases and ports
 * operate on.
 *
 * Unlike Customer/Product, a credit entry has no independent externalId of
 * its own in the legacy schema: the upsert/idempotency key is the
 * combination of (customerExternalId, sequencia). When sequencia is null,
 * there is no reliable key and the entry is always inserted as new.
 */
data class CustomerCredit(
    val id: Long?,
    val customerExternalId: Long,
    val cnpjEmpresa: String,
    val sequencia: String?,
    val data: LocalDate,
    val dataPedido: LocalDate?,
    val valorUtilizado: BigDecimal,
    val valorTotal: BigDecimal,
    val saldo: BigDecimal,
    val situacao: String?,
    val tipo: String,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        /** Factory for a brand-new credit entry coming from ingestion (no id yet). */
        @Suppress("kotlin:S107")
        fun newFromIngestion(
            customerExternalId: Long,
            cnpjEmpresa: String,
            sequencia: String?,
            data: LocalDate,
            dataPedido: LocalDate?,
            valorUtilizado: BigDecimal,
            valorTotal: BigDecimal,
            saldo: BigDecimal,
            situacao: String?,
            tipo: String,
            now: Instant,
        ) = CustomerCredit(
            id = null,
            customerExternalId = customerExternalId,
            cnpjEmpresa = cnpjEmpresa,
            sequencia = sequencia,
            data = data,
            dataPedido = dataPedido,
            valorUtilizado = valorUtilizado,
            valorTotal = valorTotal,
            saldo = saldo,
            situacao = situacao,
            tipo = tipo,
            createdAt = now,
            updatedAt = now,
        )
    }

    /** Applies an ingestion update on top of an existing credit entry, bumping updatedAt. */
    @Suppress("kotlin:S107")
    fun mergeFromIngestion(
        cnpjEmpresa: String,
        data: LocalDate,
        dataPedido: LocalDate?,
        valorUtilizado: BigDecimal,
        valorTotal: BigDecimal,
        saldo: BigDecimal,
        situacao: String?,
        tipo: String,
        now: Instant,
    ) = copy(
        cnpjEmpresa = cnpjEmpresa,
        data = data,
        dataPedido = dataPedido,
        valorUtilizado = valorUtilizado,
        valorTotal = valorTotal,
        saldo = saldo,
        situacao = situacao,
        tipo = tipo,
        updatedAt = now,
    )
}
