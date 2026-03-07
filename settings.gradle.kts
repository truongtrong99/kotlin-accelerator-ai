pluginManagement {
    includeBuild("build-logic")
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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Kotlin Accelerator AI"
include(":app")
include(":core")
include(":data")
include(":domain")
include(":secrets")
include(":theme")
include(":ui-components")
include(":feature:game")
include(":feature:menu")
include(":feature:leaderboard")
include(":feature:settings")
