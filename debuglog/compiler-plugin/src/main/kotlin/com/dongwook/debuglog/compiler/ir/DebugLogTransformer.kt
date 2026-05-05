package com.dongwook.debuglog.compiler.ir

import com.dongwook.debuglog.LogLevel
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.builders.*
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.impl.IrVariableImpl
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrReturn
import org.jetbrains.kotlin.ir.expressions.impl.IrCatchImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrThrowImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrTryImpl
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.symbols.impl.IrVariableSymbolImpl
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.visitors.IrElementTransformerVoid
import org.jetbrains.kotlin.ir.visitors.transformChildrenVoid
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

private val DEBUG_LOG_FQ_NAME = FqName("com.dongwook.debuglog.DebugLog")

@OptIn(UnsafeDuringIrConstructionAPI::class)
class DebugLogTransformer(
    private val pluginContext: IrPluginContext,
    private val logLevel: LogLevel
) : IrElementTransformerVoid() {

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
            // 1. Entering Log
            +irCall(printlnFunction).apply {
                arguments[0] = irConcat().apply {
                    arguments.add(irString("⇢ ${declaration.name}("))
                    declaration.parameters.forEachIndexed { index, param ->
                        if (index > 0) arguments.add(irString(", "))
                        arguments.add(irString("${param.name}="))
                        arguments.add(irGet(param))
                    }
                    arguments.add(irString(")"))
                }
            }

            // 2. Intercept Returns
            originalBody.transformChildrenVoid(object : IrElementTransformerVoid() {
                override fun visitReturn(expression: IrReturn): IrExpression {
                    if (expression.returnTargetSymbol != declaration.symbol) return super.visitReturn(
                        expression
                    )

                    return irBlock(resultType = expression.type) {
                        val resultValue = expression.value
                        if (declaration.returnType == pluginContext.irBuiltIns.unitType) {
                            +irCall(printlnFunction).apply {
                                arguments[0] = irString("⇠ ${declaration.name} (finished)")
                            }
                            +expression
                        } else {
                            val temp = irTemporary(resultValue)
                            +irCall(printlnFunction).apply {
                                arguments[0] = irConcat().apply {
                                    arguments.add(irString("⇠ ${declaration.name} returning="))
                                    arguments.add(irGet(temp))
                                }
                            }
                            +irReturn(irGet(temp))
                        }
                    }
                }
            })

            // 3. Fallthrough for Unit
            if (declaration.returnType == pluginContext.irBuiltIns.unitType) {
                originalBody.statements.add(
                    irCall(printlnFunction).apply {
                        arguments[0] = irString("⇠ ${declaration.name} (finished)")
                    }
                )
            }

            // 4. Wrap with Try-Catch
            val throwableType = pluginContext.irBuiltIns.throwableType
            val catchParameter = IrVariableImpl(
                startOffset, endOffset,
                IrDeclarationOrigin.CATCH_PARAMETER,
                IrVariableSymbolImpl(),
                Name.identifier("e"),
                throwableType,
                isVar = false,
                isConst = false,
                isLateinit = false
            ).apply {
                parent = declaration
            }

            val tryBlock = irBlock(resultType = declaration.returnType) {
                for (statement in originalBody.statements) {
                    +statement
                }
            }

            val catchBlock = irBlock(resultType = declaration.returnType) {
                +irCall(printlnFunction).apply {
                    arguments[0] = irString("✘ ${declaration.name} (Exiting due to Exception)")
                }
                +IrThrowImpl(
                    startOffset, endOffset,
                    pluginContext.irBuiltIns.nothingType,
                    irGet(catchParameter)
                )
            }

            +IrTryImpl(
                startOffset = startOffset,
                endOffset = endOffset,
                type = declaration.returnType,
                tryResult = tryBlock,
                catches = listOf(
                    IrCatchImpl(
                        startOffset,
                        endOffset,
                        catchParameter,
                        catchBlock
                    )
                ),
                finallyExpression = null
            )
        }

        return super.visitSimpleFunction(declaration)
    }
}
