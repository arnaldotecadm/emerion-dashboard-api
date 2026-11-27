package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.customeraddress

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.port.CustomerAddressRepositoryPortAdapter
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressDetailProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressHeaderProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository.CustomerAddressRepository
import br.com.vertice.emerion_dashboard.application.cognitouser.UserService
import br.com.vertice.emerion_dashboard.domain.shared.PageRequest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.springframework.data.domain.PageRequest as SpringPageRequest

class CustomerAddressRepositoryPortAdapterTest {
    private val repository = mockk<CustomerAddressRepository>()
    private val userService = mockk<UserService>()
    private val adapter = CustomerAddressRepositoryPortAdapter(repository, userService)

    @Test
    fun `company scoped search groups details by header`() {
        val company = "15323240000102"
        val first = header(1)
        val second = header(2)
        val firstDetail = detail(1, "ENTREGA")
        val secondDetail = detail(2, "COBRANCA")
        every { userService.getCurrentCompanyCnpj() } returns company
        every { repository.findHeaderProjectionById(99, company) } returns null
        every { repository.searchHeaders("123", company, SpringPageRequest.of(0, 10)) } returns PageImpl(
            listOf(
                first,
                second
            )
        )
        every { repository.findDetailsByCustomerAddressIds(listOf(1, 2)) } returns listOf(secondDetail, firstDetail)

        assertNull(adapter.findById(99))
        val result = adapter.findAll(PageRequest(0, 10), "123", "another-company")
        assertEquals(listOf("ENTREGA", "COBRANCA"), result.content.map { it.enderecos.single().tipo })
        verify(exactly = 1) { repository.findHeaderProjectionById(99, company) }
        verify(exactly = 1) { repository.findDetailsByCustomerAddressIds(listOf(1, 2)) }
    }

    private fun header(headerId: Long) = mockk<CustomerAddressHeaderProjection>(relaxed = true) {
        every { id } returns headerId
        every { createdAt } returns Instant.EPOCH
        every { updatedAt } returns Instant.EPOCH
    }

    private fun detail(parentId: Long, addressType: String) = mockk<CustomerAddressDetailProjection>(relaxed = true) {
        every { customerAddressId } returns parentId
        every { tipo } returns addressType
    }
}
