package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.PyPathExtendedColors

object PythonEditorLogic {

    private val openToClose = mapOf(
        '(' to ')',
        '[' to ']',
        '{' to '}',
        '"' to '"',
        '\'' to '\''
    )

    private val closingChars = setOf(')', ']', '}', '"', '\'')

    /**
     * Handles smart editing behaviors:
     * 1. Auto-closing brackets () [] {} and quotes "" '' with cursor placed inside
     * 2. Smart overtype: typing a closing char when cursor is right before it skips over instead of duplicating
     * 3. Smart backspace: deleting an empty auto-paired () [] {} "" '' removes both chars cleanly
     * 4. Auto-indent on Enter: preserves line indentation and adds +4 spaces after a line ending with ':'
     */
    fun processSmartEdit(
        previous: TextFieldValue,
        incoming: TextFieldValue
    ): TextFieldValue {
        val oldText = previous.text
        val newText = incoming.text
        val oldCursor = previous.selection.start
        val newCursor = incoming.selection.start

        // Only run single-char smart assists when selection is collapsed
        if (!previous.selection.collapsed || !incoming.selection.collapsed) {
            return incoming
        }

        // Case A: Single character deleted (Smart Backspace for empty pairs)
        if (newText.length == oldText.length - 1 && newCursor == oldCursor - 1) {
            val deletedChar = oldText.getOrNull(newCursor)
            val charAfter = oldText.getOrNull(oldCursor)
            if (deletedChar != null && charAfter != null && openToClose[deletedChar] == charAfter) {
                val merged = oldText.removeRange(newCursor, oldCursor + 1)
                return TextFieldValue(
                    text = merged,
                    selection = TextRange(newCursor)
                )
            }
            return incoming
        }

        // Case B: Single character inserted
        if (newText.length == oldText.length + 1 && newCursor == oldCursor + 1) {
            val inserted = newText[oldCursor]

            // 1. Auto-Indent when pressing Enter
            if (inserted == '\n') {
                val prevLineStart = oldText.lastIndexOf('\n', (oldCursor - 1).coerceAtLeast(0))
                    .let { if (it == -1) 0 else it + 1 }
                val prevLine = oldText.substring(prevLineStart, oldCursor)
                val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }
                val trimmed = prevLine.trimEnd()
                val extraIndent = if (trimmed.endsWith(":")) "    " else ""
                val fullIndent = baseIndent + extraIndent
                if (fullIndent.isNotEmpty()) {
                    val updated = newText.substring(0, newCursor) + fullIndent + newText.substring(newCursor)
                    return TextFieldValue(
                        text = updated,
                        selection = TextRange(newCursor + fullIndent.length)
                    )
                }
                return incoming
            }

            // Don't auto-close inside comments
            val currentLineStart = oldText.lastIndexOf('\n', (oldCursor - 1).coerceAtLeast(0))
                .let { if (it == -1) 0 else it + 1 }
            val lineBeforeCursor = oldText.substring(currentLineStart, oldCursor)
            if (lineBeforeCursor.contains('#')) {
                return incoming
            }

            val nextCharInOld = oldText.getOrNull(oldCursor)

            // 2. Smart Overtype: typing closing bracket/quote that is already right under cursor
            if (inserted in closingChars && nextCharInOld == inserted) {
                // For quotes, only skip over if we're closing an already opened quote (odd count before cursor)
                val shouldSkip = if (inserted == '"' || inserted == '\'') {
                    lineBeforeCursor.count { it == inserted } % 2 == 1
                } else {
                    true
                }
                if (shouldSkip) {
                    return TextFieldValue(
                        text = oldText,
                        selection = TextRange(oldCursor + 1)
                    )
                }
            }

            // 3. Auto-Close Brackets & Quotes
            val closing = openToClose[inserted]
            if (closing != null) {
                // For quotes, avoid auto-closing right after a letter/digit (like English contractions: don't)
                val prevChar = oldText.getOrNull(oldCursor - 1)
                val isQuote = inserted == '\'' || inserted == '"'
                val suppressQuote = isQuote && prevChar != null && (prevChar.isLetterOrDigit() || prevChar == '_') &&
                    !(prevChar == 'f' || prevChar == 'F') // allow f"..." and f'...'!
                // Avoid auto-closing if next char is alphanumeric
                val suppressBeforeWord = nextCharInOld != null && nextCharInOld.isLetterOrDigit()

                if (!suppressQuote && !suppressBeforeWord) {
                    val updated = newText.substring(0, newCursor) + closing + newText.substring(newCursor)
                    return TextFieldValue(
                        text = updated,
                        selection = TextRange(newCursor) // Keep cursor neatly INSIDE the pair!
                    )
                }
            }
        }

        return incoming
    }

    /**
     * Inserts a snippet right at the current cursor position and places cursor at the ideal offset.
     */
    fun insertSnippetAtCursor(
        current: TextFieldValue,
        snippet: String,
        cursorOffsetInsideSnippet: Int = snippet.length
    ): TextFieldValue {
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val updated = current.text.substring(0, start) + snippet + current.text.substring(end)
        val newCursor = (start + cursorOffsetInsideSnippet).coerceIn(0, updated.length)
        return TextFieldValue(text = updated, selection = TextRange(newCursor))
    }

    fun moveCursor(current: TextFieldValue, delta: Int): TextFieldValue {
        val next = (current.selection.start + delta).coerceIn(0, current.text.length)
        return current.copy(selection = TextRange(next))
    }

    fun unindentCurrentLine(current: TextFieldValue): TextFieldValue {
        val cursor = current.selection.start.coerceIn(0, current.text.length)
        val lineStart = current.text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0))
            .let { if (it == -1) 0 else it + 1 }
        var spacesToRemove = 0
        while (spacesToRemove < 4 && lineStart + spacesToRemove < current.text.length &&
            current.text[lineStart + spacesToRemove] == ' '
        ) {
            spacesToRemove++
        }
        if (spacesToRemove == 0) return current
        val updated = current.text.removeRange(lineStart, lineStart + spacesToRemove)
        val newCursor = (cursor - spacesToRemove).coerceAtLeast(lineStart)
        return TextFieldValue(text = updated, selection = TextRange(newCursor))
    }
}

class PythonSyntaxVisualTransformation(
    private val colors: PyPathExtendedColors
) : VisualTransformation {

    private val keywords = setOf(
        "if", "elif", "else", "for", "in", "while", "def", "return", "class",
        "and", "or", "not", "True", "False", "None", "break", "continue",
        "pass", "try", "except", "is", "self"
    )

    private val builtins = setOf(
        "print", "input", "int", "float", "str", "bool", "len", "range",
        "sum", "min", "max", "abs", "round", "sorted", "reversed", "list",
        "dict", "enumerate", "type"
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val src = text.text
        val highlighted = buildAnnotatedString {
            append(src)
            var i = 0
            while (i < src.length) {
                val c = src[i]
                when {
                    // Comment
                    c == '#' -> {
                        val end = src.indexOf('\n', i).let { if (it == -1) src.length else it }
                        addStyle(SpanStyle(color = colors.codeComment), i, end)
                        i = end
                    }
                    // String / f-string
                    c == '"' || c == '\'' -> {
                        val quote = c
                        val start = if (i > 0 && (src[i - 1] == 'f' || src[i - 1] == 'F') &&
                            (i == 1 || !src[i - 2].isLetterOrDigit())
                        ) i - 1 else i
                        var j = i + 1
                        while (j < src.length && src[j] != '\n') {
                            if (src[j] == '\\' && j + 1 < src.length) {
                                j += 2; continue
                            }
                            if (src[j] == quote) {
                                j++; break
                            }
                            j++
                        }
                        addStyle(SpanStyle(color = colors.codeString), start, j)
                        i = j
                    }
                    // Number
                    c.isDigit() -> {
                        var j = i
                        while (j < src.length && (src[j].isDigit() || src[j] == '.')) j++
                        addStyle(SpanStyle(color = colors.codeNumber), i, j)
                        i = j
                    }
                    // Identifier / Keyword / Builtin
                    c.isLetter() || c == '_' -> {
                        var j = i
                        while (j < src.length && (src[j].isLetterOrDigit() || src[j] == '_')) j++
                        val word = src.substring(i, j)
                        when {
                            word in keywords -> addStyle(
                                SpanStyle(color = colors.codeKeyword, fontWeight = FontWeight.SemiBold),
                                i,
                                j
                            )
                            word in builtins -> addStyle(
                                SpanStyle(color = colors.codeBuiltin),
                                i,
                                j
                            )
                        }
                        i = j
                    }
                    else -> i++
                }
            }
        }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}
