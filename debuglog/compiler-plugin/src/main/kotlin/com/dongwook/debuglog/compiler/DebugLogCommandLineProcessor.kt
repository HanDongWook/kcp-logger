package com.dongwook.debuglog.compiler

import com.dongwook.debuglog.LogLevel
import org.jetbrains.kotlin.compiler.plugin.AbstractCliOption
import org.jetbrains.kotlin.compiler.plugin.CliOption
import org.jetbrains.kotlin.compiler.plugin.CommandLineProcessor
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration

@OptIn(ExperimentalCompilerApi::class)
class DebugLogCommandLineProcessor : CommandLineProcessor {

    override val pluginId: String = DebugLogPlugin.PLUGIN_ID

    override val pluginOptions: Collection<AbstractCliOption> = listOf(
        CliOption(
            optionName = DebugLogPlugin.OPTION_ENABLED,
            valueDescription = "<true|false>",
            description = "Enable debug logging transformation",
            required = false
        ),
        CliOption(
            optionName = DebugLogPlugin.OPTION_LOG_LEVEL,
            valueDescription = "<${LogLevel.entries.joinToString("|")}>",
            description = "Minimum log level",
            required = false
        )
    )

    override fun processOption(
        option: AbstractCliOption,
        value: String,
        configuration: CompilerConfiguration
    ) {
        when (option.optionName) {
            DebugLogPlugin.OPTION_ENABLED -> configuration.put(
                DebugLogConfigurationKeys.ENABLED,
                value.toBoolean()
            )

            DebugLogPlugin.OPTION_LOG_LEVEL -> configuration.put(
                DebugLogConfigurationKeys.LOG_LEVEL,
                LogLevel.fromString(value)
            )
        }
    }
}
