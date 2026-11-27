package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port

import br.com.vertice.emerion_dashboard.adapter.mapper.LiberacaoPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.mapper.LiberacaoPersistenceMapper.toEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.LiberacaoProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.LiberacaoRepository
import br.com.vertice.emerion_dashboard.application.outbound.port.LiberacaoRepositoryPort
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.liberacao.model.Liberacao
import br.com.vertice.emerion_dashboard.domain.shared.Page
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import org.springframework.data.domain.PageRequest as SpringPageRequest
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class LiberacaoRepositoryPortAdapter(
    private val repository: LiberacaoRepository,
    private val userService: UserService,
) : LiberacaoRepositoryPort {
    override fun findById(id: Long): Liberacao? =
        repository.findProjectionById(id, userService.getCurrentCompanyCnpj())?.let(::withDetails)

    override fun findByNumeroPedidoAndNumeroLiberacao(numeroPedido: Long, numeroLiberacao: Int): Liberacao? =
        repository.findByNumeroPedidoAndNumeroLiberacao(numeroPedido, numeroLiberacao)
            ?.toDomain()

    override fun findAll(pageRequest: PageRequest, numeroPedido: Long?): Page<Liberacao> {
        val result = repository.search(
            numeroPedido,
            userService.getCurrentCompanyCnpj(),
            SpringPageRequest.of(pageRequest.page, pageRequest.size),
        )
        return Page(
            content = result.content.map(::withDetails),
            page = pageRequest.page,
            size = pageRequest.size,
            totalElements = result.totalElements,
        )
    }

    override fun save(liberacao: Liberacao): Liberacao {
        val existing = repository.findByNumeroPedidoAndNumeroLiberacao(
            liberacao.numeroPedido,
            liberacao.numeroLiberacao,
        )
        return repository.save(liberacao.toEntity(existing)).toDomain()
    }

    override fun findTopSoldItems(startDate: LocalDate, endDate: LocalDate) =
        repository.findTopSoldItems(startDate, endDate, userService.getCurrentCompanyCnpj())
            .map { it.toDomain() }

    override fun findTopCustomers(startDate: LocalDate, endDate: LocalDate) =
        repository.findTopCustomers(startDate, endDate, userService.getCurrentCompanyCnpj())
            .map { it.toDomain() }

    override fun findSalesByUf(startDate: LocalDate, endDate: LocalDate) =
        repository.findSalesByUf(startDate, endDate, userService.getCurrentCompanyCnpj())
            .map { it.toDomain() }

    override fun findSalespeople(startDate: LocalDate, endDate: LocalDate) =
        repository.findSalespeople(startDate, endDate, userService.getCurrentCompanyCnpj())
            .map { it.toDomain() }

    override fun findSalespersonTotals(startDate: LocalDate, endDate: LocalDate) =
        repository.findSalespersonTotals(startDate, endDate, userService.getCurrentCompanyCnpj())
            .map { it.toDomain() }

    private fun withDetails(projection: LiberacaoProjection): Liberacao =
        projection.toDomain(
            repository.findDetalhes(projection.numeroPedido, projection.numeroLiberacao),
        )
}
