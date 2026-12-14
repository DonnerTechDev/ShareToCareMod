pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
    create(rootProject) {
        // Every Minecraft version gets its own subproject in versions/<version>,
        // all built from the shared src/ directory.
        versions("1.21.1", "1.21.11", "26.1.2", "26.3", "26.4")
        vcsVersion = "1.21.1"
    }
}

rootProject.name = "share-to-care"
