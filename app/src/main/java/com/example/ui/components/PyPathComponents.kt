package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MistakeExplanation
import com.example.engine.TestSuiteResult
import com.example.engine.TraceFrame
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors

@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = LocalPyPathColors.current.emeraldShadow,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    tag: String = "tactile_button"
) {
    val bg by animateColorAsState(
        targetValue = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant,
        label = "btn_bg"
    )
    val lip by animateColorAsState(
        targetValue = if (enabled) shadowColor else MaterialTheme.colorScheme.outline,
        label = "btn_lip"
    )
    val fg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(lip)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1
            )
        }
    }
}

private data class EditorSnippet(
    val label: String,
    val text: String,
    val cursorOffset: Int = text.length
)

@Composable
fun PythonCodeEditorCard(
    code: String,
    onCodeChange: (String) -> Unit,
    onReset: (() -> Unit)? = null,
    highlightedLine: Int? = null,
    isErrorHighlight: Boolean = false,
    modifier: Modifier = Modifier,
    title: String = "main.py",
    editorTag: String = "python_code_editor",
    minLines: Int = 8
) {
    val ext = LocalPyPathColors.current
    val syntaxTransform = remember(ext) { PythonSyntaxVisualTransformation(ext) }

    var fieldValue by remember { mutableStateOf(TextFieldValue(code, TextRange(code.length))) }
    val undoStack = remember { mutableStateListOf<TextFieldValue>() }
    val redoStack = remember { mutableStateListOf<TextFieldValue>() }

    // Keep synced when external code changes (e.g. template swap or Reset button)
    LaunchedEffect(code) {
        if (code != fieldValue.text) {
            fieldValue = TextFieldValue(code, TextRange(code.length))
        }
    }

    fun applyEdit(next: TextFieldValue, pushUndo: Boolean = true) {
        if (pushUndo && next.text != fieldValue.text) {
            undoStack.add(fieldValue)
            if (undoStack.size > 40) undoStack.removeAt(0)
            redoStack.clear()
        }
        fieldValue = next
        if (next.text != code) {
            onCodeChange(next.text)
        }
    }

    val quickSnippets = remember {
        listOf(
            EditorSnippet("Tab", "    ", 4),
            EditorSnippet(":", ":", 1),
            EditorSnippet("()", "()", 1),
            EditorSnippet("\"\"", "\"\"", 1),
            EditorSnippet("''", "''", 1),
            EditorSnippet("[]", "[]", 1),
            EditorSnippet("{}", "{}", 1),
            EditorSnippet("=", " = ", 3),
            EditorSnippet("==", " == ", 4),
            EditorSnippet("!=", " != ", 4),
            EditorSnippet("print()", "print()", 6),
            EditorSnippet("int()", "int(input())", 12)
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ext.codeBackground
    ) {
        Column {
            // Sleek Editor Top Bar with Undo / Redo / Auto-Close badge / Reset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.codeSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = ext.codeString,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = CodeFontFamily),
                        color = ext.codeText
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = ext.codeBackground
                    ) {
                        Text(
                            text = "Auto-Close",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.codeBuiltin,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                val prev = undoStack.removeAt(undoStack.lastIndex)
                                redoStack.add(fieldValue)
                                applyEdit(prev, pushUndo = false)
                            }
                        },
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("editor_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo code edit",
                            tint = if (undoStack.isNotEmpty()) ext.codeText else ext.codeLineNum,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                val next = redoStack.removeAt(redoStack.lastIndex)
                                undoStack.add(fieldValue)
                                applyEdit(next, pushUndo = false)
                            }
                        },
                        enabled = redoStack.isNotEmpty(),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("editor_redo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Redo code edit",
                            tint = if (redoStack.isNotEmpty()) ext.codeText else ext.codeLineNum,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    if (onReset != null) {
                        IconButton(
                            onClick = {
                                undoStack.add(fieldValue)
                                redoStack.clear()
                                onReset()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("reset_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset starter code",
                                tint = ext.codeComment,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Crisp, spacious Code Area with Line Numbers & Active/Error Line Highlight
            val lineCount = maxOf(minLines, fieldValue.text.count { it == '\n' } + 1)
            val lineHeightSp = 24.sp
            val lineHeightDp = 24.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = (minLines * 24 + 24).dp)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.width(30.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    for (lineNum in 1..lineCount) {
                        val isMarked = highlightedLine == lineNum
                        val lineBg = when {
                            isMarked && isErrorHighlight -> ext.codeErrorLineBg
                            isMarked -> ext.codeTraceLineBg
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(lineHeightDp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(lineBg)
                                .padding(end = 6.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = lineNum.toString(),
                                style = TextStyle(
                                    fontFamily = CodeFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = lineHeightSp,
                                    fontWeight = if (isMarked) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isMarked && isErrorHighlight -> MaterialTheme.colorScheme.error
                                        isMarked -> ext.codeString
                                        else -> ext.codeLineNum
                                    }
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.width(10.dp))

                BasicTextField(
                    value = fieldValue,
                    onValueChange = { incoming ->
                        val processed = PythonEditorLogic.processSmartEdit(fieldValue, incoming)
                        applyEdit(processed)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = (minLines * 24).dp)
                        .testTag(editorTag),
                    textStyle = TextStyle(
                        fontFamily = CodeFontFamily,
                        fontSize = 15.5.sp,
                        lineHeight = lineHeightSp,
                        color = ext.codeText
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = syntaxTransform
                )
            }

            // Cursor-Aware Accessory Keyboard Bar (cursor arrows, unindent, brackets, quotes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.codeSurface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Precision cursor left/right buttons for mobile touch accuracy
                EditorKeyChip(
                    onClick = { applyEdit(PythonEditorLogic.moveCursor(fieldValue, -1), pushUndo = false) },
                    tag = "cursor_left_button"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Move cursor left",
                        tint = ext.codeText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                EditorKeyChip(
                    onClick = { applyEdit(PythonEditorLogic.moveCursor(fieldValue, 1), pushUndo = false) },
                    tag = "cursor_right_button"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Move cursor right",
                        tint = ext.codeText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                EditorKeyChip(
                    onClick = { applyEdit(PythonEditorLogic.unindentCurrentLine(fieldValue)) },
                    tag = "snippet_unindent"
                ) {
                    Text(
                        text = "<-Tab",
                        style = TextStyle(
                            fontFamily = CodeFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.codeComment
                        )
                    )
                }

                quickSnippets.forEach { snip ->
                    EditorKeyChip(
                        onClick = {
                            applyEdit(
                                PythonEditorLogic.insertSnippetAtCursor(
                                    current = fieldValue,
                                    snippet = snip.text,
                                    cursorOffsetInsideSnippet = snip.cursorOffset
                                )
                            )
                        },
                        tag = "snippet_${snip.label}"
                    ) {
                        Text(
                            text = snip.label,
                            style = TextStyle(
                                fontFamily = CodeFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.codeText
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorKeyChip(
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit
) {
    val ext = LocalPyPathColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ext.codeBackground,
        modifier = Modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodeTraceVisualizerCard(
    frames: List<TraceFrame>,
    currentFrameIndex: Int,
    onFrameIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (frames.isEmpty()) return
    val safeIndex = currentFrameIndex.coerceIn(0, frames.lastIndex)
    val frame = frames[safeIndex]
    val ext = LocalPyPathColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("code_trace_visualizer"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Step-by-Step Visualizer",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = "Step ${safeIndex + 1}/${frames.size} • Line ${frame.line}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Timeline Scrubber + Prev / Next controls
            if (frames.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { if (safeIndex > 0) onFrameIndexChange(safeIndex - 1) },
                        enabled = safeIndex > 0,
                        modifier = Modifier.testTag("trace_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous execution step"
                        )
                    }
                    Slider(
                        value = safeIndex.toFloat(),
                        onValueChange = { onFrameIndexChange(it.toInt().coerceIn(0, frames.lastIndex)) },
                        valueRange = 0f..frames.lastIndex.toFloat(),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { if (safeIndex < frames.lastIndex) onFrameIndexChange(safeIndex + 1) },
                        enabled = safeIndex < frames.lastIndex,
                        modifier = Modifier.testTag("trace_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next execution step"
                        )
                    }
                }
            }

            // Live Variable Storage Boxes!
            Text(
                text = "STORAGE BOXES (VARIABLES AT LINE ${frame.line})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (frame.variables.isEmpty()) {
                Text(
                    text = "No variable boxes created yet at this step.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    frame.variables.forEach { (varName, varVal) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$varName = ",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = CodeFontFamily),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = varVal,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = CodeFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            if (frame.outputSoFar.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.codeBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "PRINTED SO FAR",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeFontFamily),
                            color = ext.codeString
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = frame.outputSoFar,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                            color = ext.codeText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MistakeExplainerCard(
    explanation: MistakeExplanation,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mistake_explainer_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = explanation.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "${explanation.errorType} • Saved to Mistake Bank",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = explanation.plainEnglish,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = explanation.analogy,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.TipsAndUpdates,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Quick Fix: ${explanation.quickFixTip}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun ConsoleOutputCard(
    output: String,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("console_output_card"),
        shape = RoundedCornerShape(18.dp),
        color = ext.codeBackground
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isError) "CONSOLE ERROR" else "OUTPUT CONSOLE",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = CodeFontFamily),
                color = if (isError) MaterialTheme.colorScheme.error else ext.codeString
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = output.ifBlank { "(No output printed yet)" },
                style = TextStyle(
                    fontFamily = CodeFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = if (output.isBlank()) ext.codeComment else ext.codeText
                )
            )
        }
    }
}

@Composable
fun TestSuiteResultCard(
    suite: TestSuiteResult,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("test_suite_results"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Test Results",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${suite.passedCount} / ${suite.totalCount} Passed",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (suite.allPassed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            suite.results.forEach { res ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (res.passed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (res.passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = if (res.passed) "Passed" else "Failed",
                        tint = if (res.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = res.testCase.description,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!res.passed) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Expected: ${res.testCase.expectedOutput.replace("\n", " ↵ ")}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Got: ${res.actualOutput.ifBlank { res.error?.errorType ?: "(empty)" }.replace("\n", " ↵ ")}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
