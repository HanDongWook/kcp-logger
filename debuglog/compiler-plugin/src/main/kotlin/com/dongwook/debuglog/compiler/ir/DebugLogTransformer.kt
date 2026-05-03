package com.dongwook.debuglog.compiler.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.types.classOrNull
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name
import com.dongwook.debuglog.compiler.LogLevel
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI

private val DEBUG_LOG_FQ_NAME = FqName("com.dongwook.debuglog.DebugLog")

@OptIn(UnsafeDuringIrConstructionAPI::class)
class DebugLogTransformer(
    private val pluginContext: IrPluginContext,
    private val logLevel: LogLevel
) : IrElementTransformerVoid() {

    /**
     * println(Any?) 오버로드를 조회.
     */
    private val printlnFunction = pluginContext.finderForBuiltins().findFunctions(
        CallableId(FqName("kotlin.io"), Name.identifier("println"))
    ).single {
        it.owner.parameters.singleOrNull()?.type == pluginContext.irBuiltIns.anyNType
    }

    override fun visitSimpleFunction(declaration: IrSimpleFunction): IrStatement {
        if (!declaration.hasAnnotation(DEBUG_LOG_FQ_NAME)) {
            return super.visitSimpleFunction(declaration)
        }

        val originalBody = declaration.body as? IrBlockBody
            ?: return super.visitSimpleFunction(declaration)

        declaration.body = DeclarationIrBuilder(pluginContext, declaration.symbol).irBlockBody {
            // 1. 진입 로그
            +irCall(printlnFunction).apply {
                arguments[0] = irString(
                    "[$logLevel] Entering ${declaration.name}(${formatParameters(declaration)})"
                )
            }

            // 2. 원래 함수 본문
            for (statement in originalBody.statements) {
                +statement
            }

            // 3. 퇴출 로그
            +irCall(printlnFunction).apply {
                arguments[0] = irString("[$logLevel] Exiting ${declaration.name}")
            }
        }

        return super.visitSimpleFunction(declaration)
    }

    private fun formatParameters(function: IrSimpleFunction): String {
        return function.parameters.joinToString(", ") { param ->
            val typeName = param.type.classOrNull
                ?.owner?.name?.asString()
                ?: "Unknown"
            "${param.name}: $typeName"
        }
    }
}
