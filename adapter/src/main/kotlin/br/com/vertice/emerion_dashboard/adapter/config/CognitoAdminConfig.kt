package br.com.vertice.emerion_dashboard.adapter.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient

/**
 * AWS Cognito Admin API client, used only to sync the local `cognito_user`
 * cache (see SyncCognitoUsersService/CognitoUserDirectoryPortAdapter) - this is
 * a separate concern from CognitoJwtConfig, which validates JWTs issued by
 * the same user pool but never calls AWS itself.
 *
 * Uses explicit static credentials from configuration for now (per current
 * ops setup running outside AWS). Once deployed onto AWS infrastructure
 * with a task/instance IAM role, switch the credentials provider below to
 * `DefaultCredentialsProvider.create()` and drop the
 * `app.aws.access-key-id`/`app.aws.secret-access-key` properties entirely -
 * no other code needs to change.
 */
@Configuration
class CognitoAdminConfig(
    @Value("\${app.aws.region}") private val region: String,
    @Qualifier("awsSdkV2CredentialsProvider")
    private val awsCredentialsProvider: AwsCredentialsProvider,
) {

    @Bean
    fun cognitoIdentityProviderClient(): CognitoIdentityProviderClient =
        CognitoIdentityProviderClient.builder()
            .region(Region.of(region))
            .credentialsProvider(awsCredentialsProvider)
            .build()
}
