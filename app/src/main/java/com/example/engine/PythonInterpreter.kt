package com.example.engine

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

private class ReturnSignal(val value: PyValue) : Exception()
private class BreakSignal : Exception()
private class ContinueSignal : Exception()

class PythonInterpreter(
    private val stdinLines: List<String> = emptyList(),
    private val maxSteps: Int = 12_000,
    private val recordTrace: Boolean = false
) {
    private val outputBuilder = StringBuilder()
    private val traceFrames = mutableListOf<TraceFrame>()
    private var stdinIndex = 0
    private var steps = 0

    fun execute(source: String): ExecutionResult {
        outputBuilder.clear()
        traceFrames.clear()
        stdinIndex = 0
        steps = 0
        return try {
            val tokens = PythonLexer(source).tokenize()
            val stmts = PythonParser(tokens).parseProgram()
            val globalEnv = PyEnvironment()
            execBlock(stmts, globalEnv)
            ExecutionResult(
                output = outputBuilder.toString().trimEnd('\n'),
                traceFrames = traceFrames.toList()
            )
        } catch (e: PythonException) {
            ExecutionResult(
                output = outputBuilder.toString().trimEnd('\n'),
                error = e,
                explanation = SmartMistakeExplainer.explainException(e, source),
                traceFrames = traceFrames.toList()
            )
        } catch (e: Exception) {
            val pyErr = PyRuntimeError(1, e.message ?: "Unexpected error while running code")
            ExecutionResult(
                output = outputBuilder.toString().trimEnd('\n'),
                error = pyErr,
                explanation = SmartMistakeExplainer.explainException(pyErr, source),
                traceFrames = traceFrames.toList()
            )
        }
    }

    private fun captureTraceSnapshot(line: Int, env: PyEnvironment) {
        if (!recordTrace || traceFrames.size >= 120) return
        val vars = linkedMapOf<String, String>()
        // Collect visible variables (skip internal functions/classes unless helpful)
        var cursor: PyEnvironment? = env
        val chain = mutableListOf<PyEnvironment>()
        while (cursor != null) {
            chain.add(cursor)
            cursor = cursor.parent
        }
        for (scope in chain.asReversed()) {
            for ((k, v) in scope.values) {
                if (v !is PyFunction && v !is PyClass) {
                    vars[k] = v.toDisplayString()
                }
            }
        }
        traceFrames.add(
            TraceFrame(
                stepNumber = traceFrames.size + 1,
                line = line,
                variables = vars,
                outputSoFar = outputBuilder.toString().trimEnd('\n')
            )
        )
    }

    private fun tick(line: Int) {
        steps++
        if (steps > maxSteps) {
            throw PyInfiniteLoopError(
                line,
                "Program ran for more than $maxSteps steps and was stopped to prevent freezing."
            )
        }
    }

    private fun execBlock(stmts: List<Stmt>, env: PyEnvironment) {
        for (stmt in stmts) {
            execStmt(stmt, env)
            if (stmt !is IfStmt && stmt !is ForStmt && stmt !is WhileStmt && stmt !is DefStmt && stmt !is ClassStmt) {
                captureTraceSnapshot(stmt.line, env)
            }
        }
    }

    private fun execStmt(stmt: Stmt, env: PyEnvironment) {
        tick(stmt.line)
        when (stmt) {
            is ExprStmt -> evalExpr(stmt.expr, env)
            is PassStmt -> Unit
            is BreakStmt -> throw BreakSignal()
            is ContinueStmt -> throw ContinueSignal()
            is ReturnStmt -> {
                val v = stmt.value?.let { evalExpr(it, env) } ?: PyNone
                throw ReturnSignal(v)
            }
            is AssignStmt -> {
                val value = evalExpr(stmt.value, env)
                if (stmt.targets.size == 1) {
                    assignTarget(stmt.targets[0], value, env, stmt.line)
                } else {
                    val items = toIterableList(value, stmt.line)
                    if (items.size != stmt.targets.size) {
                        throw PyValueError(stmt.line, "expected ${stmt.targets.size} values to unpack, got ${items.size}")
                    }
                    stmt.targets.zip(items).forEach { (t, v) -> assignTarget(t, v, env, stmt.line) }
                }
            }
            is AugAssignStmt -> {
                val current = readTarget(stmt.target, env, stmt.line)
                val rhs = evalExpr(stmt.value, env)
                val binOp = when (stmt.op) {
                    TokenType.PLUS_ASSIGN -> TokenType.PLUS
                    TokenType.MINUS_ASSIGN -> TokenType.MINUS
                    TokenType.STAR_ASSIGN -> TokenType.STAR
                    TokenType.SLASH_ASSIGN -> TokenType.SLASH
                    TokenType.DOUBLE_SLASH_ASSIGN -> TokenType.DOUBLE_SLASH
                    TokenType.PERCENT_ASSIGN -> TokenType.PERCENT
                    else -> throw PySyntaxError(stmt.line, "Unsupported augmented assignment")
                }
                val updated = applyBinary(current, binOp, rhs, stmt.line)
                assignTarget(stmt.target, updated, env, stmt.line)
            }
            is IfStmt -> {
                var matched = false
                for ((cond, body) in stmt.branches) {
                    if (evalExpr(cond, env).isTruthy()) {
                        execBlock(body, env)
                        matched = true
                        break
                    }
                }
                if (!matched && stmt.elseBody.isNotEmpty()) {
                    execBlock(stmt.elseBody, env)
                }
            }
            is ForStmt -> {
                val iterableVal = evalExpr(stmt.iterable, env)
                val items = toIterableList(iterableVal, stmt.line)
                for (item in items) {
                    tick(stmt.line)
                    if (stmt.varNames.size == 1) {
                        env.define(stmt.varNames[0], item)
                    } else {
                        val sub = toIterableList(item, stmt.line)
                        if (sub.size != stmt.varNames.size) {
                            throw PyValueError(stmt.line, "cannot unpack ${sub.size} values into ${stmt.varNames.size} variables")
                        }
                        stmt.varNames.zip(sub).forEach { (n, v) -> env.define(n, v) }
                    }
                    try {
                        execBlock(stmt.body, env)
                    } catch (_: BreakSignal) {
                        break
                    } catch (_: ContinueSignal) {
                        continue
                    }
                }
            }
            is WhileStmt -> {
                while (evalExpr(stmt.condition, env).isTruthy()) {
                    tick(stmt.line)
                    try {
                        execBlock(stmt.body, env)
                    } catch (_: BreakSignal) {
                        break
                    } catch (_: ContinueSignal) {
                        continue
                    }
                }
            }
            is DefStmt -> {
                val fn = PyFunction(stmt.name, stmt.params, stmt.defaults, stmt.body, env)
                env.define(stmt.name, fn)
            }
            is ClassStmt -> {
                val superClass = stmt.baseName?.let {
                    val found = env.get(it) ?: throw PyNameError(stmt.line, "name '$it' is not defined")
                    found as? PyClass ?: throw PyTypeError(stmt.line, "'$it' is not a class")
                }
                val classEnv = PyEnvironment(env)
                execBlock(stmt.body, classEnv)
                val methods = classEnv.values.filterValues { it is PyFunction }
                    .mapValues { it.value as PyFunction }
                env.define(stmt.name, PyClass(stmt.name, superClass, methods))
            }
            is TryStmt -> {
                try {
                    execBlock(stmt.tryBody, env)
                } catch (e: PythonException) {
                    if (e is PyInfiniteLoopError) throw e
                    execBlock(stmt.exceptBody, env)
                }
            }
        }
    }

    private fun readTarget(target: AssignTarget, env: PyEnvironment, line: Int): PyValue = when (target) {
        is VarTarget -> env.get(target.name) ?: throw PyNameError(line, "name '${target.name}' is not defined")
        is IndexTarget -> evalIndex(evalExpr(target.obj, env), evalExpr(target.index, env), line)
        is AttrTarget -> {
            val obj = evalExpr(target.obj, env)
            if (obj is PyInstance) {
                obj.fields[target.attr] ?: throw PyAttributeError(line, "'${obj.klass.name}' object has no attribute '${target.attr}'")
            } else {
                throw PyAttributeError(line, "'${obj.typeName()}' object has no attribute '${target.attr}'")
            }
        }
    }

    private fun assignTarget(target: AssignTarget, value: PyValue, env: PyEnvironment, line: Int) {
        when (target) {
            is VarTarget -> env.define(target.name, value)
            is IndexTarget -> {
                val obj = evalExpr(target.obj, env)
                val idx = evalExpr(target.index, env)
                when (obj) {
                    is PyList -> {
                        val rawIdx = (idx as? PyInt)?.value?.toInt()
                            ?: throw PyTypeError(line, "list indices must be integers, not ${idx.typeName()}")
                        val realIdx = if (rawIdx < 0) obj.items.size + rawIdx else rawIdx
                        if (realIdx !in obj.items.indices) {
                            throw PyIndexError(line, "list assignment index $rawIdx out of range")
                        }
                        obj.items[realIdx] = value
                    }
                    is PyDict -> obj.entries[idx] = value
                    else -> throw PyTypeError(line, "'${obj.typeName()}' object does not support item assignment")
                }
            }
            is AttrTarget -> {
                val obj = evalExpr(target.obj, env)
                if (obj is PyInstance) {
                    obj.fields[target.attr] = value
                } else {
                    throw PyAttributeError(line, "cannot set attribute '${target.attr}' on '${obj.typeName()}'")
                }
            }
        }
    }

    private fun evalExpr(expr: Expr, env: PyEnvironment): PyValue {
        tick(expr.line)
        return when (expr) {
            is IntLit -> PyInt(expr.value)
            is FloatLit -> PyFloat(expr.value)
            is BoolLit -> PyBool(expr.value)
            is StringLit -> PyString(expr.value)
            is NoneLit -> PyNone
            is FStringExpr -> evalFString(expr.raw, env, expr.line)
            is VarExpr -> env.get(expr.name) ?: throw PyNameError(expr.line, "name '${expr.name}' is not defined")
            is ListLit -> PyList(expr.elements.map { evalExpr(it, env) }.toMutableList())
            is TupleLit -> PyTuple(expr.elements.map { evalExpr(it, env) })
            is DictLit -> {
                val map = linkedMapOf<PyValue, PyValue>()
                for ((kExpr, vExpr) in expr.pairs) {
                    map[evalExpr(kExpr, env)] = evalExpr(vExpr, env)
                }
                PyDict(map)
            }
            is ListCompExpr -> {
                val items = toIterableList(evalExpr(expr.iterable, env), expr.line)
                val result = mutableListOf<PyValue>()
                val compEnv = PyEnvironment(env)
                for (item in items) {
                    compEnv.define(expr.varName, item)
                    if (expr.condition == null || evalExpr(expr.condition, compEnv).isTruthy()) {
                        result.add(evalExpr(expr.element, compEnv))
                    }
                }
                PyList(result)
            }
            is UnaryExpr -> {
                val v = evalExpr(expr.operand, env)
                when (expr.op) {
                    TokenType.NOT -> PyBool(!v.isTruthy())
                    TokenType.MINUS -> when (v) {
                        is PyInt -> PyInt(-v.value)
                        is PyFloat -> PyFloat(-v.value)
                        is PyBool -> PyInt(if (v.value) -1L else 0L)
                        else -> throw PyTypeError(expr.line, "bad operand type for unary -: '${v.typeName()}'")
                    }
                    TokenType.PLUS -> when (v) {
                        is PyInt, is PyFloat -> v
                        is PyBool -> PyInt(if (v.value) 1L else 0L)
                        else -> throw PyTypeError(expr.line, "bad operand type for unary +: '${v.typeName()}'")
                    }
                    else -> throw PySyntaxError(expr.line, "unsupported unary operator")
                }
            }
            is BinaryExpr -> {
                when (expr.op) {
                    TokenType.AND -> {
                        val l = evalExpr(expr.left, env)
                        if (!l.isTruthy()) l else evalExpr(expr.right, env)
                    }
                    TokenType.OR -> {
                        val l = evalExpr(expr.left, env)
                        if (l.isTruthy()) l else evalExpr(expr.right, env)
                    }
                    else -> applyBinary(evalExpr(expr.left, env), expr.op, evalExpr(expr.right, env), expr.line)
                }
            }
            is CompareExpr -> {
                var currentLeft = evalExpr(expr.left, env)
                for (i in expr.ops.indices) {
                    val right = evalExpr(expr.comparators[i], env)
                    if (!evalComparison(currentLeft, expr.ops[i], right, expr.line)) {
                        return PyBool(false)
                    }
                    currentLeft = right
                }
                PyBool(true)
            }
            is TernaryExpr -> {
                if (evalExpr(expr.condition, env).isTruthy()) evalExpr(expr.ifTrue, env)
                else evalExpr(expr.ifFalse, env)
            }
            is IndexExpr -> evalIndex(evalExpr(expr.obj, env), evalExpr(expr.index, env), expr.line)
            is SliceExpr -> evalSlice(expr, env)
            is AttrExpr -> evalAttr(evalExpr(expr.obj, env), expr.name, expr.line)
            is CallExpr -> evalCall(expr, env)
        }
    }

    private fun evalFString(raw: String, env: PyEnvironment, line: Int): PyString {
        val sb = StringBuilder()
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            if (c == '{') {
                if (i + 1 < raw.length && raw[i + 1] == '{') {
                    sb.append('{'); i += 2; continue
                }
                val end = raw.indexOf('}', i + 1)
                if (end == -1) throw PySyntaxError(line, "f-string: expecting '}'")
                val inner = raw.substring(i + 1, end)
                val colonIdx = inner.indexOf(':')
                val exprText = if (colonIdx >= 0) inner.substring(0, colonIdx).trim() else inner.trim()
                val fmtSpec = if (colonIdx >= 0) inner.substring(colonIdx + 1).trim() else null
                val subTokens = PythonLexer(exprText).tokenize()
                val subExpr = PythonParser(subTokens).parseSingleExpression()
                val value = evalExpr(subExpr, env)
                sb.append(formatValue(value, fmtSpec, line))
                i = end + 1
            } else if (c == '}' && i + 1 < raw.length && raw[i + 1] == '}') {
                sb.append('}'); i += 2
            } else {
                sb.append(c); i++
            }
        }
        return PyString(sb.toString())
    }

    private fun formatValue(value: PyValue, spec: String?, line: Int): String {
        if (spec.isNullOrEmpty()) return value.toDisplayString()
        val fMatch = Regex("""^\.(\d+)f$""").matchEntire(spec)
        if (fMatch != null) {
            val digits = fMatch.groupValues[1].toInt()
            val num = toDouble(value, line)
            return "%.${digits}f".format(Locale.US, num)
        }
        return value.toDisplayString()
    }

    private fun applyBinary(l: PyValue, op: TokenType, r: PyValue, line: Int): PyValue {
        return when (op) {
            TokenType.PLUS -> when {
                l is PyString && r is PyString -> PyString(l.value + r.value)
                l is PyList && r is PyList -> PyList((l.items + r.items).toMutableList())
                l is PyTuple && r is PyTuple -> PyTuple(l.items + r.items)
                isNumeric(l) && isNumeric(r) -> numericOp(l, r, line, { a, b -> a + b }, { a, b -> a + b })
                else -> throw PyTypeError(
                    line,
                    "unsupported operand type(s) for +: '${l.typeName()}' and '${r.typeName()}'"
                )
            }
            TokenType.MINUS -> {
                if (isNumeric(l) && isNumeric(r)) numericOp(l, r, line, { a, b -> a - b }, { a, b -> a - b })
                else throw PyTypeError(line, "unsupported operand type(s) for -: '${l.typeName()}' and '${r.typeName()}'")
            }
            TokenType.STAR -> when {
                l is PyString && r is PyInt -> PyString(l.value.repeat(r.value.toInt().coerceAtLeast(0)))
                l is PyInt && r is PyString -> PyString(r.value.repeat(l.value.toInt().coerceAtLeast(0)))
                l is PyList && r is PyInt -> {
                    val out = mutableListOf<PyValue>()
                    repeat(r.value.toInt().coerceAtLeast(0)) { out.addAll(l.items) }
                    PyList(out)
                }
                isNumeric(l) && isNumeric(r) -> numericOp(l, r, line, { a, b -> a * b }, { a, b -> a * b })
                else -> throw PyTypeError(line, "can't multiply sequence by non-int of type '${r.typeName()}'")
            }
            TokenType.SLASH -> {
                if (!isNumeric(l) || !isNumeric(r)) {
                    throw PyTypeError(line, "unsupported operand type(s) for /: '${l.typeName()}' and '${r.typeName()}'")
                }
                val denom = toDouble(r, line)
                if (denom == 0.0) throw PyZeroDivisionError(line, "division by zero")
                PyFloat(toDouble(l, line) / denom)
            }
            TokenType.DOUBLE_SLASH -> {
                if (!isNumeric(l) || !isNumeric(r)) {
                    throw PyTypeError(line, "unsupported operand type(s) for //: '${l.typeName()}' and '${r.typeName()}'")
                }
                val denom = toDouble(r, line)
                if (denom == 0.0) throw PyZeroDivisionError(line, "integer division or modulo by zero")
                val res = floor(toDouble(l, line) / denom)
                if (l is PyFloat || r is PyFloat) PyFloat(res) else PyInt(res.toLong())
            }
            TokenType.PERCENT -> {
                if (!isNumeric(l) || !isNumeric(r)) {
                    throw PyTypeError(line, "unsupported operand type(s) for %: '${l.typeName()}' and '${r.typeName()}'")
                }
                val denom = toDouble(r, line)
                if (denom == 0.0) throw PyZeroDivisionError(line, "integer division or modulo by zero")
                if (l is PyFloat || r is PyFloat) {
                    val a = toDouble(l, line)
                    PyFloat(((a % denom) + denom) % denom)
                } else {
                    val a = toLong(l)
                    val b = toLong(r)
                    PyInt(Math.floorMod(a, b))
                }
            }
            TokenType.DOUBLE_STAR -> {
                if (!isNumeric(l) || !isNumeric(r)) {
                    throw PyTypeError(line, "unsupported operand type(s) for **: '${l.typeName()}' and '${r.typeName()}'")
                }
                val res = toDouble(l, line).pow(toDouble(r, line))
                if (l is PyFloat || r is PyFloat || (r is PyInt && r.value < 0)) PyFloat(res)
                else PyInt(res.toLong())
            }
            else -> throw PySyntaxError(line, "unsupported operator")
        }
    }

    private fun evalComparison(l: PyValue, op: String, r: PyValue, line: Int): Boolean {
        return when (op) {
            "==" -> pyEquals(l, r)
            "!=" -> !pyEquals(l, r)
            "is" -> l === r || (l is PyNone && r is PyNone) || (l is PyBool && r is PyBool && l.value == r.value)
            "is not" -> !evalComparison(l, "is", r, line)
            "in" -> evalIn(l, r, line)
            "not in" -> !evalIn(l, r, line)
            "<", "<=", ">", ">=" -> {
                val cmp = compareValues(l, r, line)
                when (op) {
                    "<" -> cmp < 0
                    "<=" -> cmp <= 0
                    ">" -> cmp > 0
                    else -> cmp >= 0
                }
            }
            else -> false
        }
    }

    private fun pyEquals(a: PyValue, b: PyValue): Boolean = when {
        isNumeric(a) && isNumeric(b) -> toDoubleSafe(a) == toDoubleSafe(b)
        else -> a == b
    }

    private fun compareValues(a: PyValue, b: PyValue, line: Int): Int = when {
        isNumeric(a) && isNumeric(b) -> toDoubleSafe(a).compareTo(toDoubleSafe(b))
        a is PyString && b is PyString -> a.value.compareTo(b.value)
        else -> throw PyTypeError(line, "cannot compare '${a.typeName()}' and '${b.typeName()}'")
    }

    private fun evalIn(needle: PyValue, haystack: PyValue, line: Int): Boolean = when (haystack) {
        is PyString -> {
            val s = needle as? PyString ?: throw PyTypeError(line, "'in <string>' requires string as left operand")
            haystack.value.contains(s.value)
        }
        is PyList -> haystack.items.any { pyEquals(it, needle) }
        is PyTuple -> haystack.items.any { pyEquals(it, needle) }
        is PyDict -> haystack.entries.keys.any { pyEquals(it, needle) }
        is PyRange -> needle is PyInt && haystack.toList().contains(needle.value)
        else -> throw PyTypeError(line, "argument of type '${haystack.typeName()}' is not iterable")
    }

    private fun evalIndex(obj: PyValue, idx: PyValue, line: Int): PyValue = when (obj) {
        is PyList -> {
            val raw = (idx as? PyInt)?.value?.toInt()
                ?: throw PyTypeError(line, "list indices must be integers, not ${idx.typeName()}")
            val real = if (raw < 0) obj.items.size + raw else raw
            if (real !in obj.items.indices) throw PyIndexError(line, "list index $raw out of range (list length is ${obj.items.size})")
            obj.items[real]
        }
        is PyTuple -> {
            val raw = (idx as? PyInt)?.value?.toInt()
                ?: throw PyTypeError(line, "tuple indices must be integers, not ${idx.typeName()}")
            val real = if (raw < 0) obj.items.size + raw else raw
            if (real !in obj.items.indices) throw PyIndexError(line, "tuple index $raw out of range")
            obj.items[real]
        }
        is PyString -> {
            val raw = (idx as? PyInt)?.value?.toInt()
                ?: throw PyTypeError(line, "string indices must be integers, not ${idx.typeName()}")
            val real = if (raw < 0) obj.value.length + raw else raw
            if (real !in obj.value.indices) throw PyIndexError(line, "string index $raw out of range")
            PyString(obj.value[real].toString())
        }
        is PyDict -> obj.entries[idx] ?: throw PyKeyError(line, "key ${idx.toReprString()} not found")
        else -> throw PyTypeError(line, "'${obj.typeName()}' object is not subscriptable")
    }

    private fun evalSlice(expr: SliceExpr, env: PyEnvironment): PyValue {
        val obj = evalExpr(expr.obj, env)
        val stepVal = expr.step?.let { (evalExpr(it, env) as? PyInt)?.value?.toInt() ?: throw PyTypeError(expr.line, "slice step must be an integer") } ?: 1
        if (stepVal == 0) throw PyValueError(expr.line, "slice step cannot be zero")

        fun computeIndices(length: Int): List<Int> {
            val rawStart = expr.start?.let { (evalExpr(it, env) as? PyInt)?.value?.toInt() ?: throw PyTypeError(expr.line, "slice indices must be integers") }
            val rawStop = expr.stop?.let { (evalExpr(it, env) as? PyInt)?.value?.toInt() ?: throw PyTypeError(expr.line, "slice indices must be integers") }
            val start = if (rawStart == null) {
                if (stepVal > 0) 0 else length - 1
            } else {
                val s = if (rawStart < 0) length + rawStart else rawStart
                if (stepVal > 0) s.coerceIn(0, length) else s.coerceIn(-1, length - 1)
            }
            val stop = if (rawStop == null) {
                if (stepVal > 0) length else -1
            } else {
                val s = if (rawStop < 0) length + rawStop else rawStop
                if (stepVal > 0) s.coerceIn(0, length) else s.coerceIn(-1, length - 1)
            }
            val result = mutableListOf<Int>()
            var i = start
            if (stepVal > 0) {
                while (i < stop) { result.add(i); i += stepVal }
            } else {
                while (i > stop) { result.add(i); i += stepVal }
            }
            return result
        }

        return when (obj) {
            is PyString -> PyString(computeIndices(obj.value.length).map { obj.value[it] }.joinToString(""))
            is PyList -> PyList(computeIndices(obj.items.size).map { obj.items[it] }.toMutableList())
            is PyTuple -> PyTuple(computeIndices(obj.items.size).map { obj.items[it] })
            else -> throw PyTypeError(expr.line, "'${obj.typeName()}' object is not subscriptable")
        }
    }

    private fun evalAttr(obj: PyValue, name: String, line: Int): PyValue {
        if (obj is PyInstance) {
            obj.fields[name]?.let { return it }
            obj.klass.findMethod(name)?.let { return PyBoundMethod(obj, it) }
            throw PyAttributeError(line, "'${obj.klass.name}' object has no attribute '$name'")
        }
        throw PyAttributeError(line, "'${obj.typeName()}' object has no attribute '$name'")
    }

    private fun evalCall(call: CallExpr, env: PyEnvironment): PyValue {
        // Method call on built-in types (str, list, dict)
        if (call.callee is AttrExpr) {
            val receiver = evalExpr(call.callee.obj, env)
            val args = call.args.map { evalExpr(it, env) }
            val kwargs = call.kwargs.mapValues { evalExpr(it.value, env) }
            if (receiver is PyInstance) {
                val method = receiver.klass.findMethod(call.callee.name)
                    ?: throw PyAttributeError(call.line, "'${receiver.klass.name}' object has no attribute '${call.callee.name}'")
                return invokeFunction(method, listOf(receiver) + args, kwargs, call.line)
            }
            return invokeBuiltinMethod(receiver, call.callee.name, args, call.line)
        }

        // Built-in global functions
        if (call.callee is VarExpr && env.get(call.callee.name) == null) {
            val args = call.args.map { evalExpr(it, env) }
            val kwargs = call.kwargs.mapValues { evalExpr(it.value, env) }
            invokeBuiltinFunction(call.callee.name, args, kwargs, call.line)?.let { return it }
        }

        val calleeVal = evalExpr(call.callee, env)
        val args = call.args.map { evalExpr(it, env) }
        val kwargs = call.kwargs.mapValues { evalExpr(it.value, env) }

        return when (calleeVal) {
            is PyFunction -> invokeFunction(calleeVal, args, kwargs, call.line)
            is PyBoundMethod -> invokeFunction(calleeVal.function, listOf(calleeVal.instance) + args, kwargs, call.line)
            is PyClass -> {
                val instance = PyInstance(calleeVal)
                calleeVal.findMethod("__init__")?.let { initFn ->
                    invokeFunction(initFn, listOf(instance) + args, kwargs, call.line)
                }
                instance
            }
            else -> throw PyTypeError(call.line, "'${calleeVal.typeName()}' object is not callable")
        }
    }

    private fun invokeFunction(
        fn: PyFunction,
        args: List<PyValue>,
        kwargs: Map<String, PyValue>,
        line: Int
    ): PyValue {
        val localEnv = PyEnvironment(fn.closure)
        for ((index, param) in fn.params.withIndex()) {
            when {
                index < args.size -> localEnv.define(param, args[index])
                kwargs.containsKey(param) -> localEnv.define(param, kwargs[param]!!)
                fn.defaults.containsKey(param) -> localEnv.define(param, evalExpr(fn.defaults[param]!!, fn.closure))
                else -> throw PyTypeError(line, "${fn.name}() missing required argument: '$param'")
            }
        }
        return try {
            execBlock(fn.body, localEnv)
            PyNone
        } catch (r: ReturnSignal) {
            r.value
        }
    }

    private fun invokeBuiltinFunction(
        name: String,
        args: List<PyValue>,
        kwargs: Map<String, PyValue>,
        line: Int
    ): PyValue? = when (name) {
        "print" -> {
            val sep = (kwargs["sep"] as? PyString)?.value ?: " "
            val end = (kwargs["end"] as? PyString)?.value ?: "\n"
            outputBuilder.append(args.joinToString(sep) { it.toDisplayString() }).append(end)
            PyNone
        }
        "input" -> {
            // Note: prompts in input("...") are omitted from stdout during automated tests if stdin is provided,
            // matching clean competitive/lesson test harnesses while returning next stdin line
            val value = if (stdinIndex < stdinLines.size) stdinLines[stdinIndex++] else ""
            PyString(value)
        }
        "len" -> {
            if (args.size != 1) throw PyTypeError(line, "len() takes exactly one argument")
            val sz = when (val v = args[0]) {
                is PyString -> v.value.length
                is PyList -> v.items.size
                is PyTuple -> v.items.size
                is PyDict -> v.entries.size
                is PyRange -> v.toList().size
                else -> throw PyTypeError(line, "object of type '${v.typeName()}' has no len()")
            }
            PyInt(sz.toLong())
        }
        "int" -> {
            if (args.isEmpty()) PyInt(0)
            else when (val v = args[0]) {
                is PyInt -> v
                is PyFloat -> PyInt(v.value.toLong())
                is PyBool -> PyInt(if (v.value) 1 else 0)
                is PyString -> v.value.trim().toLongOrNull()?.let { PyInt(it) }
                    ?: throw PyValueError(line, "invalid literal for int(): '${v.value}'")
                else -> throw PyTypeError(line, "cannot convert '${v.typeName()}' to int")
            }
        }
        "float" -> {
            if (args.isEmpty()) PyFloat(0.0)
            else when (val v = args[0]) {
                is PyInt -> PyFloat(v.value.toDouble())
                is PyFloat -> v
                is PyBool -> PyFloat(if (v.value) 1.0 else 0.0)
                is PyString -> v.value.trim().toDoubleOrNull()?.let { PyFloat(it) }
                    ?: throw PyValueError(line, "could not convert string to float: '${v.value}'")
                else -> throw PyTypeError(line, "cannot convert '${v.typeName()}' to float")
            }
        }
        "str" -> PyString(args.firstOrNull()?.toDisplayString() ?: "")
        "bool" -> PyBool(args.firstOrNull()?.isTruthy() ?: false)
        "abs" -> {
            val v = args.firstOrNull() ?: throw PyTypeError(line, "abs() takes one argument")
            when (v) {
                is PyInt -> PyInt(abs(v.value))
                is PyFloat -> PyFloat(abs(v.value))
                else -> throw PyTypeError(line, "bad operand type for abs(): '${v.typeName()}'")
            }
        }
        "round" -> {
            val v = args.firstOrNull() ?: throw PyTypeError(line, "round() takes at least one argument")
            val num = toDouble(v, line)
            if (args.size >= 2) {
                val ndigits = (args[1] as? PyInt)?.value?.toInt() ?: throw PyTypeError(line, "ndigits must be int")
                val factor = 10.0.pow(ndigits)
                PyFloat(round(num * factor) / factor)
            } else {
                PyInt(round(num).toLong())
            }
        }
        "range" -> {
            when (args.size) {
                1 -> PyRange(0, requireInt(args[0], line), 1)
                2 -> PyRange(requireInt(args[0], line), requireInt(args[1], line), 1)
                3 -> {
                    val step = requireInt(args[2], line)
                    if (step == 0L) throw PyValueError(line, "range() step argument must not be zero")
                    PyRange(requireInt(args[0], line), requireInt(args[1], line), step)
                }
                else -> throw PyTypeError(line, "range expected 1 to 3 arguments, got ${args.size}")
            }
        }
        "sum" -> {
            val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "sum() needs an iterable"), line)
            var isFloat = false
            var total = 0.0
            for (it in items) {
                if (it is PyFloat) isFloat = true
                total += toDouble(it, line)
            }
            if (isFloat) PyFloat(total) else PyInt(total.toLong())
        }
        "min" -> {
            val items = if (args.size == 1) toIterableList(args[0], line) else args
            if (items.isEmpty()) throw PyValueError(line, "min() arg is an empty sequence")
            items.reduce { acc, v -> if (compareValues(v, acc, line) < 0) v else acc }
        }
        "max" -> {
            val items = if (args.size == 1) toIterableList(args[0], line) else args
            if (items.isEmpty()) throw PyValueError(line, "max() arg is an empty sequence")
            items.reduce { acc, v -> if (compareValues(v, acc, line) > 0) v else acc }
        }
        "sorted" -> {
            val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "sorted() needs an iterable"), line)
            val rev = (kwargs["reverse"] as? PyBool)?.value ?: false
            val sorted = items.sortedWith { a, b -> compareValues(a, b, line) }
            PyList((if (rev) sorted.reversed() else sorted).toMutableList())
        }
        "reversed" -> {
            val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "reversed() needs a sequence"), line)
            PyList(items.reversed().toMutableList())
        }
        "enumerate" -> {
            val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "enumerate() needs an iterable"), line)
            val start = if (args.size >= 2) requireInt(args[1], line) else 0L
            PyList(items.mapIndexed { idx, v -> PyTuple(listOf(PyInt(start + idx), v)) }.toMutableList())
        }
        "list" -> {
            if (args.isEmpty()) PyList(mutableListOf())
            else PyList(toIterableList(args[0], line).toMutableList())
        }
        "dict" -> PyDict(linkedMapOf())
        "type" -> {
            val v = args.firstOrNull() ?: throw PyTypeError(line, "type() takes 1 argument")
            PyString("<class '${v.typeName()}'>")
        }
        else -> null
    }

    private fun invokeBuiltinMethod(receiver: PyValue, method: String, args: List<PyValue>, line: Int): PyValue {
        return when (receiver) {
            is PyString -> when (method) {
                "lower" -> PyString(receiver.value.lowercase())
                "upper" -> PyString(receiver.value.uppercase())
                "title" -> PyString(receiver.value.split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } })
                "strip" -> PyString(receiver.value.trim())
                "split" -> {
                    val delim = (args.firstOrNull() as? PyString)?.value
                    val parts = if (delim == null) {
                        receiver.value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                    } else {
                        receiver.value.split(delim)
                    }
                    PyList(parts.map { PyString(it) }.toMutableList())
                }
                "join" -> {
                    val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "join() needs an iterable"), line)
                    PyString(items.joinToString(receiver.value) { (it as? PyString)?.value ?: throw PyTypeError(line, "sequence item must be str") })
                }
                "replace" -> {
                    val old = (args.getOrNull(0) as? PyString)?.value ?: throw PyTypeError(line, "replace() needs strings")
                    val newS = (args.getOrNull(1) as? PyString)?.value ?: throw PyTypeError(line, "replace() needs strings")
                    PyString(receiver.value.replace(old, newS))
                }
                "startswith" -> {
                    val prefix = (args.getOrNull(0) as? PyString)?.value ?: throw PyTypeError(line, "startswith() needs str")
                    PyBool(receiver.value.startsWith(prefix))
                }
                "endswith" -> {
                    val suffix = (args.getOrNull(0) as? PyString)?.value ?: throw PyTypeError(line, "endswith() needs str")
                    PyBool(receiver.value.endsWith(suffix))
                }
                "count" -> {
                    val sub = (args.getOrNull(0) as? PyString)?.value ?: throw PyTypeError(line, "count() needs str")
                    var count = 0; var idx = 0
                    if (sub.isNotEmpty()) {
                        while (true) {
                            idx = receiver.value.indexOf(sub, idx)
                            if (idx == -1) break
                            count++; idx += sub.length
                        }
                    }
                    PyInt(count.toLong())
                }
                "find" -> {
                    val sub = (args.getOrNull(0) as? PyString)?.value ?: throw PyTypeError(line, "find() needs str")
                    PyInt(receiver.value.indexOf(sub).toLong())
                }
                else -> throw PyAttributeError(line, "'str' object has no attribute '$method'")
            }
            is PyList -> when (method) {
                "append" -> {
                    val v = args.firstOrNull() ?: throw PyTypeError(line, "append() takes exactly one argument")
                    receiver.items.add(v); PyNone
                }
                "pop" -> {
                    if (receiver.items.isEmpty()) throw PyIndexError(line, "pop from empty list")
                    val idx = if (args.isEmpty()) receiver.items.lastIndex else {
                        val raw = requireInt(args[0], line).toInt()
                        if (raw < 0) receiver.items.size + raw else raw
                    }
                    if (idx !in receiver.items.indices) throw PyIndexError(line, "pop index out of range")
                    receiver.items.removeAt(idx)
                }
                "insert" -> {
                    val idx = requireInt(args.getOrNull(0) ?: throw PyTypeError(line, "insert() needs 2 arguments"), line).toInt()
                    val v = args.getOrNull(1) ?: throw PyTypeError(line, "insert() needs 2 arguments")
                    receiver.items.add(idx.coerceIn(0, receiver.items.size), v); PyNone
                }
                "remove" -> {
                    val v = args.firstOrNull() ?: throw PyTypeError(line, "remove() needs 1 argument")
                    val idx = receiver.items.indexOfFirst { pyEquals(it, v) }
                    if (idx == -1) throw PyValueError(line, "list.remove(x): x not in list")
                    receiver.items.removeAt(idx); PyNone
                }
                "sort" -> {
                    receiver.items.sortWith { a, b -> compareValues(a, b, line) }; PyNone
                }
                "reverse" -> {
                    receiver.items.reverse(); PyNone
                }
                "count" -> {
                    val v = args.firstOrNull() ?: throw PyTypeError(line, "count() needs 1 argument")
                    PyInt(receiver.items.count { pyEquals(it, v) }.toLong())
                }
                "clear" -> { receiver.items.clear(); PyNone }
                "extend" -> {
                    val items = toIterableList(args.firstOrNull() ?: throw PyTypeError(line, "extend() needs iterable"), line)
                    receiver.items.addAll(items); PyNone
                }
                else -> throw PyAttributeError(line, "'list' object has no attribute '$method'")
            }
            is PyDict -> when (method) {
                "get" -> {
                    val k = args.getOrNull(0) ?: throw PyTypeError(line, "get() needs at least 1 argument")
                    receiver.entries[k] ?: args.getOrNull(1) ?: PyNone
                }
                "keys" -> PyList(receiver.entries.keys.toMutableList())
                "values" -> PyList(receiver.entries.values.toMutableList())
                "items" -> PyList(receiver.entries.entries.map { PyTuple(listOf(it.key, it.value)) }.toMutableList())
                "pop" -> {
                    val k = args.getOrNull(0) ?: throw PyTypeError(line, "pop() needs a key")
                    receiver.entries.remove(k) ?: args.getOrNull(1) ?: throw PyKeyError(line, "key ${k.toReprString()} not found")
                }
                else -> throw PyAttributeError(line, "'dict' object has no attribute '$method'")
            }
            else -> throw PyAttributeError(line, "'${receiver.typeName()}' object has no attribute '$method'")
        }
    }

    private fun toIterableList(value: PyValue, line: Int): List<PyValue> = when (value) {
        is PyList -> value.items.toList()
        is PyTuple -> value.items
        is PyString -> value.value.map { PyString(it.toString()) }
        is PyRange -> value.toList().map { PyInt(it) }
        is PyDict -> value.entries.keys.toList()
        else -> throw PyTypeError(line, "'${value.typeName()}' object is not iterable")
    }

    private fun isNumeric(v: PyValue): Boolean = v is PyInt || v is PyFloat || v is PyBool
    private fun toLong(v: PyValue): Long = when (v) {
        is PyInt -> v.value
        is PyBool -> if (v.value) 1L else 0L
        else -> 0L
    }
    private fun toDoubleSafe(v: PyValue): Double = when (v) {
        is PyInt -> v.value.toDouble()
        is PyFloat -> v.value
        is PyBool -> if (v.value) 1.0 else 0.0
        else -> 0.0
    }
    private fun toDouble(v: PyValue, line: Int): Double = when (v) {
        is PyInt -> v.value.toDouble()
        is PyFloat -> v.value
        is PyBool -> if (v.value) 1.0 else 0.0
        else -> throw PyTypeError(line, "expected a number, got '${v.typeName()}'")
    }
    private fun requireInt(v: PyValue, line: Int): Long = when (v) {
        is PyInt -> v.value
        is PyBool -> if (v.value) 1L else 0L
        else -> throw PyTypeError(line, "expected an integer, got '${v.typeName()}'")
    }

    private fun numericOp(
        l: PyValue,
        r: PyValue,
        line: Int,
        intOp: (Long, Long) -> Long,
        doubleOp: (Double, Double) -> Double
    ): PyValue = if (l is PyFloat || r is PyFloat) {
        PyFloat(doubleOp(toDouble(l, line), toDouble(r, line)))
    } else {
        PyInt(intOp(toLong(l), toLong(r)))
    }

    companion object {
        fun runTestSuite(userCode: String, testCases: List<CodeTestCase>): TestSuiteResult {
            val results = mutableListOf<TestCaseResult>()
            var firstExplanation: MistakeExplanation? = null

            for (tc in testCases) {
                val combined = buildString {
                    if (tc.setupCode.isNotBlank()) {
                        appendLine(tc.setupCode)
                    }
                    appendLine(userCode)
                    if (tc.validationCode.isNotBlank()) {
                        appendLine(tc.validationCode)
                    }
                }
                val exec = PythonInterpreter(stdinLines = tc.stdinLines).execute(combined)
                val actualNorm = exec.output.trim().replace("\r\n", "\n")
                val expectedNorm = tc.expectedOutput.trim().replace("\r\n", "\n")
                val matches = exec.isSuccess && if (tc.caseInsensitive) {
                    actualNorm.equals(expectedNorm, ignoreCase = true)
                } else {
                    actualNorm == expectedNorm
                }

                results.add(
                    TestCaseResult(
                        testCase = tc,
                        passed = matches,
                        actualOutput = actualNorm,
                        error = exec.error
                    )
                )

                if (!matches && firstExplanation == null) {
                    firstExplanation = if (exec.explanation != null) {
                        exec.explanation
                    } else {
                        SmartMistakeExplainer.explainWrongOutput(
                            expected = expectedNorm,
                            actual = actualNorm,
                            userCode = userCode,
                            stdinLines = tc.stdinLines
                        )
                    }
                }
            }

            return TestSuiteResult(
                results = results,
                allPassed = results.isNotEmpty() && results.all { it.passed },
                primaryExplanation = firstExplanation
            )
        }
    }
}
