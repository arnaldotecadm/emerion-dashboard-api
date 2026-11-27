package br.com.vertice.emerion_dashboard.domain.vendedor

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * Domain model for a Vendedor (sales representative). Plain Kotlin, no
 * JPA/Jakarta/OpenAPI annotations — this is what use cases and ports
 * operate on. Persistence (JPA entity) and REST (generated DTOs) each have
 * their own mapper to/from this type, so changes to the database schema or
 * the API contract never force changes here (and vice versa).
 */
data class Vendedor(
    val id: Long?,
    val externalId: Long,
    val cnpjEmpresa: String,
    val nome: String,
    val apelido: String?,
    val cpfCnpj: String?,
    val telefone: String?,
    val celular: String?,
    val email: String?,
    val cidade: String?,
    val uf: String?,
    val ativo: String?,
    val saldo: BigDecimal?,
    val dataCadastro: LocalDate?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        /** Factory for a brand-new vendedor coming from ingestion (no id yet). */
        @Suppress("kotlin:S107")
        fun newFromIngestion(
            externalId: Long,
            cnpjEmpresa: String,
            nome: String,
            apelido: String?,
            cpfCnpj: String?,
            telefone: String?,
            celular: String?,
            email: String?,
            cidade: String?,
            uf: String?,
            situacao: String?,
            saldo: BigDecimal?,
            dataCadastro: LocalDate?,
            now: Instant,
        ) = Vendedor(
            id = null,
            externalId = externalId,
            cnpjEmpresa = cnpjEmpresa,
            nome = nome,
            apelido = apelido,
            cpfCnpj = cpfCnpj,
            telefone = telefone,
            celular = celular,
            email = email,
            cidade = cidade,
            uf = uf,
            ativo = situacao,
            saldo = saldo,
            dataCadastro = dataCadastro,
            createdAt = now,
            updatedAt = now,
        )
    }

    /** Applies an ingestion update on top of an existing vendedor, bumping updatedAt. */
    @Suppress("kotlin:S107")
    fun mergeFromIngestion(
        cnpjEmpresa: String,
        nome: String,
        apelido: String?,
        cpfCnpj: String?,
        telefone: String?,
        celular: String?,
        email: String?,
        cidade: String?,
        uf: String?,
        ativo: String?,
        saldo: BigDecimal?,
        dataCadastro: LocalDate?,
        now: Instant,
    ) = copy(
        cnpjEmpresa = cnpjEmpresa,
        nome = nome,
        apelido = apelido,
        cpfCnpj = cpfCnpj,
        telefone = telefone,
        celular = celular,
        email = email,
        cidade = cidade,
        uf = uf,
        ativo = ativo,
        saldo = saldo,
        dataCadastro = dataCadastro,
        updatedAt = now,
    )
}
