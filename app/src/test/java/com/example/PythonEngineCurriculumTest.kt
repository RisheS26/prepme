package com.example

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.data.curriculum.CurriculumRepository
import com.example.engine.PythonInterpreter
import com.example.ui.components.PythonEditorLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PythonEngineCurriculumTest {

    @Test
    fun allPlayableLessonSolutionsPassAllTests() {
        val playable = CurriculumRepository.allLessons.filter { it.isPlayable }
        assertTrue("Expected at least 12 playable lessons", playable.size >= 12)
        for (lesson in playable) {
            val suite = PythonInterpreter.runTestSuite(lesson.solutionCode, lesson.testCases)
            assertTrue(
                "Lesson ${lesson.id} (${lesson.title}) failed: ${suite.results.filter { !it.passed }}",
                suite.allPassed
            )
        }
    }

    @Test
    fun allBossMiniProblemSolutionsPassAllTests() {
        val bosses = CurriculumRepository.modules.mapNotNull { it.bossTest }
        assertEquals(2, bosses.size)
        for (boss in bosses) {
            for (problem in boss.miniProblems) {
                val suite = PythonInterpreter.runTestSuite(problem.solutionCode, problem.testCases)
                assertTrue(
                    "Boss problem ${problem.id} failed: ${suite.results.filter { !it.passed }}",
                    suite.allPassed
                )
            }
        }
    }

    @Test
    fun smartMistakeExplainerHandlesCommonPythonErrors() {
        val syntaxRes = PythonInterpreter().execute("if 5 > 3\n    print('hi')")
        assertFalse(syntaxRes.isSuccess)
        assertEquals("SyntaxError", syntaxRes.explanation?.errorType)

        val indentRes = PythonInterpreter().execute("if 5 > 3:\nprint('hi')")
        assertFalse(indentRes.isSuccess)
        assertEquals("IndentationError", indentRes.explanation?.errorType)

        val typeRes = PythonInterpreter().execute("print('Age: ' + 15)")
        assertFalse(typeRes.isSuccess)
        assertEquals("TypeError", typeRes.explanation?.errorType)

        val indexRes = PythonInterpreter().execute("nums = [1, 2]\nprint(nums[5])")
        assertFalse(indexRes.isSuccess)
        assertEquals("IndexError", indexRes.explanation?.errorType)

        val nameRes = PythonInterpreter().execute("print(unknown_box)")
        assertFalse(nameRes.isSuccess)
        assertEquals("NameError", nameRes.explanation?.errorType)

        val loopRes = PythonInterpreter().execute("x = 1\nwhile x > 0:\n    x = x + 1")
        assertFalse(loopRes.isSuccess)
        assertEquals("InfiniteLoopError", loopRes.explanation?.errorType)
        assertNotNull(loopRes.explanation?.analogy)
    }

    @Test
    fun autoCloseBracketsQuotesAndAutoIndentWorkCorrectly() {
        // Auto-close '(' -> '()' with cursor inside at index 6
        val beforeParen = TextFieldValue("print", TextRange(5))
        val typedParen = TextFieldValue("print(", TextRange(6))
        val afterParen = PythonEditorLogic.processSmartEdit(beforeParen, typedParen)
        assertEquals("print()", afterParen.text)
        assertEquals(TextRange(6), afterParen.selection)

        // Auto-close '"' inside print() -> print("") with cursor inside at index 7
        val typedQuote = TextFieldValue("print(\")", TextRange(7))
        val afterQuote = PythonEditorLogic.processSmartEdit(afterParen, typedQuote)
        assertEquals("print(\"\")", afterQuote.text)
        assertEquals(TextRange(7), afterQuote.selection)

        // Smart skip-over when typing closing '"'
        val beforeSkip = TextFieldValue("print(\"hi\")", TextRange(9))
        val typedCloseQuote = TextFieldValue("print(\"hi\"\")", TextRange(10))
        val afterSkip = PythonEditorLogic.processSmartEdit(beforeSkip, typedCloseQuote)
        assertEquals("print(\"hi\")", afterSkip.text)
        assertEquals(TextRange(10), afterSkip.selection)

        // Smart backspace removes empty pair ()
        val emptyPair = TextFieldValue("print()", TextRange(6))
        val deletedOpen = TextFieldValue("print)", TextRange(5))
        val afterBs = PythonEditorLogic.processSmartEdit(emptyPair, deletedOpen)
        assertEquals("print", afterBs.text)
        assertEquals(TextRange(5), afterBs.selection)

        // Auto-indent +4 spaces after ':'
        val beforeEnter = TextFieldValue("if x > 0:", TextRange(9))
        val typedEnter = TextFieldValue("if x > 0:\n", TextRange(10))
        val afterEnter = PythonEditorLogic.processSmartEdit(beforeEnter, typedEnter)
        assertEquals("if x > 0:\n    ", afterEnter.text)
        assertEquals(TextRange(14), afterEnter.selection)
    }

    @Test
    fun stepTraceCapturesLiveVariableChanges() {
        val code = "total = 0\nfor i in range(1, 4):\n    total += i\nprint(total)"
        val res = PythonInterpreter(recordTrace = true).execute(code)
        assertTrue(res.isSuccess)
        assertEquals("6", res.output)
        assertTrue("Expected at least 5 trace frames", res.traceFrames.size >= 5)
        assertEquals("0", res.traceFrames.first().variables["total"])
        assertEquals("6", res.traceFrames.last().variables["total"])
    }
}
