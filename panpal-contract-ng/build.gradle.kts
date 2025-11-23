plugins {
    kotlin("plugin.spring")
    `maven-publish`
    `java-library`
}

// Otherwise project does not work with publishToMavenLocal
configure<PublishingExtension> {
    publications {
        repositories {
            mavenLocal()
        }
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-validation")
}
