// Root aggregator project. No source of its own — see domain/, application/,
// infrastructure/, app/ for the four hexagonal Gradle modules. Shared
// versions live in gradle/libs.versions.toml.
//
// Kotlin/Spring/OpenAPI plugins are declared here with `apply false` so the
// Kotlin Gradle plugin is only ever loaded once; each module then applies
// them without a version via `id(...)`.
plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.plugin.spring) apply false
    alias(libs.plugins.kotlin.plugin.jpa) apply false
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
    alias(libs.plugins.openapi.generator) apply false
    alias(libs.plugins.sonarqube)
}

allprojects {
    group = "br.com.vertice"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

// Code coverage (consumed by Sonar). Integration tests from app/src/it also
// contribute when `integrationTest` is run before `sonar`.
subprojects {
    apply(plugin = "jacoco")

    sonar {
        properties {
            property("sonar.coverage.jacoco.xmlReportPaths", layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml").get().asFile.path)
        }
    }

    tasks.withType<Test>().configureEach {
        finalizedBy(tasks.withType<JacocoReport>())
    }
    tasks.withType<JacocoReport>().configureEach {
        reports { xml.required.set(true) }
        classDirectories.setFrom(classDirectories.files.map { dir -> fileTree(dir) { exclude("**/rest/generated/**") } })
        executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/*.exec") })
    }
}

// Analysis: `./gradlew test integrationTest sonar` with the token supplied via the
// SONAR_TOKEN environment variable (never commit it). Host defaults to local SonarQube.
sonar {
    properties {
        property("sonar.projectKey", "emerion-dashboard-api")
        property("sonar.projectName", "emerion-dashboard-api")
        property("sonar.host.url", providers.environmentVariable("SONAR_HOST_URL").orElse("http://localhost:9000").get())
        property("sonar.exclusions", "**/build/generated/**,**/generated/openapi/**")
        property("sonar.coverage.exclusions", "**/build/generated/**,**/entity/**,**/projection/**")
    }
}