package com.example.engine

sealed class Stmt(val line: Int)
data class ExprStmt(val expr: Expr, val ln: Int) : Stmt(ln)
data class AssignStmt(val targets: List<AssignTarget>, val value: Expr, val ln: Int) : Stmt(ln)
data class AugAssignStmt(val target: AssignTarget, val op: TokenType, val value: Expr, val ln: Int) : Stmt(ln)
data class IfStmt(
    val branches: List<Pair<Expr, List<Stmt>>>,
    val elseBody: List<Stmt>,
    val ln: Int
) : Stmt(ln)
data class ForStmt(val varNames: List<String>, val iterable: Expr, val body: List<Stmt>, val ln: Int) : Stmt(ln)
data class WhileStmt(val condition: Expr, val body: List<Stmt>, val ln: Int) : Stmt(ln)
data class DefStmt(
    val name: String,
    val params: List<String>,
    val defaults: Map<String, Expr>,
    val body: List<Stmt>,
    val ln: Int
) : Stmt(ln)
data class ClassStmt(val name: String, val baseName: String?, val body: List<Stmt>, val ln: Int) : Stmt(ln)
data class ReturnStmt(val value: Expr?, val ln: Int) : Stmt(ln)
class BreakStmt(ln: Int) : Stmt(ln)
class ContinueStmt(ln: Int) : Stmt(ln)
class PassStmt(ln: Int) : Stmt(ln)
data class TryStmt(val tryBody: List<Stmt>, val exceptBody: List<Stmt>, val ln: Int) : Stmt(ln)

sealed class AssignTarget
data class VarTarget(val name: String) : AssignTarget()
data class IndexTarget(val obj: Expr, val index: Expr) : AssignTarget()
data class AttrTarget(val obj: Expr, val attr: String) : AssignTarget()

sealed class Expr(val line: Int)
data class IntLit(val value: Long, val ln: Int) : Expr(ln)
data class FloatLit(val value: Double, val ln: Int) : Expr(ln)
data class BoolLit(val value: Boolean, val ln: Int) : Expr(ln)
data class StringLit(val value: String, val ln: Int) : Expr(ln)
data class FStringExpr(val raw: String, val ln: Int) : Expr(ln)
class NoneLit(ln: Int) : Expr(ln)
data class VarExpr(val name: String, val ln: Int) : Expr(ln)
data class UnaryExpr(val op: TokenType, val operand: Expr, val ln: Int) : Expr(ln)
data class BinaryExpr(val left: Expr, val op: TokenType, val right: Expr, val ln: Int) : Expr(ln)
data class CompareExpr(val left: Expr, val ops: List<String>, val comparators: List<Expr>, val ln: Int) : Expr(ln)
data class TernaryExpr(val condition: Expr, val ifTrue: Expr, val ifFalse: Expr, val ln: Int) : Expr(ln)
data class CallExpr(val callee: Expr, val args: List<Expr>, val kwargs: Map<String, Expr>, val ln: Int) : Expr(ln)
data class AttrExpr(val obj: Expr, val name: String, val ln: Int) : Expr(ln)
data class IndexExpr(val obj: Expr, val index: Expr, val ln: Int) : Expr(ln)
data class SliceExpr(val obj: Expr, val start: Expr?, val stop: Expr?, val step: Expr?, val ln: Int) : Expr(ln)
data class ListLit(val elements: List<Expr>, val ln: Int) : Expr(ln)
data class TupleLit(val elements: List<Expr>, val ln: Int) : Expr(ln)
data class DictLit(val pairs: List<Pair<Expr, Expr>>, val ln: Int) : Expr(ln)
data class ListCompExpr(val element: Expr, val varName: String, val iterable: Expr, val condition: Expr?, val ln: Int) : Expr(ln)

class PythonParser(private val tokens: List<Token>) {
    private var pos = 0

    fun parseProgram(): List<Stmt> {
        val stmts = mutableListOf<Stmt>()
        while (!check(TokenType.EOF)) {
            skipNewlines()
            if (check(TokenType.EOF)) break
            stmts.add(parseStmt())
        }
        return stmts
    }

    fun parseSingleExpression(): Expr {
        val expr = parseExpr()
        skipNewlines()
        return expr
    }

    private fun parseStmt(): Stmt {
        skipNewlines()
        val t = peek()
        return when (t.type) {
            TokenType.IF -> parseIf()
            TokenType.FOR -> parseFor()
            TokenType.WHILE -> parseWhile()
            TokenType.DEF -> parseDef()
            TokenType.CLASS -> parseClass()
            TokenType.RETURN -> parseReturn()
            TokenType.BREAK -> { advance(); consumeLineEnd(); BreakStmt(t.line) }
            TokenType.CONTINUE -> { advance(); consumeLineEnd(); ContinueStmt(t.line) }
            TokenType.PASS -> { advance(); consumeLineEnd(); PassStmt(t.line) }
            TokenType.TRY -> parseTry()
            TokenType.INDENT -> throw PyIndentationError(t.line, "unexpected indent")
            else -> parseSimpleStmt()
        }
    }

    private fun parseIf(): Stmt {
        val startLine = expect(TokenType.IF, "Expected 'if'").line
        val branches = mutableListOf<Pair<Expr, List<Stmt>>>()
        val cond = parseExpr()
        expect(TokenType.COLON, "Missing ':' after if condition")
        val body = parseSuite()
        branches.add(cond to body)

        while (check(TokenType.ELIF)) {
            advance()
            val elifCond = parseExpr()
            expect(TokenType.COLON, "Missing ':' after elif condition")
            val elifBody = parseSuite()
            branches.add(elifCond to elifBody)
        }

        val elseBody = if (check(TokenType.ELSE)) {
            advance()
            expect(TokenType.COLON, "Missing ':' after else")
            parseSuite()
        } else {
            emptyList()
        }
        return IfStmt(branches, elseBody, startLine)
    }

    private fun parseFor(): Stmt {
        val startLine = expect(TokenType.FOR, "Expected 'for'").line
        val names = mutableListOf<String>()
        names.add(expect(TokenType.IDENT, "Expected variable name after 'for'").text)
        while (match(TokenType.COMMA)) {
            names.add(expect(TokenType.IDENT, "Expected variable name after ','").text)
        }
        expect(TokenType.IN, "Expected 'in' in for loop")
        val iterable = parseExpr()
        expect(TokenType.COLON, "Missing ':' at end of for loop header")
        val body = parseSuite()
        return ForStmt(names, iterable, body, startLine)
    }

    private fun parseWhile(): Stmt {
        val startLine = expect(TokenType.WHILE, "Expected 'while'").line
        val cond = parseExpr()
        expect(TokenType.COLON, "Missing ':' after while condition")
        val body = parseSuite()
        return WhileStmt(cond, body, startLine)
    }

    private fun parseDef(): Stmt {
        val startLine = expect(TokenType.DEF, "Expected 'def'").line
        val name = expect(TokenType.IDENT, "Expected function name after 'def'").text
        expect(TokenType.LPAREN, "Expected '(' after function name")
        val params = mutableListOf<String>()
        val defaults = linkedMapOf<String, Expr>()
        if (!check(TokenType.RPAREN)) {
            do {
                val pName = expect(TokenType.IDENT, "Expected parameter name").text
                params.add(pName)
                if (match(TokenType.ASSIGN)) {
                    defaults[pName] = parseExpr()
                }
            } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
        }
        expect(TokenType.RPAREN, "Expected ')' after function parameters")
        expect(TokenType.COLON, "Missing ':' at end of def header")
        val body = parseSuite()
        return DefStmt(name, params, defaults, body, startLine)
    }

    private fun parseClass(): Stmt {
        val startLine = expect(TokenType.CLASS, "Expected 'class'").line
        val name = expect(TokenType.IDENT, "Expected class name").text
        var baseName: String? = null
        if (match(TokenType.LPAREN)) {
            if (!check(TokenType.RPAREN)) {
                baseName = expect(TokenType.IDENT, "Expected base class name").text
            }
            expect(TokenType.RPAREN, "Expected ')'")
        }
        expect(TokenType.COLON, "Missing ':' after class header")
        val body = parseSuite()
        return ClassStmt(name, baseName, body, startLine)
    }

    private fun parseReturn(): Stmt {
        val ln = expect(TokenType.RETURN, "Expected 'return'").line
        val expr = if (!check(TokenType.NEWLINE) && !check(TokenType.EOF) && !check(TokenType.DEDENT)) {
            parseExprOrTuple()
        } else null
        consumeLineEnd()
        return ReturnStmt(expr, ln)
    }

    private fun parseTry(): Stmt {
        val ln = expect(TokenType.TRY, "Expected 'try'").line
        expect(TokenType.COLON, "Missing ':' after try")
        val tryBody = parseSuite()
        expect(TokenType.EXCEPT, "Expected 'except' block after try")
        // Optional exception type / as alias
        if (check(TokenType.IDENT)) {
            advance()
            if (check(TokenType.IDENT) && peek().text == "as") {
                advance()
                if (check(TokenType.IDENT)) advance()
            }
        }
        expect(TokenType.COLON, "Missing ':' after except")
        val exceptBody = parseSuite()
        return TryStmt(tryBody, exceptBody, ln)
    }

    private fun parseSuite(): List<Stmt> {
        if (!check(TokenType.NEWLINE)) {
            // Single-line suite like `if x > 0: print(x)`
            val single = parseSimpleStmt()
            return listOf(single)
        }
        skipNewlines()
        if (!match(TokenType.INDENT)) {
            throw PyIndentationError(peek().line, "expected an indented block after ':'")
        }
        val stmts = mutableListOf<Stmt>()
        while (!check(TokenType.DEDENT) && !check(TokenType.EOF)) {
            skipNewlines()
            if (check(TokenType.DEDENT) || check(TokenType.EOF)) break
            stmts.add(parseStmt())
        }
        match(TokenType.DEDENT)
        return stmts
    }

    private fun parseSimpleStmt(): Stmt {
        val line = peek().line
        val firstExpr = parseExpr()

        // Multiple targets tuple unpacking: a, b = 1, 2
        val exprs = mutableListOf(firstExpr)
        var hadComma = false
        while (match(TokenType.COMMA)) {
            hadComma = true
            if (check(TokenType.ASSIGN) || check(TokenType.NEWLINE) || check(TokenType.EOF)) break
            exprs.add(parseExpr())
        }

        if (match(TokenType.ASSIGN)) {
            val targets = exprs.map { exprToTarget(it, line) }
            val value = parseExprOrTuple()
            consumeLineEnd()
            return AssignStmt(targets, value, line)
        }

        val augOps = setOf(
            TokenType.PLUS_ASSIGN, TokenType.MINUS_ASSIGN, TokenType.STAR_ASSIGN,
            TokenType.SLASH_ASSIGN, TokenType.DOUBLE_SLASH_ASSIGN, TokenType.PERCENT_ASSIGN
        )
        if (peek().type in augOps && exprs.size == 1) {
            val op = advance().type
            val target = exprToTarget(firstExpr, line)
            val value = parseExpr()
            consumeLineEnd()
            return AugAssignStmt(target, op, value, line)
        }

        consumeLineEnd()
        val finalExpr = if (hadComma && exprs.size > 1) TupleLit(exprs, line) else firstExpr
        return ExprStmt(finalExpr, line)
    }

    private fun exprToTarget(expr: Expr, line: Int): AssignTarget = when (expr) {
        is VarExpr -> VarTarget(expr.name)
        is IndexExpr -> IndexTarget(expr.obj, expr.index)
        is AttrExpr -> AttrTarget(expr.obj, expr.name)
        else -> throw PySyntaxError(line, "cannot assign to expression")
    }

    private fun parseExprOrTuple(): Expr {
        val first = parseExpr()
        if (!check(TokenType.COMMA)) return first
        val items = mutableListOf(first)
        while (match(TokenType.COMMA)) {
            if (check(TokenType.NEWLINE) || check(TokenType.EOF) || check(TokenType.RPAREN)) break
            items.add(parseExpr())
        }
        return TupleLit(items, first.line)
    }

    private fun parseExpr(): Expr {
        val expr = parseOr()
        if (match(TokenType.IF)) {
            val cond = parseOr()
            expect(TokenType.ELSE, "Expected 'else' in conditional expression")
            val ifFalse = parseExpr()
            return TernaryExpr(cond, expr, ifFalse, expr.line)
        }
        return expr
    }

    private fun parseOr(): Expr {
        var left = parseAnd()
        while (match(TokenType.OR)) {
            val right = parseAnd()
            left = BinaryExpr(left, TokenType.OR, right, left.line)
        }
        return left
    }

    private fun parseAnd(): Expr {
        var left = parseNot()
        while (match(TokenType.AND)) {
            val right = parseNot()
            left = BinaryExpr(left, TokenType.AND, right, left.line)
        }
        return left
    }

    private fun parseNot(): Expr {
        if (match(TokenType.NOT)) {
            val ln = previous().line
            return UnaryExpr(TokenType.NOT, parseNot(), ln)
        }
        return parseComparison()
    }

    private fun parseComparison(): Expr {
        val left = parseAdditive()
        val ops = mutableListOf<String>()
        val comps = mutableListOf<Expr>()

        while (true) {
            val opStr = when {
                match(TokenType.EQ) -> "=="
                match(TokenType.NEQ) -> "!="
                match(TokenType.LT) -> "<"
                match(TokenType.LTE) -> "<="
                match(TokenType.GT) -> ">"
                match(TokenType.GTE) -> ">="
                match(TokenType.IN) -> "in"
                check(TokenType.NOT) && peekNext().type == TokenType.IN -> {
                    advance(); advance(); "not in"
                }
                match(TokenType.IS) -> {
                    if (match(TokenType.NOT)) "is not" else "is"
                }
                else -> null
            } ?: break
            ops.add(opStr)
            comps.add(parseAdditive())
        }

        return if (ops.isEmpty()) left else CompareExpr(left, ops, comps, left.line)
    }

    private fun parseAdditive(): Expr {
        var left = parseMultiplicative()
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            val op = advance().type
            val right = parseMultiplicative()
            left = BinaryExpr(left, op, right, left.line)
        }
        return left
    }

    private fun parseMultiplicative(): Expr {
        var left = parseUnary()
        while (check(TokenType.STAR) || check(TokenType.SLASH) ||
            check(TokenType.DOUBLE_SLASH) || check(TokenType.PERCENT)
        ) {
            val op = advance().type
            val right = parseUnary()
            left = BinaryExpr(left, op, right, left.line)
        }
        return left
    }

    private fun parseUnary(): Expr {
        if (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            val tok = advance()
            return UnaryExpr(tok.type, parseUnary(), tok.line)
        }
        return parsePower()
    }

    private fun parsePower(): Expr {
        val base = parsePostfix()
        if (match(TokenType.DOUBLE_STAR)) {
            val exp = parseUnary()
            return BinaryExpr(base, TokenType.DOUBLE_STAR, exp, base.line)
        }
        return base
    }

    private fun parsePostfix(): Expr {
        var expr = parsePrimary()
        while (true) {
            expr = when {
                match(TokenType.LPAREN) -> {
                    val args = mutableListOf<Expr>()
                    val kwargs = linkedMapOf<String, Expr>()
                    if (!check(TokenType.RPAREN)) {
                        do {
                            if (check(TokenType.IDENT) && peekNext().type == TokenType.ASSIGN) {
                                val k = advance().text
                                advance() // '='
                                kwargs[k] = parseExpr()
                            } else {
                                args.add(parseExpr())
                            }
                        } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
                    }
                    expect(TokenType.RPAREN, "Missing closing ')'")
                    CallExpr(expr, args, kwargs, expr.line)
                }
                match(TokenType.LBRACKET) -> {
                    val start: Expr? = if (check(TokenType.COLON)) null else parseExpr()
                    if (match(TokenType.COLON)) {
                        val stop: Expr? = if (check(TokenType.COLON) || check(TokenType.RBRACKET)) null else parseExpr()
                        val step: Expr? = if (match(TokenType.COLON)) {
                            if (check(TokenType.RBRACKET)) null else parseExpr()
                        } else null
                        expect(TokenType.RBRACKET, "Missing closing ']'")
                        SliceExpr(expr, start, stop, step, expr.line)
                    } else {
                        expect(TokenType.RBRACKET, "Missing closing ']'")
                        IndexExpr(expr, start!!, expr.line)
                    }
                }
                match(TokenType.DOT) -> {
                    val attr = expect(TokenType.IDENT, "Expected attribute name after '.'").text
                    AttrExpr(expr, attr, expr.line)
                }
                else -> return expr
            }
        }
    }

    private fun parsePrimary(): Expr {
        val tok = peek()
        return when (tok.type) {
            TokenType.INT -> { advance(); IntLit(tok.text.toLong(), tok.line) }
            TokenType.FLOAT -> { advance(); FloatLit(tok.text.toDouble(), tok.line) }
            TokenType.STRING -> { advance(); StringLit(tok.text, tok.line) }
            TokenType.FSTRING -> { advance(); FStringExpr(tok.text, tok.line) }
            TokenType.TRUE -> { advance(); BoolLit(true, tok.line) }
            TokenType.FALSE -> { advance(); BoolLit(false, tok.line) }
            TokenType.NONE -> { advance(); NoneLit(tok.line) }
            TokenType.IDENT -> { advance(); VarExpr(tok.text, tok.line) }
            TokenType.LPAREN -> {
                advance()
                if (match(TokenType.RPAREN)) return TupleLit(emptyList(), tok.line)
                val first = parseExpr()
                if (match(TokenType.COMMA)) {
                    val items = mutableListOf(first)
                    if (!check(TokenType.RPAREN)) {
                        do {
                            items.add(parseExpr())
                        } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
                    }
                    expect(TokenType.RPAREN, "Missing closing ')'")
                    TupleLit(items, tok.line)
                } else {
                    expect(TokenType.RPAREN, "Missing closing ')'")
                    first
                }
            }
            TokenType.LBRACKET -> {
                advance()
                if (match(TokenType.RBRACKET)) return ListLit(emptyList(), tok.line)
                val first = parseExpr()
                if (match(TokenType.FOR)) {
                    val varName = expect(TokenType.IDENT, "Expected loop variable in list comprehension").text
                    expect(TokenType.IN, "Expected 'in' in list comprehension")
                    val iterable = parseOr()
                    val cond = if (match(TokenType.IF)) parseExpr() else null
                    expect(TokenType.RBRACKET, "Missing closing ']'")
                    ListCompExpr(first, varName, iterable, cond, tok.line)
                } else {
                    val items = mutableListOf(first)
                    while (match(TokenType.COMMA) && !check(TokenType.RBRACKET)) {
                        items.add(parseExpr())
                    }
                    expect(TokenType.RBRACKET, "Missing closing ']'")
                    ListLit(items, tok.line)
                }
            }
            TokenType.LBRACE -> {
                advance()
                val pairs = mutableListOf<Pair<Expr, Expr>>()
                if (!check(TokenType.RBRACE)) {
                    do {
                        val k = parseExpr()
                        expect(TokenType.COLON, "Expected ':' in dictionary")
                        val v = parseExpr()
                        pairs.add(k to v)
                    } while (match(TokenType.COMMA) && !check(TokenType.RBRACE))
                }
                expect(TokenType.RBRACE, "Missing closing '}'")
                DictLit(pairs, tok.line)
            }
            else -> throw PySyntaxError(tok.line, "unexpected token '${tok.text.ifEmpty { tok.type.name }}'")
        }
    }

    private fun skipNewlines() {
        while (check(TokenType.NEWLINE)) advance()
    }

    private fun consumeLineEnd() {
        if (check(TokenType.NEWLINE)) {
            advance()
        } else if (!check(TokenType.EOF) && !check(TokenType.DEDENT)) {
            throw PySyntaxError(peek().line, "invalid syntax near '${peek().text}'")
        }
    }

    private fun peek(): Token = tokens.getOrElse(pos) { tokens.last() }
    private fun peekNext(): Token = tokens.getOrElse(pos + 1) { tokens.last() }
    private fun previous(): Token = tokens[(pos - 1).coerceAtLeast(0)]
    private fun check(type: TokenType): Boolean = peek().type == type
    private fun advance(): Token = tokens[pos++].also { if (pos > tokens.size) pos = tokens.size }
    private fun match(type: TokenType): Boolean {
        if (check(type)) { advance(); return true }
        return false
    }
    private fun expect(type: TokenType, message: String): Token {
        if (check(type)) return advance()
        throw PySyntaxError(peek().line, "$message (found '${peek().text.ifEmpty { peek().type.name }}')")
    }
}
