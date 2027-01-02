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

rootProject.name = "android-modern-samples"
include(":samples:androidx-web-compose")
include(":samples:androidx-biometric-compose")
include(":samples:androidx-adaptive-compose")
include(":samples:okhttp-httpengine")
include(":samples:media3-ui-compose")
include(":samples:androidx-core-pip")
include(":samples:mlkit-genai-speech")
include(":samples:mlkit-agent-storage")
