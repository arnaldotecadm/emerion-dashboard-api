package br.com.vertice.emerion_dashboard.adapter.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider

@Configuration
class AwsCredentialsConfiguration(
    @Value("\${app.aws.aws-profile}") private val awsProfile: String
) {

    @Bean
    @Profile("local")
    @Qualifier("awsSdkV2CredentialsProvider")
    fun localAwsSdkV2CredentialsProvider(): AwsCredentialsProvider =
        ProfileCredentialsProvider
            .create(awsProfile)

    @Bean
    @Profile("!local")
    @Qualifier("awsSdkV2CredentialsProvider")
    fun defaultAwsSdkV2CredentialsProvider(): AwsCredentialsProvider = DefaultCredentialsProvider.builder().build()
}
