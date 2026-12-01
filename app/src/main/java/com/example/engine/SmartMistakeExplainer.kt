package com.example.engine

object SmartMistakeExplainer {

    fun explainException(error: PythonException, sourceCode: String): MistakeExplanation {
        val lineText = sourceCode.lines().getOrNull((error.line - 1).coerceAtLeast(0))?.trim().orEmpty()
        return when (error) {
            is PyIndentationError -> MistakeExplanation(
                errorType = "IndentationError",
                title = "Spacing Is Out of Line (Line ${error.line})",
                plainEnglish = "Python uses spaces at the start of a line to know which steps belong inside an if, for, while, or def block. Line ${error.line} has either too many or too few spaces.",
                analogy = "Think of indentation like bullet points in a recipe: sub-steps must line up neatly under their main heading.",
                quickFixTip = "Use 4 spaces for code inside a block (tap the 'Tab' button in the toolbar) and remove extra leading spaces on normal lines.",
                line = error.line
            )

            is PySyntaxError -> {
                val msgLower = error.rawMessage.lowercase()
                when {
                    msgLower.contains("missing ':'") -> MistakeExplanation(
                        errorType = "SyntaxError",
                        title = "Missing Colon ':' (Line ${error.line})",
                        plainEnglish = "Every if, elif, else, for, while, or def line must end with a colon ':' to tell Python a new group of steps is starting.",
                        analogy = "A colon is like saying 'here comes the list of steps:' before writing a checklist.",
                        quickFixTip = "Add a ':' at the very end of line ${error.line}.",
                        line = error.line
                    )
                    msgLower.contains("unterminated string") -> MistakeExplanation(
                        errorType = "SyntaxError",
                        title = "Unclosed Text Quote (Line ${error.line})",
                        plainEnglish = "You started a piece of text with a quote mark, but forgot to close it with the matching quote mark on line ${error.line}.",
                        analogy = "Quotes work like bookends—every opening quote needs a matching partner at the end of the words.",
                        quickFixTip = "Check line ${error.line} and make sure both ends of your text use the same quote (\"...\" or '...').",
                        line = error.line
                    )
                    msgLower.contains("missing closing ')'") || msgLower.contains("missing closing ']'") -> MistakeExplanation(
                        errorType = "SyntaxError",
                        title = "Unclosed Bracket (Line ${error.line})",
                        plainEnglish = "You opened a bracket '(' or '[' on line ${error.line}, so Python kept looking for the matching closing bracket and couldn't find it.",
                        analogy = "Brackets are like opening and closing a lunchbox—you must close every box you open.",
                        quickFixTip = "Count your '(' and ')' on line ${error.line} and add the missing closing bracket.",
                        line = error.line
                    )
                    lineText.startsWith("if ") && lineText.contains("=") && !lineText.contains("==") &&
                        !lineText.contains("!=") && !lineText.contains("<=") && !lineText.contains(">=") -> MistakeExplanation(
                        errorType = "SyntaxError",
                        title = "Use '==' to Compare, Not '=' (Line ${error.line})",
                        plainEnglish = "A single '=' puts a value into a storage box. Inside an 'if', use double '==' to ask if two things are equal.",
                        analogy = "Single '=' is putting apples in a box; double '==' is peeking inside to check how many apples are there.",
                        quickFixTip = "Change '=' to '==' in your if condition on line ${error.line}.",
                        line = error.line
                    )
                    else -> MistakeExplanation(
                        errorType = "SyntaxError",
                        title = "Python Didn't Understand Line ${error.line}",
                        plainEnglish = "There is a small grammar slip on line ${error.line}: ${error.rawMessage}. Python couldn't read that sentence.",
                        analogy = "Just like a missing word or punctuation mark makes an English sentence confusing, Python needs exact punctuation.",
                        quickFixTip = "Re-read line ${error.line} carefully for missing colons ':', quotes '\"', or parentheses '()'.",
                        line = error.line
                    )
                }
            }

            is PyNameError -> {
                val missingName = Regex("'([^']+)'").find(error.rawMessage)?.groupValues?.getOrNull(1) ?: "that name"
                MistakeExplanation(
                    errorType = "NameError",
                    title = "Unknown Name '$missingName' (Line ${error.line})",
                    plainEnglish = "Python looked for a storage box or command named '$missingName' on line ${error.line}, but couldn't find it. Either it has a small spelling/capitalization typo, or you forgot quotes around plain text.",
                    analogy = "It's like asking a friend to hand you the 'snakcs' box when the label actually says 'snacks'—exact spelling matters!",
                    quickFixTip = "Check the spelling and capitals of '$missingName', or put quotes around it if you meant plain text.",
                    line = error.line
                )
            }

            is PyTypeError -> {
                val msg = error.rawMessage
                val isStrIntAdd = msg.contains("for +") && msg.contains("str") && (msg.contains("int") || msg.contains("float"))
                if (isStrIntAdd) {
                    MistakeExplanation(
                        errorType = "TypeError",
                        title = "Can't Mix Text and Numbers Directly (Line ${error.line})",
                        plainEnglish = "You tried to add plain text (str) and a number (int/float) together using '+' on line ${error.line}. Python doesn't know if you want math or glued-together words.",
                        analogy = "You can't add the word 'five' to 3 apples unless you convert both to the same kind first.",
                        quickFixTip = "Wrap numbers with str(num) to glue text, convert text with int(text) for math, or use an f-string like f\"Total: {total}\".",
                        line = error.line
                    )
                } else {
                    MistakeExplanation(
                        errorType = "TypeError",
                        title = "Wrong Data Kind Used (Line ${error.line})",
                        plainEnglish = "On line ${error.line}, an operation got a different kind of value than it expected (${error.rawMessage}). For example, doing math on text or looping over a single number.",
                        analogy = "It's like trying to plug a USB cable into an electrical wall outlet—both carry power, but they don't fit together directly.",
                        quickFixTip = "Check whether your variables are text (str), whole numbers (int), or lists, and convert with int() or str() if needed.",
                        line = error.line
                    )
                }
            }

            is PyIndexError -> MistakeExplanation(
                errorType = "IndexError",
                title = "List Position Doesn't Exist (Line ${error.line})",
                plainEnglish = "Your code asked for a slot number that is past the end of the list or text on line ${error.line}. Remember that Python starts counting slots at 0, not 1!",
                analogy = "If an apartment floor only has doors 0, 1, and 2, knocking on door 3 hits a blank wall.",
                quickFixTip = "For a list of length N, the last valid index is N - 1 (or -1). Check your loop range or index number.",
                line = error.line
            )

            is PyZeroDivisionError -> MistakeExplanation(
                errorType = "ZeroDivisionError",
                title = "Can't Divide by Zero (Line ${error.line})",
                plainEnglish = "Your math on line ${error.line} tried to divide a number by 0, which is impossible.",
                analogy = "You can't split 10 pizza slices evenly among 0 people.",
                quickFixTip = "Make sure the number you divide by is never 0 (use an 'if count > 0:' check if it comes from input).",
                line = error.line
            )

            is PyValueError -> MistakeExplanation(
                errorType = "ValueError",
                title = "Value Couldn't Be Converted (Line ${error.line})",
                plainEnglish = "Python got the right type of input on line ${error.line}, but the content itself didn't make sense (${error.rawMessage}).",
                analogy = "It's like trying to read the word 'banana' as a phone number—it's text, just not digits.",
                quickFixTip = "Check what text you passed into int() or float() and make sure it contains digits.",
                line = error.line
            )

            is PyKeyError -> MistakeExplanation(
                errorType = "KeyError",
                title = "Missing Dictionary Label (Line ${error.line})",
                plainEnglish = "You looked up a key in a dictionary on line ${error.line}, but that key isn't stored in it yet.",
                analogy = "Like searching your phone contacts for 'Alex' when you haven't saved their number yet.",
                quickFixTip = "Use my_dict.get(key, 0) to safely return a default value if the key isn't there.",
                line = error.line
            )

            is PyInfiniteLoopError -> MistakeExplanation(
                errorType = "InfiniteLoopError",
                title = "Loop Kept Going Forever!",
                plainEnglish = "Your loop on line ${error.line} ran thousands of times without ever reaching a stop condition, so PyPath safely paused it.",
                analogy = "Like running laps on a track when you forgot to count each lap—you'd never know when to stop!",
                quickFixTip = "Inside a while loop, make sure your counter variable changes each round so the condition eventually becomes False.",
                line = error.line
            )

            else -> MistakeExplanation(
                errorType = error.errorType,
                title = "Something Went Wrong (Line ${error.line})",
                plainEnglish = "Python hit a problem on line ${error.line}: ${error.rawMessage}.",
                analogy = "Even experienced cooks check each ingredient step-by-step when a dish doesn't turn out right.",
                quickFixTip = "Read line ${error.line} and try printing your variables right above it to see what they hold.",
                line = error.line
            )
        }
    }

    fun explainWrongOutput(
        expected: String,
        actual: String,
        userCode: String,
        stdinLines: List<String>
    ): MistakeExplanation {
        val hasPrint = userCode.contains("print(")
        return when {
            actual.isEmpty() && !hasPrint -> MistakeExplanation(
                errorType = "WrongOutput",
                title = "Nothing Was Printed!",
                plainEnglish = "Your code ran without crashing, but it didn't display anything on screen. We expected \"$expected\", but got an empty screen.",
                analogy = "You solved the math problem in your head, but forgot to write the answer down on the test paper!",
                quickFixTip = "Use print(...) at the end to show your final result."
            )
            actual.isEmpty() -> MistakeExplanation(
                errorType = "WrongOutput",
                title = "Empty Output",
                plainEnglish = "Your program ran, but none of your print() lines actually executed for this test case (we expected \"$expected\").",
                analogy = "It's like none of the doors in an if/else hallway opened, so nobody walked out.",
                quickFixTip = "Check your if/elif/else or loop conditions to make sure something gets printed for inputs: ${stdinLines.joinToString(", ").ifEmpty { "default" }}."
            )
            actual.equals(expected, ignoreCase = true) -> MistakeExplanation(
                errorType = "WrongOutput",
                title = "So Close! Check Uppercase/Lowercase",
                plainEnglish = "Your answer has the right words, just different capital letters! Expected \"$expected\", but your code printed \"$actual\".",
                analogy = "Computers compare letters strictly—to Python, 'Yes' and 'yes' look like two slightly different stickers.",
                quickFixTip = "Match the exact capitalization shown in the expected output: \"$expected\"."
            )
            actual.replace(" ", "") == expected.replace(" ", "") -> MistakeExplanation(
                errorType = "WrongOutput",
                title = "Tiny Spacing Difference",
                plainEnglish = "Your letters and numbers are right, just a small extra or missing space! Expected \"$expected\", got \"$actual\".",
                analogy = "Like writing 'HelloWorld' instead of 'Hello World'—almost identical, just needs the space in the right place.",
                quickFixTip = "Check spaces inside your quotes or f-string so it matches \"$expected\"."
            )
            else -> {
                val expNum = expected.toDoubleOrNull()
                val actNum = actual.toDoubleOrNull()
                if (expNum != null && actNum != null && kotlin.math.abs(expNum - actNum) == 1.0) {
                    MistakeExplanation(
                        errorType = "WrongOutput",
                        title = "Off By One! (Got $actual, Expected $expected)",
                        plainEnglish = "Your number is just 1 away from the right answer! This usually happens with range(start, stop) stopping one step early, or using '<' instead of '<='.",
                        analogy = "Counting fence posts vs. spaces between them—it's the most classic programmer slip in the world!",
                        quickFixTip = "Remember range(1, n + 1) includes n, while range(1, n) stops at n - 1."
                    )
                } else {
                    MistakeExplanation(
                        errorType = "WrongOutput",
                        title = "Logic Output Didn't Match",
                        plainEnglish = "Your code ran cleanly without errors, but it printed \"$actual\" instead of \"$expected\".",
                        analogy = "The kitchen worked fine, we just followed a slightly different step in the recipe.",
                        quickFixTip = "Re-check your Step-by-Step Logic steps and trace what value each variable holds for input ${stdinLines.joinToString(", ").ifEmpty { "(none)" }}."
                    )
                }
            }
        }
    }
}
