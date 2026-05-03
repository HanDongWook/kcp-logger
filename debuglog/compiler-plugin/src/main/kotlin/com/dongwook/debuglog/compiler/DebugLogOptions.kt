package com.dongwook.debuglog.compiler

object DebugLogPlugin {
    const val PLUGIN_ID = "com.dongwook.debuglog"
    
    const val OPTION_ENABLED = "enabled"
    const val OPTION_LOG_LEVEL = "logLevel"
}

enum class LogLevel {
    DEBUG, INFO, WARN, ERROR;
    
    companion object {
        fun fromString(value: String): LogLevel {
            return runCatching { valueOf(value.uppercase()) }.getOrDefault(DEBUG)
        }
    }
}
