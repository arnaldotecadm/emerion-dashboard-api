package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection

import java.math.BigDecimal

interface TopLiberacaoCustomerProjection {
    val codigoCliente: Long
    val razaoSocial: String
    val totalLiberadoComImpostos: BigDecimal
}
