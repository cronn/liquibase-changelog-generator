buildscript {
    dependencyLocking {
        lockAllConfigurations()
    }
}

plugins {
    id("com.gradleup.nmcp.settings") version "latest.release"
}

rootProject.name = "liquibase-changelog-generator"

include("postgresql")

rootProject.children.forEach { it.name = rootProject.name + "-" + it.name }

nmcpSettings {
    centralPortal {
        // Resolved eagerly: nmcp hands these to an isolated project action, which cannot carry
        // a lazy environment variable provider.
        username = providers.environmentVariable("MAVEN_CENTRAL_USERNAME").orNull
        password = providers.environmentVariable("MAVEN_CENTRAL_PASSWORD").orNull
    }
}
