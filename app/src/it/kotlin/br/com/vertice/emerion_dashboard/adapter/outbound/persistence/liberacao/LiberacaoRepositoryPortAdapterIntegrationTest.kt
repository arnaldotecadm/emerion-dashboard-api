package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.liberacao

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.LiberacaoDetalheJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.LiberacaoJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.LiberacaoRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.application.outbound.port.LiberacaoRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

@SpringBootTest
@Transactional
class LiberacaoRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var repository: LiberacaoRepository
    @Autowired private lateinit var port: LiberacaoRepositoryPort
    @MockitoBean private lateinit var userService: UserService

    @Test
    fun `reads only current company projections and preserves detail identity on update`() {
        val company = "15323240000102"
        `when`(userService.getCurrentCompanyCnpj()).thenReturn(company)
        val release = LiberacaoJpaEntity(
            cnpjEmpresa = company,
            numeroPedido = 42,
            numeroLiberacao = 1,
            dataFaturamento = LocalDate.parse("2026-01-01"),
        )
        release.detalhes.add(LiberacaoDetalheJpaEntity(liberacao = release, numeroSequenciaLiberacao = 1))
        repository.saveAndFlush(release)
        val other = repository.saveAndFlush(
            LiberacaoJpaEntity(cnpjEmpresa = "98765432000100", numeroPedido = 43, numeroLiberacao = 1),
        )

        val found = port.findById(release.id!!)!!
        assertEquals(1, found.detalhes.single().numeroSequenciaLiberacao)
        assertNull(port.findById(other.id!!))
        assertEquals(listOf(release.id), port.findAll(PageRequest(0, 20)).content.map { it.id })
        val detailId = release.detalhes.single().id
        val updated = port.save(found.copy(detalhes = listOf(found.detalhes.single().copy(descricaoItemLiberacao = "updated"))))
        repository.flush()
        assertEquals(release.id, updated.id)
        assertEquals(detailId, release.detalhes.single().id)
        assertEquals("updated", port.findById(release.id!!)!!.detalhes.single().descricaoItemLiberacao)
    }
}
