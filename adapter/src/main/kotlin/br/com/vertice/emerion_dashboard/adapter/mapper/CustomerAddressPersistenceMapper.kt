package br.com.vertice.emerion_dashboard.adapter.mapper

import br.com.vertice.emerion_dashboard.domain.customeraddress.model.CustomerAddress
import br.com.vertice.emerion_dashboard.domain.customeraddress.model.CustomerAddressDetail
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerAddressDetailJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerAddressJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressDetailProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressHeaderProjection

/** Maps between the domain model and the JPA entities/read projections. Kept out of the entity/domain classes on purpose. */
object CustomerAddressPersistenceMapper {

    /**
     * Read path: header + detail native-query projections (see
     * `CustomerAddressRepository`) -> domain model.
     */
    fun CustomerAddressHeaderProjection.toDomain(details: List<CustomerAddressDetailProjection>): CustomerAddress = let { header ->
        CustomerAddress(
            id = header.id,
            externalId = header.externalId,
            cnpjEmpresa = header.cnpjEmpresa,
            cpfCnpj = header.cpfCnpj,
            enderecos = details.map(::toDetailDomain),
            createdAt = header.createdAt,
            updatedAt = header.updatedAt,
        )
    }

    private fun toDetailDomain(projection: CustomerAddressDetailProjection): CustomerAddressDetail =
        CustomerAddressDetail(
            tipo = projection.tipo,
            cep = projection.cep,
            endereco = projection.endereco,
            numero = projection.numero,
            referencia = projection.referencia,
            bairro = projection.bairro,
            cidade = projection.cidade,
            uf = projection.uf,
            telefone = projection.telefone,
            telefoneContato = projection.telefoneContato,
            complemento = projection.complemento,
            fax = projection.fax,
            tipoEndereco = projection.tipoEndereco,
            dddTelefone = projection.dddTelefone,
            dddFax = projection.dddFax,
            dddCelular = projection.dddCelular,
            celular = projection.celular,
        )

    /** Write path: JPA entity -> domain model. */
    fun CustomerAddressJpaEntity.toDomain(): CustomerAddress = let { entity ->
        CustomerAddress(
            id = entity.id,
            externalId = entity.externalId,
            cnpjEmpresa = entity.cnpjEmpresa,
            cpfCnpj = entity.cpfCnpj,
            enderecos = entity.enderecos.map(::toDetailDomain),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )
    }

    private fun toDetailDomain(entity: CustomerAddressDetailJpaEntity): CustomerAddressDetail =
        CustomerAddressDetail(
            tipo = entity.tipo,
            cep = entity.cep,
            endereco = entity.endereco,
            numero = entity.numero,
            referencia = entity.referencia,
            bairro = entity.bairro,
            cidade = entity.cidade,
            uf = entity.uf,
            telefone = entity.telefone,
            telefoneContato = entity.telefoneContato,
            complemento = entity.complemento,
            fax = entity.fax,
            tipoEndereco = entity.tipoEndereco,
            dddTelefone = entity.dddTelefone,
            dddFax = entity.dddFax,
            dddCelular = entity.dddCelular,
            celular = entity.celular,
        )

    fun CustomerAddress.toEntity(): CustomerAddressJpaEntity {
        val entity = CustomerAddressJpaEntity(id = id)
        applyTo(entity)
        entity.enderecos.addAll(enderecos.map { it.toEntity(entity) })
        return entity
    }

    fun CustomerAddress.applyTo(entity: CustomerAddressJpaEntity) {
        entity.externalId = externalId
        entity.cnpjEmpresa = cnpjEmpresa
        entity.cpfCnpj = cpfCnpj
        entity.createdAt = createdAt
        entity.updatedAt = updatedAt
    }

    fun CustomerAddressDetail.toEntity(parent: CustomerAddressJpaEntity): CustomerAddressDetailJpaEntity =
        CustomerAddressDetailJpaEntity(customerAddress = parent, tipo = tipo).also { applyTo(it) }

    fun CustomerAddressDetail.applyTo(entity: CustomerAddressDetailJpaEntity) {
        entity.cep = cep
        entity.endereco = endereco
        entity.numero = numero
        entity.referencia = referencia
        entity.bairro = bairro
        entity.cidade = cidade
        entity.uf = uf
        entity.telefone = telefone
        entity.telefoneContato = telefoneContato
        entity.complemento = complemento
        entity.fax = fax
        entity.tipoEndereco = tipoEndereco
        entity.dddTelefone = dddTelefone
        entity.dddFax = dddFax
        entity.dddCelular = dddCelular
        entity.celular = celular
    }
}
