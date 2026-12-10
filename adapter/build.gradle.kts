plugins {
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.spring")
    id("org.jetbrains.kotlin.plugin.jpa")
    id(libs.plugins.openapi.generator.get().pluginId)
    id(libs.plugins.spring.dependency.management.get().pluginId)
}

group = "br.com.vertice"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(libs.aws.sdk.bom))
    implementation(project(":application"))
    implementation(project(":domain"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.security)
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server:${libs.versions.springBoot.get()}")
    implementation(libs.springdoc.openapi.webmvc.ui)
    implementation(libs.aws.sdk.cognitoidentityprovider)
    implementation("software.amazon.awssdk:sso")
    implementation("software.amazon.awssdk:ssooidc")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

val openApiGeneratedDir = layout.buildDirectory.dir("generated/openapi")
val openApiBasePackage = "br.com.vertice.emerion_dashboard.infrastructure.rest.generated"

sourceSets {
    main {
        kotlin.srcDir(openApiGeneratedDir.map { it.dir("src/main/kotlin") })
    }
}

openApiGenerate {
    inputSpec.set("$projectDir/src/main/resources/static/openapi.yaml")
    generatorName.set("kotlin-spring")
    library.set("spring-boot")
    outputDir.set(openApiGeneratedDir.map { it.asFile.path })
    apiPackage.set("$openApiBasePackage.api")
    modelPackage.set("$openApiBasePackage.model")
    invokerPackage.set("$openApiBasePackage.invoker")
    configOptions.set(
        mapOf(
            "interfaceOnly" to "true",
            "useSpringBoot3" to "true",
            "useTags" to "true",
            "enumPropertyNaming" to "UPPERCASE",
            "serializationLibrary" to "jackson",
            "documentationProvider" to "springdoc",
            "annotationLibrary" to "swagger2",
            "useBeanValidation" to "true",
            "skipDefaultInterface" to "true",
            "requestMappingMode" to "api_interface",
        )
    )
}

tasks.named("compileKotlin") {
    dependsOn("openApiGenerate")
}

tasks.test {
    useJUnitPlatform()
}