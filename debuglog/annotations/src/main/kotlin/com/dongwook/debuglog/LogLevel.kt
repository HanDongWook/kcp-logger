package com.dongwook.debuglog

enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARN, ERROR;

    companion object {
        fun fromString(value: String): LogLevel {
            return runCatching { valueOf(value.uppercase()) }.getOrDefault(DEBUG)
        }
    }
}
