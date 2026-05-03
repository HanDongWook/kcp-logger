package com.dongwook.debuglog.compiler

import org.jetbrains.kotlin.config.CompilerConfigurationKey

object DebugLogConfigurationKeys {
    val ENABLED: CompilerConfigurationKey<Boolean> =
        CompilerConfigurationKey.create("Enable debug logging")
    val LOG_LEVEL: CompilerConfigurationKey<LogLevel> =
        CompilerConfigurationKey.create("Log level")
}
