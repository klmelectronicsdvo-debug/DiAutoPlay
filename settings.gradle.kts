pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // libsu (root shell helper used by DiAuto) is only published on JitPack
        maven {
            url = uri("https://jitpack.io")
            content { includeGroupByRegex("com\\.github\\.topjohnwu.*") }
        }
    }
}

rootProject.name = "DiAutoPlay"
include(":app", ":diauto", ":contract", ":mobile", ":common", ":shared")
