package com.example.engine

enum class TokenType {
    INT, FLOAT, STRING, FSTRING, IDENT,
    // Keywords
    IF, ELIF, ELSE, FOR, IN, WHILE, DEF, RETURN, CLASS,
    AND, OR, NOT, TRUE, FALSE, NONE, BREAK, CONTINUE, PASS,
    TRY, EXCEPT, IS,
    // Operators
    PLUS, MINUS, STAR, SLASH, DOUBLE_SLASH, PERCENT, DOUBLE_STAR,
    EQ, NEQ, LT, LTE, GT, GTE,
    ASSIGN, PLUS_ASSIGN, MINUS_ASSIGN, STAR_ASSIGN, SLASH_ASSIGN,
    DOUBLE_SLASH_ASSIGN, PERCENT_ASSIGN,
    // Delimiters
    LPAREN, RPAREN, LBRACKET, RBRACKET, LBRACE, RBRACE,
    COMMA, COLON, DOT,
    // Structure
    NEWLINE, INDENT, DEDENT, EOF
}

data class Token(
    val type: TokenType,
    val text: String,
    val line: Int
)

class PythonLexer(private val source: String) {
    private val keywords = mapOf(
        "if" to TokenType.IF,
        "elif" to TokenType.ELIF,
        "else" to TokenType.ELSE,
        "for" to TokenType.FOR,
        "in" to TokenType.IN,
        "while" to TokenType.WHILE,
        "def" to TokenType.DEF,
        "return" to TokenType.RETURN,
        "class" to TokenType.CLASS,
        "and" to TokenType.AND,
        "or" to TokenType.OR,
        "not" to TokenType.NOT,
        "True" to TokenType.TRUE,
        "False" to TokenType.FALSE,
        "None" to TokenType.NONE,
        "break" to TokenType.BREAK,
        "continue" to TokenType.CONTINUE,
        "pass" to TokenType.PASS,
        "try" to TokenType.TRY,
        "except" to TokenType.EXCEPT,
        "is" to TokenType.IS
    )

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        val indentStack = ArrayDeque<Int>().apply { addLast(0) }
        val normalized = source.replace("\r\n", "\n").replace("\r", "\n")
        val lines = normalized.split("\n")
        var parenDepth = 0

        for ((idx, rawLine) in lines.withIndex()) {
            val lineNum = idx + 1
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue

            // Handle indentation when outside (), [], {}
            var pos = 0
            if (parenDepth == 0) {
                var indent = 0
                while (pos < rawLine.length && (rawLine[pos] == ' ' || rawLine[pos] == '\t')) {
                    indent += if (rawLine[pos] == '\t') 4 else 1
                    pos++
                }
                val currentIndent = indentStack.last()
                if (indent > currentIndent) {
                    indentStack.addLast(indent)
                    tokens.add(Token(TokenType.INDENT, "", lineNum))
                } else if (indent < currentIndent) {
                    while (indentStack.isNotEmpty() && indentStack.last() > indent) {
                        indentStack.removeLast()
                        tokens.add(Token(TokenType.DEDENT, "", lineNum))
                    }
                    if (indentStack.isEmpty() || indentStack.last() != indent) {
                        throw PyIndentationError(
                            lineNum,
                            "unindent does not match any outer indentation level"
                        )
                    }
                }
            }

            while (pos < rawLine.length) {
                val c = rawLine[pos]
                when {
                    c == ' ' || c == '\t' -> pos++
                    c == '#' -> break
                    // f-string: f"..." or f'...'
                    (c == 'f' || c == 'F') && pos + 1 < rawLine.length &&
                        (rawLine[pos + 1] == '"' || rawLine[pos + 1] == '\'') -> {
                        val (str, nextPos) = readString(rawLine, pos + 1, lineNum)
                        tokens.add(Token(TokenType.FSTRING, str, lineNum))
                        pos = nextPos
                    }
                    c == '"' || c == '\'' -> {
                        val (str, nextPos) = readString(rawLine, pos, lineNum)
                        tokens.add(Token(TokenType.STRING, str, lineNum))
                        pos = nextPos
                    }
                    c.isDigit() -> {
                        val start = pos
                        var isFloat = false
                        while (pos < rawLine.length && rawLine[pos].isDigit()) pos++
                        if (pos < rawLine.length && rawLine[pos] == '.' &&
                            pos + 1 < rawLine.length && rawLine[pos + 1].isDigit()
                        ) {
                            isFloat = true
                            pos++
                            while (pos < rawLine.length && rawLine[pos].isDigit()) pos++
                        }
                        val numText = rawLine.substring(start, pos)
                        tokens.add(
                            Token(if (isFloat) TokenType.FLOAT else TokenType.INT, numText, lineNum)
                        )
                    }
                    c.isLetter() || c == '_' -> {
                        val start = pos
                        while (pos < rawLine.length && (rawLine[pos].isLetterOrDigit() || rawLine[pos] == '_')) {
                            pos++
                        }
                        val ident = rawLine.substring(start, pos)
                        val kw = keywords[ident]
                        tokens.add(Token(kw ?: TokenType.IDENT, ident, lineNum))
                    }
                    else -> {
                        val two = if (pos + 1 < rawLine.length) rawLine.substring(pos, pos + 2) else ""
                        val three = if (pos + 2 < rawLine.length) rawLine.substring(pos, pos + 3) else ""
                        when {
                            three == "//=" -> {
                                tokens.add(Token(TokenType.DOUBLE_SLASH_ASSIGN, three, lineNum)); pos += 3
                            }
                            two == "//" -> {
                                tokens.add(Token(TokenType.DOUBLE_SLASH, two, lineNum)); pos += 2
                            }
                            two == "**" -> {
                                tokens.add(Token(TokenType.DOUBLE_STAR, two, lineNum)); pos += 2
                            }
                            two == "==" -> {
                                tokens.add(Token(TokenType.EQ, two, lineNum)); pos += 2
                            }
                            two == "!=" -> {
                                tokens.add(Token(TokenType.NEQ, two, lineNum)); pos += 2
                            }
                            two == "<=" -> {
                                tokens.add(Token(TokenType.LTE, two, lineNum)); pos += 2
                            }
                            two == ">=" -> {
                                tokens.add(Token(TokenType.GTE, two, lineNum)); pos += 2
                            }
                            two == "+=" -> {
                                tokens.add(Token(TokenType.PLUS_ASSIGN, two, lineNum)); pos += 2
                            }
                            two == "-=" -> {
                                tokens.add(Token(TokenType.MINUS_ASSIGN, two, lineNum)); pos += 2
                            }
                            two == "*=" -> {
                                tokens.add(Token(TokenType.STAR_ASSIGN, two, lineNum)); pos += 2
                            }
                            two == "/=" -> {
                                tokens.add(Token(TokenType.SLASH_ASSIGN, two, lineNum)); pos += 2
                            }
                            two == "%=" -> {
                                tokens.add(Token(TokenType.PERCENT_ASSIGN, two, lineNum)); pos += 2
                            }
                            else -> {
                                val single = when (c) {
                                    '+' -> TokenType.PLUS
                                    '-' -> TokenType.MINUS
                                    '*' -> TokenType.STAR
                                    '/' -> TokenType.SLASH
                                    '%' -> TokenType.PERCENT
                                    '<' -> TokenType.LT
                                    '>' -> TokenType.GT
                                    '=' -> TokenType.ASSIGN
                                    '(' -> { parenDepth++; TokenType.LPAREN }
                                    ')' -> { parenDepth = (parenDepth - 1).coerceAtLeast(0); TokenType.RPAREN }
                                    '[' -> { parenDepth++; TokenType.LBRACKET }
                                    ']' -> { parenDepth = (parenDepth - 1).coerceAtLeast(0); TokenType.RBRACKET }
                                    '{' -> { parenDepth++; TokenType.LBRACE }
                                    '}' -> { parenDepth = (parenDepth - 1).coerceAtLeast(0); TokenType.RBRACE }
                                    ',' -> TokenType.COMMA
                                    ':' -> TokenType.COLON
                                    '.' -> TokenType.DOT
                                    else -> throw PySyntaxError(lineNum, "unexpected character '$c'")
                                }
                                tokens.add(Token(single, c.toString(), lineNum))
                                pos++
                            }
                        }
                    }
                }
            }

            if (parenDepth == 0) {
                tokens.add(Token(TokenType.NEWLINE, "\n", lineNum))
            }
        }

        val lastLine = lines.size.coerceAtLeast(1)
        while (indentStack.size > 1) {
            indentStack.removeLast()
            tokens.add(Token(TokenType.DEDENT, "", lastLine))
        }
        tokens.add(Token(TokenType.EOF, "", lastLine))
        return tokens
    }

    private fun readString(line: String, startPos: Int, lineNum: Int): Pair<String, Int> {
        val quote = line[startPos]
        var pos = startPos + 1
        val sb = StringBuilder()
        while (pos < line.length) {
            val ch = line[pos]
            if (ch == '\\' && pos + 1 < line.length) {
                val next = line[pos + 1]
                when (next) {
                    'n' -> sb.append('\n')
                    't' -> sb.append('\t')
                    '\\' -> sb.append('\\')
                    '\'' -> sb.append('\'')
                    '"' -> sb.append('"')
                    else -> { sb.append('\\'); sb.append(next) }
                }
                pos += 2
            } else if (ch == quote) {
                return sb.toString() to (pos + 1)
            } else {
                sb.append(ch)
                pos++
            }
        }
        throw PySyntaxError(lineNum, "unterminated string literal (missing closing $quote)")
    }
}
