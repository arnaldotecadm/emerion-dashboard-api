package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customerorder

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerOrderItemJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerOrderJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerOrderRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerOrderRepositoryPort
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
class CustomerOrderRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var port: CustomerOrderRepositoryPort
    @Autowired private lateinit var repository: CustomerOrderRepository
    @MockitoBean private lateinit var userService: UserService

    @Test
    fun `company scoped projections and item upserts use the combined repository`() {
        val company = "15323240000102"
        `when`(userService.getCurrentCompanyCnpj()).thenReturn(company)
        val entity = CustomerOrderJpaEntity(externalId = 42, cnpjEmpresa = company, numeroPedido = 42)
        entity.itens.add(CustomerOrderItemJpaEntity(customerOrder = entity, seqRe2 = 1, produto = "product"))
        val saved = port.save(entity.toDomain())
        val other = port.save(CustomerOrderJpaEntity(externalId = 43, cnpjEmpresa = "98765432000100").toDomain())
        repository.flush()

        assertNull(port.findById(other.id!!))
        val found = port.findById(saved.id!!)!!
        assertEquals("product", found.itens.single().produto)
        val page = port.findAll(PageRequest(0, 10), null, null, null, period = "ALL")
        assertEquals(listOf(saved.id), page.content.map { it.id })
        val detailId = repository.findByExternalId(42)!!.itens.single().id
        val updated = port.save(found.copy(itens = listOf(found.itens.single().copy(descricao = "updated"))))
        repository.flush()
        assertEquals(saved.id, updated.id)
        assertEquals(detailId, repository.findByExternalId(42)!!.itens.single().id)
        assertEquals("updated", port.findById(saved.id!!)!!.itens.single().descricao)
    }
}
