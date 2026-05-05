subprojects {
    group = providers.gradleProperty("DEBUG_LOG_GROUP").get()
    version = providers.gradleProperty("DEBUG_LOG_VERSION").get()
}
