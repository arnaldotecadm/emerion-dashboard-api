package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.domain.customercredit.model.CustomerCredit
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerCreditJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerCreditProjection

/** Maps between the domain model and the JPA entity/read projection. Kept out of the entity/domain classes on purpose. */
object CustomerCreditPersistenceMapper {

    /** Read path: native-query projection (see `CustomerCreditRepository`) -> domain model. */
    fun CustomerCreditProjection.toDomain(): CustomerCredit =
        CustomerCredit(
            id = id,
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
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /** Write path: JPA entity -> domain model. */
    fun CustomerCreditJpaEntity.toDomain(): CustomerCredit =
        CustomerCredit(
            id = id,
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
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /** Applies domain state onto a (possibly new) JPA entity, preserving the generated id. */
    fun CustomerCredit.toEntity(existing: CustomerCreditJpaEntity?): CustomerCreditJpaEntity =
        CustomerCreditJpaEntity(
            id = existing?.id ?: id,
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
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
