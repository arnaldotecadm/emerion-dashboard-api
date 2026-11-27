package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customeraddress

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerAddressPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerAddressDetailJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerAddressJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerAddressRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerAddressRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertNull

@SpringBootTest
@Transactional
class CustomerAddressRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var port: CustomerAddressRepositoryPort
    @Autowired private lateinit var repository: CustomerAddressRepository
    @MockitoBean private lateinit var userService: UserService

    @Test
    fun `company scoped reads and replacement of details use the combined repository`() {
        val company = "15323240000102"
        `when`(userService.getCurrentCompanyCnpj()).thenReturn(company)
        val entity = CustomerAddressJpaEntity(externalId = 42, cnpjEmpresa = company, cpfCnpj = "123")
        entity.enderecos.add(CustomerAddressDetailJpaEntity(customerAddress = entity, tipo = "ENTREGA", cidade = "original"))
        val saved = port.save(entity.toDomain())
        val other = port.save(CustomerAddressJpaEntity(externalId = 43, cnpjEmpresa = "98765432000100").toDomain())
        repository.flush()

        assertNull(port.findById(other.id!!))
        val found = port.findById(saved.id!!)!!
        assertEquals("original", found.enderecos.single().cidade)
        assertEquals(listOf(saved.id), port.findAll(PageRequest(0, 10), "123", null).content.map { it.id })
        val updated = port.save(found.copy(enderecos = listOf(found.enderecos.single().copy(cidade = "updated"))))
        repository.flush()
        assertEquals(saved.id, updated.id)
        assertEquals("updated", port.findById(saved.id!!)!!.enderecos.single().cidade)
    }
}
