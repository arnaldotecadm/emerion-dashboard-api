package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customercredit

import br.com.vertice.emerion_dashboard.adapter.mapper.CustomerCreditPersistenceMapper.toDomain
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerCreditJpaEntity
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.application.outbound.port.CustomerCreditRepositoryPort
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import br.com.vertice.emerion_dashboard.support.PostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@SpringBootTest
@Transactional
class CustomerCreditRepositoryPortAdapterIntegrationTest : PostgresIntegrationTest() {
    @Autowired private lateinit var port: CustomerCreditRepositoryPort
    @MockitoBean private lateinit var userService: UserService

    @Test
    fun `company scoped projections and natural key upserts preserve behavior`() {
        val company = "15323240000102"
        val date = LocalDate.parse("2026-01-01")
        `when`(userService.getCurrentCompanyCnpj()).thenReturn(company)
        val credit = CustomerCreditJpaEntity(
            customerExternalId = 42, cnpjEmpresa = company, sequencia = "1", data = date, tipo = "ENTRADA",
        ).toDomain()
        val saved = port.save(credit)
        val other = port.save(credit.copy(customerExternalId = 43, cnpjEmpresa = "98765432000100"))
        assertNull(port.findById(other.id!!))
        assertEquals(listOf(saved.id), port.findAll(PageRequest(0, 10), null, "ENTRADA", null).content.map { it.id })
        val updated = port.save(credit.copy(saldo = BigDecimal.TEN))
        assertEquals(saved.id, updated.id)
        assertEquals(0, port.findById(saved.id!!)!!.saldo.compareTo(BigDecimal.TEN))

        val unkeyed = credit.copy(sequencia = null)
        val first = port.save(unkeyed)
        val second = port.save(unkeyed)
        assertNotEquals(first.id, second.id)
    }
}
