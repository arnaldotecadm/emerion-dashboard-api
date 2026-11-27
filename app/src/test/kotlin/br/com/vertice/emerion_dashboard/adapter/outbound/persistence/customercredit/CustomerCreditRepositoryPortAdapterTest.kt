package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customercredit

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerCreditJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port.CustomerCreditRepositoryPortAdapter
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerCreditRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest as SpringPageRequest
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CustomerCreditRepositoryPortAdapterTest {
    private val repository = mockk<CustomerCreditRepository>()
    private val userService = mockk<UserService>()
    private val adapter = CustomerCreditRepositoryPortAdapter(repository, userService)
    private val date = LocalDate.parse("2026-01-01")

    @Test
    fun `reads use current company even when another company filter is requested`() {
        val company = "15323240000102"
        every { userService.getCurrentCompanyCnpj() } returns company
        every { repository.findProjectionById(7, company) } returns null
        every { repository.search(42, null, company, SpringPageRequest.of(0, 10)) } returns PageImpl(emptyList())

        assertNull(adapter.findById(7))
        assertEquals(emptyList(), adapter.findAll(PageRequest(0, 10), 42, " ", "another-company").content)
        verify(exactly = 1) { repository.findProjectionById(7, company) }
        verify(exactly = 1) { repository.search(42, null, company, SpringPageRequest.of(0, 10)) }
    }

    @Test
    fun `save preserves keyed identity and does not look up null sequence`() {
        val existing = CustomerCreditJpaEntity(id = 7, customerExternalId = 42, data = date, sequencia = "1")
        val captured = slot<CustomerCreditJpaEntity>()
        every { repository.findByCustomerExternalIdAndDataAndSequencia(42, date, "1") } returns existing
        every { repository.save(capture(captured)) } answers { captured.captured }

        val updated = adapter.save(existing.toDomain().copy(id = null, saldo = BigDecimal.TEN))
        assertEquals(7L, updated.id)
        assertEquals(BigDecimal.TEN, updated.saldo)
        adapter.save(existing.toDomain().copy(id = null, sequencia = null))
        assertNull(captured.captured.id)
        verify(exactly = 1) { repository.findByCustomerExternalIdAndDataAndSequencia(any(), any(), any()) }
    }
}
