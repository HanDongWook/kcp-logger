plugins {
    alias(libs.plugins.kotlin.jvm)
    `maven-publish`
}

group = providers.gradleProperty("DEBUG_LOG_GROUP").get()
version = providers.gradleProperty("DEBUG_LOG_VERSION").get()

kotlin {
    jvmToolchain(11)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
