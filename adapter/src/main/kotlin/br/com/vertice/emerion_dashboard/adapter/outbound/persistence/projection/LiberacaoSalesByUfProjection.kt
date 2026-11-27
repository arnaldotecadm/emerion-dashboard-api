package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection

import java.math.BigDecimal

interface LiberacaoSalesByUfProjection {
    val uf: String
    val amount: BigDecimal
    val representationPercentage: BigDecimal
}
