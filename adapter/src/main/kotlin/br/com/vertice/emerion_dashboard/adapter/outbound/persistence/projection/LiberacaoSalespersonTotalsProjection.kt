package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection

import java.math.BigDecimal

interface LiberacaoSalespersonTotalsProjection {
    val codigoVendedor: Long
    val nomeVendedor: String
    val totalFaturado: BigDecimal
    val totalComissao: BigDecimal
    val totalDespesas: BigDecimal
    val custosTotais: BigDecimal
    val totalIcms: BigDecimal
    val totalSemNota: BigDecimal
}
