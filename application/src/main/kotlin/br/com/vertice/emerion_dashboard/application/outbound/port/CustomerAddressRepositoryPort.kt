package br.com.vertice.emerion_dashboard.application.outbound.port

import br.com.vertice.emerion_dashboard.domain.customeraddress.model.CustomerAddress
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest

interface CustomerAddressRepositoryPort {
    fun findById(id: Long): CustomerAddress?

    fun findByExternalId(externalId: Long): CustomerAddress?

    fun findAll(
        pageRequest: PageRequest,
        cpfCnpjContains: String?,
        cnpjEmpresa: String?,
    ): Page<CustomerAddress>

    /** Insert or update (by externalId), replacing the enderecos list wholesale, and return the persisted address set. */
    fun save(address: CustomerAddress): CustomerAddress
}
