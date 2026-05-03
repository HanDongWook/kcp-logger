plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-gradle-plugin`
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    implementation(libs.kotlin.gradle.plugin.api)
    compileOnly(projects.debuglog.compilerPlugin)
}

gradlePlugin {
    plugins {
        create("debugLog") {
            id = "com.dongwook.debuglog"
            implementationClass = "com.dongwook.debuglog.gradle.DebugLogGradlePlugin"
        }
    }
}

group = providers.gradleProperty("DEBUG_LOG_GROUP").get()
version = providers.gradleProperty("DEBUG_LOG_VERSION").get()

val generatedSourceDir = layout.buildDirectory.dir("generated/source/buildConfig/main")

val generateBuildConfig by tasks.registering {
    val pluginGroup = project.group.toString()
    val pluginVersion = project.version.toString()
    val outputDir = generatedSourceDir.get().asFile
    
    outputs.dir(outputDir)
    
    doLast {
        val file = File(outputDir, "com/dongwook/debuglog/gradle/BuildConfig.kt")
        file.parentFile.mkdirs()
        file.writeText("""
            package com.dongwook.debuglog.gradle
            
            internal object BuildConfig {
                const val GROUP_ID = "$pluginGroup"
                const val ARTIFACT_ID = "compiler-plugin"
                const val VERSION = "$pluginVersion"
            }
        """.trimIndent())
    }
}

sourceSets.main {
    java.srcDir(generateBuildConfig)
}
