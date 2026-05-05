pluginManagement {
    repositories {
        google {
            // includeGroupByRegex의 regex에 맞는 플러그인은 다른 곳 뒤지지 말고 무조건 구글 서버에서만 가져오도록
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        mavenLocal()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        mavenLocal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "kcp-logger"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

include(":debuglog:annotations")
include(":debuglog:compiler-plugin")
include(":debuglog:gradle-plugin")
