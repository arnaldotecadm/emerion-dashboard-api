package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customerorder

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerOrderPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerOrderItemJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerOrderJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port.CustomerOrderRepositoryPortAdapter
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerOrderHeaderProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerOrderItemProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerOrderRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest as SpringPageRequest
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class CustomerOrderRepositoryPortAdapterTest {
    private val repository = mockk<CustomerOrderRepository>()
    private val userService = mockk<UserService>()
    private val adapter = CustomerOrderRepositoryPortAdapter(repository, userService)

    @Test
    fun `company scoped search groups items by header and normalizes filters`() {
        val company = "15323240000102"
        val first = header(1)
        val second = header(2)
        val firstItem = item(1, 10)
        val secondItem = item(2, 20)
        every { userService.getCurrentCompanyCnpj() } returns company
        every { repository.findHeaderProjectionById(99, company) } returns null
        every {
            repository.searchHeaders(3, null, 4, "%Nome%", 12, "ALL", null, null, company, SpringPageRequest.of(0, 10))
        } returns PageImpl(listOf(first, second))
        every { repository.findItemsByCustomerOrderIds(listOf(1, 2)) } returns listOf(secondItem, firstItem)

        assertNull(adapter.findById(99))
        val result = adapter.findAll(PageRequest(0, 10), 3, " ", 4, " Nome ", 12, "ALL", null, null)
        assertEquals(listOf(10, 20), result.content.map { it.itens.single().seqRe2 })
        verify(exactly = 1) { repository.findHeaderProjectionById(99, company) }
        verify(exactly = 1) { repository.findItemsByCustomerOrderIds(listOf(1, 2)) }
    }

    @Test
    fun `upsert preserves matching item identity and removes missing items`() {
        val parent = CustomerOrderJpaEntity(id = 7, externalId = 42)
        val kept = CustomerOrderItemJpaEntity(id = 11, customerOrder = parent, seqRe2 = 1)
        val removed = CustomerOrderItemJpaEntity(id = 12, customerOrder = parent, seqRe2 = 2)
        parent.itens.addAll(listOf(kept, removed))
        val original = parent.toDomain()
        val update = original.copy(id = null, itens = listOf(original.itens.first().copy(descricao = "updated")))
        every { repository.findByExternalId(42) } returns parent
        every { repository.save(any<CustomerOrderJpaEntity>()) } answers { firstArg() }

        val saved = adapter.save(update)

        assertEquals(7L, saved.id)
        assertEquals("updated", saved.itens.single().descricao)
        assertSame(kept, parent.itens.single())
        assertEquals(11L, kept.id)
        verify(exactly = 1) { repository.save(parent) }
    }

    private fun header(headerId: Long) = mockk<CustomerOrderHeaderProjection>(relaxed = true) {
        every { id } returns headerId
        every { dataPedido } returns LocalDate.parse("2026-01-01")
        every { createdAt } returns Instant.EPOCH
        every { updatedAt } returns Instant.EPOCH
    }

    private fun item(parentId: Long, sequence: Int) = mockk<CustomerOrderItemProjection>(relaxed = true) {
        every { customerOrderId } returns parentId
        every { seqRe2 } returns sequence
        every { dteres } returns LocalDate.parse("2026-01-01")
    }
}
