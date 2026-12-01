package com.example.engine

sealed class PythonException(
    val errorType: String,
    val line: Int,
    val rawMessage: String
) : Exception("$errorType (line $line): $rawMessage")

class PySyntaxError(line: Int, message: String) : PythonException("SyntaxError", line, message)
class PyIndentationError(line: Int, message: String) : PythonException("IndentationError", line, message)
class PyNameError(line: Int, message: String) : PythonException("NameError", line, message)
class PyTypeError(line: Int, message: String) : PythonException("TypeError", line, message)
class PyIndexError(line: Int, message: String) : PythonException("IndexError", line, message)
class PyKeyError(line: Int, message: String) : PythonException("KeyError", line, message)
class PyZeroDivisionError(line: Int, message: String) : PythonException("ZeroDivisionError", line, message)
class PyValueError(line: Int, message: String) : PythonException("ValueError", line, message)
class PyAttributeError(line: Int, message: String) : PythonException("AttributeError", line, message)
class PyInfiniteLoopError(line: Int, message: String) : PythonException("InfiniteLoopError", line, message)
class PyRuntimeError(line: Int, message: String) : PythonException("RuntimeError", line, message)

sealed class PyValue {
    abstract fun toDisplayString(): String
    open fun toReprString(): String = toDisplayString()
    abstract fun isTruthy(): Boolean
    abstract fun typeName(): String
}

data class PyInt(val value: Long) : PyValue() {
    override fun toDisplayString(): String = value.toString()
    override fun isTruthy(): Boolean = value != 0L
    override fun typeName(): String = "int"
}

data class PyFloat(val value: Double) : PyValue() {
    override fun toDisplayString(): String {
        return if (value % 1.0 == 0.0 && value.isFinite() && kotlin.math.abs(value) < 1e15) {
            "%.1f".format(java.util.Locale.US, value)
        } else {
            value.toString()
        }
    }
    override fun isTruthy(): Boolean = value != 0.0
    override fun typeName(): String = "float"
}

data class PyBool(val value: Boolean) : PyValue() {
    override fun toDisplayString(): String = if (value) "True" else "False"
    override fun isTruthy(): Boolean = value
    override fun typeName(): String = "bool"
}

data class PyString(val value: String) : PyValue() {
    override fun toDisplayString(): String = value
    override fun toReprString(): String = "'${value.replace("'", "\\'")}'"
    override fun isTruthy(): Boolean = value.isNotEmpty()
    override fun typeName(): String = "str"
}

data object PyNone : PyValue() {
    override fun toDisplayString(): String = "None"
    override fun isTruthy(): Boolean = false
    override fun typeName(): String = "NoneType"
}

class PyList(val items: MutableList<PyValue>) : PyValue() {
    override fun toDisplayString(): String =
        items.joinToString(", ", "[", "]") { it.toReprString() }
    override fun isTruthy(): Boolean = items.isNotEmpty()
    override fun typeName(): String = "list"
    override fun equals(other: Any?): Boolean = other is PyList && items == other.items
    override fun hashCode(): Int = items.hashCode()
}

class PyTuple(val items: List<PyValue>) : PyValue() {
    override fun toDisplayString(): String =
        if (items.size == 1) "(${items[0].toReprString()},)"
        else items.joinToString(", ", "(", ")") { it.toReprString() }
    override fun isTruthy(): Boolean = items.isNotEmpty()
    override fun typeName(): String = "tuple"
    override fun equals(other: Any?): Boolean = other is PyTuple && items == other.items
    override fun hashCode(): Int = items.hashCode()
}

class PyDict(val entries: LinkedHashMap<PyValue, PyValue>) : PyValue() {
    override fun toDisplayString(): String =
        entries.entries.joinToString(", ", "{", "}") { (k, v) ->
            "${k.toReprString()}: ${v.toReprString()}"
        }
    override fun isTruthy(): Boolean = entries.isNotEmpty()
    override fun typeName(): String = "dict"
    override fun equals(other: Any?): Boolean = other is PyDict && entries == other.entries
    override fun hashCode(): Int = entries.hashCode()
}

data class PyRange(val start: Long, val stop: Long, val step: Long) : PyValue() {
    fun toList(): List<Long> {
        val result = mutableListOf<Long>()
        if (step > 0) {
            var i = start
            while (i < stop && result.size < 10_000) {
                result.add(i)
                i += step
            }
        } else if (step < 0) {
            var i = start
            while (i > stop && result.size < 10_000) {
                result.add(i)
                i += step
            }
        }
        return result
    }
    override fun toDisplayString(): String =
        if (step == 1L) "range($start, $stop)" else "range($start, $stop, $step)"
    override fun isTruthy(): Boolean = toList().isNotEmpty()
    override fun typeName(): String = "range"
}

class PyFunction(
    val name: String,
    val params: List<String>,
    val defaults: Map<String, Expr>,
    val body: List<Stmt>,
    val closure: PyEnvironment
) : PyValue() {
    override fun toDisplayString(): String = "<function $name>"
    override fun isTruthy(): Boolean = true
    override fun typeName(): String = "function"
}

class PyClass(
    val name: String,
    val superClass: PyClass?,
    val methods: Map<String, PyFunction>
) : PyValue() {
    fun findMethod(methodName: String): PyFunction? =
        methods[methodName] ?: superClass?.findMethod(methodName)
    override fun toDisplayString(): String = "<class '$name'>"
    override fun isTruthy(): Boolean = true
    override fun typeName(): String = "type"
}

class PyInstance(
    val klass: PyClass,
    val fields: MutableMap<String, PyValue> = linkedMapOf()
) : PyValue() {
    override fun toDisplayString(): String = "<${klass.name} object>"
    override fun isTruthy(): Boolean = true
    override fun typeName(): String = klass.name
}

class PyBoundMethod(
    val instance: PyInstance,
    val function: PyFunction
) : PyValue() {
    override fun toDisplayString(): String = "<bound method ${klassName()}.${function.name}>"
    private fun klassName(): String = instance.klass.name
    override fun isTruthy(): Boolean = true
    override fun typeName(): String = "method"
}

class PyEnvironment(val parent: PyEnvironment? = null) {
    val values: MutableMap<String, PyValue> = linkedMapOf()

    fun get(name: String): PyValue? {
        if (values.containsKey(name)) return values[name]
        return parent?.get(name)
    }

    fun define(name: String, value: PyValue) {
        values[name] = value
    }
}

data class TraceFrame(
    val stepNumber: Int,
    val line: Int,
    val variables: Map<String, String>,
    val outputSoFar: String
)

data class ExecutionResult(
    val output: String,
    val error: PythonException? = null,
    val explanation: MistakeExplanation? = null,
    val traceFrames: List<TraceFrame> = emptyList()
) {
    val isSuccess: Boolean get() = error == null
}

data class CodeTestCase(
    val id: String,
    val description: String,
    val stdinLines: List<String> = emptyList(),
    val expectedOutput: String,
    val setupCode: String = "",
    val validationCode: String = "",
    val caseInsensitive: Boolean = false
)

data class TestCaseResult(
    val testCase: CodeTestCase,
    val passed: Boolean,
    val actualOutput: String,
    val error: PythonException? = null
)

data class MistakeExplanation(
    val errorType: String,
    val title: String,
    val plainEnglish: String,
    val analogy: String,
    val quickFixTip: String,
    val line: Int? = null
)

data class TestSuiteResult(
    val results: List<TestCaseResult>,
    val allPassed: Boolean,
    val primaryExplanation: MistakeExplanation? = null
) {
    val passedCount: Int get() = results.count { it.passed }
    val totalCount: Int get() = results.size
}
