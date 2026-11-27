package br.com.vertice.emerion_dashboard.adapter.outbound.persistence.repository

import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.entity.CustomerAddressJpaEntity
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressDetailProjection
import br.com.vertice.emerion_dashboard.adapter.outbound.persistence.projection.CustomerAddressHeaderProjection
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.query.Param

interface CustomerAddressRepository : JpaRepository<CustomerAddressJpaEntity, Long> {

    fun findByExternalId(externalId: Long): CustomerAddressJpaEntity?

    @Query(
        nativeQuery = true,
        value = """
            SELECT
                id,
                external_id AS externalId,
                cnpj_empresa AS cnpjEmpresa,
                cpf_cnpj AS cpfCnpj,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM customer_address
            WHERE id = :id
              AND cnpj_empresa = :cnpjEmpresa
        """,
    )
    fun findHeaderProjectionById(
        @Param("id") id: Long,
        @Param("cnpjEmpresa") cnpjEmpresa: String,
    ): CustomerAddressHeaderProjection?

    @Query(
        nativeQuery = true,
        value = """
            SELECT
                id,
                external_id AS externalId,
                cnpj_empresa AS cnpjEmpresa,
                cpf_cnpj AS cpfCnpj,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM customer_address
            WHERE (:cpfCnpjContains IS NULL OR LOWER(cpf_cnpj) LIKE LOWER(CONCAT('%', CAST(:cpfCnpjContains AS text), '%')))
              AND (:cnpjEmpresa IS NULL OR cnpj_empresa = :cnpjEmpresa)
        """,
        countQuery = """
            SELECT count(*)
            FROM customer_address
            WHERE (:cpfCnpjContains IS NULL OR LOWER(cpf_cnpj) LIKE LOWER(CONCAT('%', CAST(:cpfCnpjContains AS text), '%')))
              AND (:cnpjEmpresa IS NULL OR cnpj_empresa = :cnpjEmpresa)
        """,
    )
    fun searchHeaders(
        @Param("cpfCnpjContains") cpfCnpjContains: String?,
        @Param("cnpjEmpresa") cnpjEmpresa: String?,
        pageable: Pageable,
    ): Page<CustomerAddressHeaderProjection>

    @Query(
        nativeQuery = true,
        value = """
            SELECT
                customer_address_id AS customerAddressId,
                tipo,
                cep,
                endereco,
                numero,
                referencia,
                bairro,
                cidade,
                uf,
                telefone,
                telefone_contato AS telefoneContato,
                complemento,
                fax,
                tipo_endereco AS tipoEndereco,
                ddd_telefone AS dddTelefone,
                ddd_fax AS dddFax,
                ddd_celular AS dddCelular,
                celular
            FROM customer_address_detail
            WHERE customer_address_id IN (:customerAddressIds)
            ORDER BY customer_address_id, tipo
        """,
    )
    fun findDetailsByCustomerAddressIds(
        @Param("customerAddressIds") customerAddressIds: List<Long>,
    ): List<CustomerAddressDetailProjection>
}
