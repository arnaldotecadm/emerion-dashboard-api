package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.liberacao

import br.com.vertice.emerion_dashboard.adapter.mapper.LiberacaoPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.LiberacaoDetalheJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.LiberacaoJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port.LiberacaoRepositoryPortAdapter
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.TopSoldItemProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.LiberacaoRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest as SpringPageRequest
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class LiberacaoRepositoryPortAdapterTest {
    private val repository = mockk<LiberacaoRepository>()
    private val userService = mockk<UserService>()
    private val adapter = LiberacaoRepositoryPortAdapter(repository, userService)

    @Test
    fun `query reads and aggregates use the current company`() {
        val company = "15323240000102"
        val start = LocalDate.parse("2026-01-01")
        val end = LocalDate.parse("2026-01-31")
        val item = mockk<TopSoldItemProjection>()
        every { userService.getCurrentCompanyCnpj() } returns company
        every { repository.findProjectionById(10, company) } returns null
        every { repository.search(42, company, SpringPageRequest.of(1, 10)) } returns PageImpl(emptyList())
        every { repository.findTopSoldItems(start, end, company) } returns listOf(item)
        every { item.codigoGrupo } returns "1"
        every { item.codigoSubGrupo } returns "2"
        every { item.codigoProduto } returns "3"
        every { item.descricaoItemLiberacao } returns "Produto"
        every { item.totalSeparado } returns BigDecimal("5")

        assertNull(adapter.findById(10))
        assertEquals(emptyList(), adapter.findAll(PageRequest(1, 10), 42).content)
        assertEquals(BigDecimal("5"), adapter.findTopSoldItems(start, end).single().totalSeparado)
        verify(exactly = 1) { repository.findProjectionById(10, company) }
        verify(exactly = 1) { repository.search(42, company, SpringPageRequest.of(1, 10)) }
        verify(exactly = 1) { repository.findTopSoldItems(start, end, company) }
    }

    @Test
    fun `upsert preserves parent and detail identities and removes absent details`() {
        val parent = LiberacaoJpaEntity(id = 7, numeroPedido = 42, numeroLiberacao = 1)
        val kept = LiberacaoDetalheJpaEntity(id = 11, liberacao = parent, numeroSequenciaLiberacao = 1)
        val removed = LiberacaoDetalheJpaEntity(id = 12, liberacao = parent, numeroSequenciaLiberacao = 2)
        parent.detalhes.addAll(listOf(kept, removed))
        val input = parent.toDomain().copy(
            id = null,
            detalhes = listOf(parent.toDomain().detalhes.first().copy(descricaoItemLiberacao = "updated")),
        )
        every { repository.findByNumeroPedidoAndNumeroLiberacao(42, 1) } returns parent
        every { repository.save(any<LiberacaoJpaEntity>()) } answers { firstArg() }

        val result = adapter.save(input)

        assertEquals(7L, result.id)
        assertEquals("updated", result.detalhes.single().descricaoItemLiberacao)
        assertEquals(1, parent.detalhes.size)
        assertSame(kept, parent.detalhes.single())
        assertEquals(11L, kept.id)
        verify(exactly = 1) { repository.save(parent) }
    }
}
