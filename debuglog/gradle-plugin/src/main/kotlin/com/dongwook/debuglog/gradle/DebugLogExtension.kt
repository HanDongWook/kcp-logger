package com.dongwook.debuglog.gradle

enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARN, ERROR
}

open class DebugLogExtension {
    var enabled: Boolean = true
    var logLevel: LogLevel = LogLevel.DEBUG
}
