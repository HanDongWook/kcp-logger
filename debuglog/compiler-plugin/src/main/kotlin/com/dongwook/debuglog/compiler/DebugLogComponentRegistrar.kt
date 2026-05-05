package com.dongwook.debuglog.compiler

import com.dongwook.debuglog.LogLevel
import com.dongwook.debuglog.compiler.ir.DebugLogIrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration

// import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

@OptIn(ExperimentalCompilerApi::class)
class DebugLogComponentRegistrar : CompilerPluginRegistrar() {

    override val pluginId: String = DebugLogPlugin.PLUGIN_ID

    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {

        val enabled = configuration.get(DebugLogConfigurationKeys.ENABLED) ?: true
        if (!enabled) return  // 비활성화 시 확장 미등록 → 컴파일 오버헤드 없음

        val logLevel = configuration.get(DebugLogConfigurationKeys.LOG_LEVEL) ?: LogLevel.DEBUG

        // FIR 확장: 프론트엔드 분석 단계 (유효성 검사, 진단)
        // FirExtensionRegistrarAdapter.registerExtension(
        //     DebugLogFirExtensionRegistrar(logLevel)
        // )

        // IR 확장: 백엔드 코드 생성 단계 (실제 코드 변환)
        IrGenerationExtension.registerExtension(
            DebugLogIrGenerationExtension(logLevel)
        )
    }
}
