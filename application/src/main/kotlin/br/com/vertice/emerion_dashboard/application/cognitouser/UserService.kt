package br.com.vertice.emerion_dashboard.application.cognitouser

import br.com.vertice.emerion_dashboard.application.outbound.port.CognitoUserRepositoryPort
import br.com.vertice.emerion_dashboard.domain.cognitouser.model.CognitoUser
import org.springframework.security.authentication.InternalAuthenticationServiceException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val cognitoUserRepository: CognitoUserRepositoryPort,
) {

    fun getCurrentUser(): CognitoUser = fetchCurrentUser()

    fun getCurrentCompanyCnpj(): String =
        getCurrentUser().cnpjEmpresa?.takeIf { it.isNotBlank() }
            ?: UNASSIGNED_COMPANY_CNPJ

    private fun fetchCurrentUser(): CognitoUser {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw InternalAuthenticationServiceException("No authentication found in security context")

        val cognitoUser = cognitoUserRepository.findBySub(authentication.name)

        return requireNotNull(cognitoUser){
            "Authenticated user with sub '${authentication.name}' not found in the local cache. " +
            "Please ensure that the user exists in the local `cognito_user` table."
        }
    }
}

private const val UNASSIGNED_COMPANY_CNPJ = "00000000000000"