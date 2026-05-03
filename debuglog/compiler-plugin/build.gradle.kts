plugins {
    alias(libs.plugins.kotlin.jvm)
}

group = providers.gradleProperty("DEBUG_LOG_GROUP").get()
version = providers.gradleProperty("DEBUG_LOG_VERSION").get()

kotlin {
    jvmToolchain(11)
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

dependencies {
    compileOnly(libs.kotlin.compiler.embeddable)
}
