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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Medroid"

include(":app")
include(":core")
include(":design")
include(":home")
include(":info")
include(":info:api")
include(":info:impl")
include(":packages")
include(":packages:api")
include(":packages:impl")
include(":devtoolbox")
include(":devtoolbox:api")
include(":devtoolbox:impl")
include(":network")
include(":network:api")
include(":network:impl")
