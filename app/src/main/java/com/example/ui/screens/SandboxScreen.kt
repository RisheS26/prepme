package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.ExecutionResult
import com.example.engine.PythonInterpreter
import com.example.engine.TraceFrame
import com.example.ui.components.CodeTraceVisualizerCard
import com.example.ui.components.ConsoleOutputCard
import com.example.ui.components.MistakeExplainerCard
import com.example.ui.components.PythonCodeEditorCard
import com.example.ui.components.TactileButton
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors

private data class SandboxTemplate(
    val label: String,
    val code: String,
    val sampleStdin: String = ""
)

private val sandboxTemplates = listOf(
    SandboxTemplate(
        label = "Grocery Loop",
        code = "prices = [4, 7, 12, 3]\ntotal = 0\nfor item in prices:\n    total += item\nprint(f\"Total: \${total}\")"
    ),
    SandboxTemplate(
        label = "Contacts Dict",
        code = "contacts = {\n    \"Mom\": \"555-0101\",\n    \"Alex\": \"555-0199\"\n}\nfor name, phone in contacts.items():\n    print(f\"{name} -> {phone}\")"
    ),
    SandboxTemplate(
        label = "Bank Class",
        code = "class BankAccount:\n    def __init__(self, owner, balance):\n        self.owner = owner\n        self.balance = balance\n    def deposit(self, amount):\n        self.balance += amount\n\nacc = BankAccount(\"Maya\", 100)\nacc.deposit(45)\nprint(f\"{acc.owner}: \${acc.balance}\")"
    ),
    SandboxTemplate(
        label = "Input Demo",
        code = "name = input()\nage = int(input())\nprint(f\"Hi {name}! Next year: {age + 1}\")",
        sampleStdin = "Jordan\n16"
    ),
    SandboxTemplate(
        label = "Try a Bug",
        code = "# Run to test the plain-English Mistake Explainer!\nage = 16\nprint(\"My age is \" + age)"
    )
)

@Composable
fun SandboxScreen(
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    var code by rememberSaveable { mutableStateOf(sandboxTemplates.first().code) }
    var stdinText by rememberSaveable { mutableStateOf(sandboxTemplates.first().sampleStdin) }
    var result by remember { mutableStateOf<ExecutionResult?>(null) }
    var traceFrames by remember { mutableStateOf<List<TraceFrame>>(emptyList()) }
    var traceIndex by remember { mutableIntStateOf(0) }

    val highlightedLine = traceFrames.getOrNull(traceIndex)?.line ?: result?.error?.line
    val isErrorLine = traceFrames.isEmpty() && result?.error != null

    fun runCode(withTrace: Boolean) {
        val lines = if (stdinText.isBlank()) emptyList() else stdinText.lines()
        val res = PythonInterpreter(stdinLines = lines, recordTrace = withTrace).execute(code)
        result = res
        if (withTrace) {
            traceFrames = res.traceFrames
            traceIndex = 0
        } else {
            traceFrames = emptyList()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Python Sandbox",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Auto-closing brackets, syntax colors & live step-by-step tracing—100% offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider(color = ext.subtleDivider)

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sandboxTemplates.forEach { tpl ->
                        AssistChip(
                            onClick = {
                                code = tpl.code
                                stdinText = tpl.sampleStdin
                                result = null
                                traceFrames = emptyList()
                            },
                            label = { Text(tpl.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                PythonCodeEditorCard(
                    code = code,
                    onCodeChange = { code = it },
                    onReset = {
                        code = sandboxTemplates.first().code
                        stdinText = ""
                        result = null
                        traceFrames = emptyList()
                    },
                    highlightedLine = highlightedLine,
                    isErrorHighlight = isErrorLine,
                    title = "sandbox.py",
                    editorTag = "sandbox_code_editor",
                    minLines = 9
                )

                OutlinedTextField(
                    value = stdinText,
                    onValueChange = { stdinText = it },
                    label = { Text("Input for input() (optional, one per line)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sandbox_stdin_field"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileButton(
                        text = "Run Code",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { runCode(withTrace = false) },
                        modifier = Modifier.weight(1.2f),
                        tag = "sandbox_run_button"
                    )
                    FilledTonalButton(
                        onClick = { runCode(withTrace = true) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("sandbox_trace_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Trace", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (traceFrames.isNotEmpty()) {
                    CodeTraceVisualizerCard(
                        frames = traceFrames,
                        currentFrameIndex = traceIndex,
                        onFrameIndexChange = { traceIndex = it }
                    )
                }

                result?.let { res ->
                    if (traceFrames.isEmpty() || !res.isSuccess) {
                        ConsoleOutputCard(
                            output = res.output.ifBlank { res.error?.message.orEmpty() },
                            isError = !res.isSuccess
                        )
                    }
                    res.explanation?.let { exp ->
                        MistakeExplainerCard(explanation = exp)
                    }
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}
