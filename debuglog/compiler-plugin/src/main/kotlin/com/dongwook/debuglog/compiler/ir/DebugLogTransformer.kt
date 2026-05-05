package com.dongwook.debuglog.compiler.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irBlock
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.builders.irConcat
import org.jetbrains.kotlin.ir.builders.irGet
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name
import com.dongwook.debuglog.compiler.LogLevel
import org.jetbrains.kotlin.ir.expressions.impl.IrTryImpl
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
            // 진입 로그
            +irCall(printlnFunction).apply {
                arguments[0] = irConcat().apply {
                    arguments.add(irString("[$logLevel] Entering ${declaration.name}("))
                    declaration.parameters.forEachIndexed { index, param ->
                        if (index > 0) {
                            arguments.add(irString(", "))
                        }
                        arguments.add(irString("${param.name}="))
                        arguments.add(irGet(param))
                    }
                    arguments.add(irString(")"))
                }
            }

            // 원래 함수 본문과 퇴출 로그를 try-finally로 감싸기
            val tryBlock = irBlock(resultType = declaration.returnType) {
                for (statement in originalBody.statements) {
                    +statement
                }
            }

            val finallyBlock = irBlock(resultType = pluginContext.irBuiltIns.unitType) {
                +irCall(printlnFunction).apply {
                    arguments[0] = irString("[$logLevel] Exiting ${declaration.name}")
                }
            }

            +IrTryImpl(
                startOffset, endOffset, declaration.returnType,
                tryResult = tryBlock,
                catches = emptyList(),
                finallyExpression = finallyBlock
            )
        }

        return super.visitSimpleFunction(declaration)
    }
}
