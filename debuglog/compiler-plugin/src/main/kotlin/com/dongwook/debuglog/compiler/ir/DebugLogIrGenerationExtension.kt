package com.dongwook.debuglog.compiler.ir

import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import com.dongwook.debuglog.compiler.LogLevel

/**
 * IR 코드 생성 확장의 진입점.
 *
 * FIR 분석이 완료된 후 실행되며, IrModuleFragment(전체 모듈의 IR 트리)를
 * 받아서 DebugLogTransformer로 순회하며 변환함.
 */
class DebugLogIrGenerationExtension(
    private val logLevel: LogLevel
) : IrGenerationExtension {

    override fun generate(
        moduleFragment: IrModuleFragment,
        pluginContext: IrPluginContext
    ) {
        moduleFragment.transform(DebugLogTransformer(pluginContext, logLevel), null)
    }
}
