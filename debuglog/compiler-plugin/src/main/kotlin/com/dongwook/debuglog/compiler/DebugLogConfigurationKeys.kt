package com.dongwook.debuglog.compiler

import org.jetbrains.kotlin.config.CompilerConfigurationKey
import com.dongwook.debuglog.LogLevel

object DebugLogConfigurationKeys {
    val ENABLED: CompilerConfigurationKey<Boolean> =
        CompilerConfigurationKey.create("Enable debug logging")
    val LOG_LEVEL: CompilerConfigurationKey<LogLevel> =
        CompilerConfigurationKey.create("Log level")
}
