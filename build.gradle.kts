plugins {
	kotlin("jvm") version "2.2.21" apply false
	kotlin("plugin.spring") version "2.2.21" apply false
	id("org.springframework.boot") version "4.0.0" apply false
	id("io.spring.dependency-management") version "1.1.7" apply false
	kotlin("plugin.jpa") version "2.2.21" apply false
}

group = "com.panpal"
version = "0.0.1-SNAPSHOT"
description = "PanPal Service - Multi-module Spring Boot project"

// Shared configuration for all subprojects
subprojects {
	group = "com.panpal"
	version = rootProject.version

	repositories {
		mavenLocal()
		mavenCentral()
		gradlePluginPortal()
	}

	// Apply common plugins to all subprojects
	apply(plugin = "org.jetbrains.kotlin.jvm")

	// Configure Java toolchain for all subprojects
	configure<JavaPluginExtension> {
		toolchain {
			languageVersion.set(JavaLanguageVersion.of(17))
		}
		sourceCompatibility = JavaVersion.VERSION_17
	}

	// Configure Kotlin compiler options for all subprojects
	tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
		compilerOptions {
			freeCompilerArgs.add("-Xjsr305=strict")
			jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
		}
	}

	// Configure testing for all subprojects
	tasks.withType<Test> {
		useJUnitPlatform()
	}

	// Configure dependency management for all subprojects
	apply(plugin = "io.spring.dependency-management")
	configure<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension> {
		dependencies {
			dependency("org.apache.logging.log4j:log4j-api:2.24.3")
			dependency("org.apache.logging.log4j:log4j-to-slf4j:2.24.3")
		}
	}
}
