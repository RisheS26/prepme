package com.example.data.curriculum

import com.example.engine.CodeTestCase

object Module2Curriculum {

    val module = LearningModule(
        id = "mod_2",
        subjectId = "subj_1",
        number = 2,
        title = "Decisions (If/Else) & Loops (For/While)",
        subtitle = "Teach your code to make smart choices and repeat boring tasks automatically.",
        realWorldHook = "Decisions are traffic lights; loops are scanning every item on a grocery receipt.",
        isFullyPopulated = true,
        lessons = listOf(
            Lesson(
                id = "m2_l1",
                moduleId = "mod_2",
                orderIndex = 1,
                title = "Fork in the Road (if & else)",
                topicTag = "If / Else",
                durationMinutes = 5,
                xpReward = 55,
                analogyTitle = "Movie Theater Ticket Gate",
                analogyStory = "Imagine standing at a movie gate with a rule: 'If your age is 13 or older, enter the Teen room; otherwise, go to the Kids room.' Python uses if and else the exact same way—just remember the colon ':' and 4 spaces of indentation for the steps inside!",
                problemTitle = "Pass or Retry Exam Checker",
                problemDescription = "Read a student's test score (whole number) from input(). If the score is 60 or higher, print Pass. Otherwise, print Try again.",
                exampleInput = "72",
                exampleOutput = "Pass",
                conceptTakeaway = "Use >= for 'greater than or equal to'. Always end if/else lines with ':' and indent inside by 4 spaces.",
                logicSteps = listOf(
                    LogicStep("s1", "Read the test score as a whole number", "score = int(input())"),
                    LogicStep("s2", "Check if score is 60 or higher — if yes, print 'Pass'", "if score >= 60:"),
                    LogicStep("s3", "Otherwise (else), print 'Try again'", "else:")
                ),
                starterCode = "score = int(input())\n# Write your if / else decision below\n",
                solutionCode = "score = int(input())\nif score >= 60:\n    print(\"Pass\")\nelse:\n    print(\"Try again\")",
                hints = ProgressiveHints(
                    logicNudge = "Compare score against 60 using >= so that 60 itself also counts as Pass.",
                    structureHint = "if score >= 60:\n    print(\"Pass\")\nelse:\n    print(\"Try again\")",
                    lineByLineWalkthrough = "Line 1: score = int(input())\nLine 2: if score >= 60:\nLine 3:     print(\"Pass\")\nLine 4: else:\nLine 5:     print(\"Try again\")"
                ),
                testCases = listOf(
                    CodeTestCase("m2_l1_t1", "Score 72 -> Pass", listOf("72"), "Pass"),
                    CodeTestCase("m2_l1_t2", "Score 60 -> Pass (boundary!)", listOf("60"), "Pass"),
                    CodeTestCase("m2_l1_t3", "Score 45 -> Try again", listOf("45"), "Try again")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l1",
                    topicTag = "If / Else",
                    prompt = "Which operator checks whether two values are EQUAL inside an if statement?",
                    options = listOf("=", "==", "!=", ":="),
                    correctIndex = 1,
                    explanation = "Single '=' stores into a variable box; double '==' checks if two sides match."
                )
            ),
            Lesson(
                id = "m2_l2",
                moduleId = "mod_2",
                orderIndex = 2,
                title = "Multiple Doors (elif Chains)",
                topicTag = "Elif Chains",
                durationMinutes = 5,
                xpReward = 55,
                analogyTitle = "Picking a Jacket for the Weather",
                analogyStory = "Before stepping outside, you check the thermometer from top to bottom: If it's freezing (under 10°C), wear a heavy coat. Else if it's mild (under 25°C), grab a hoodie. Otherwise, wear a T-shirt! Python checks if -> elif -> else in order and stops at the FIRST door that matches.",
                problemTitle = "Weather Outfit Advisor",
                problemDescription = "Read today's temperature (whole number in °C) from input():\n• If temp < 10 -> print Coat\n• Else if temp < 25 -> print Hoodie\n• Otherwise -> print T-shirt",
                exampleInput = "18",
                exampleOutput = "Hoodie",
                conceptTakeaway = "elif means 'else, if'. Python checks conditions top-to-bottom and runs ONLY the first matching block.",
                logicSteps = listOf(
                    LogicStep("s1", "Read the temperature as a whole number", "temp = int(input())"),
                    LogicStep("s2", "If temp is less than 10, print 'Coat'", "if temp < 10:"),
                    LogicStep("s3", "Otherwise if temp is less than 25, print 'Hoodie'", "elif temp < 25:"),
                    LogicStep("s4", "In all other cases, print 'T-shirt'", "else:")
                ),
                starterCode = "temp = int(input())\n# Choose Coat, Hoodie, or T-shirt\n",
                solutionCode = "temp = int(input())\nif temp < 10:\n    print(\"Coat\")\nelif temp < 25:\n    print(\"Hoodie\")\nelse:\n    print(\"T-shirt\")",
                hints = ProgressiveHints(
                    logicNudge = "Check the coldest temperature first (< 10), then the middle range (< 25), then catch everything hotter with else.",
                    structureHint = "if temp < 10:\n    ...\nelif temp < 25:\n    ...\nelse:\n    ...",
                    lineByLineWalkthrough = "if temp < 10:\n    print(\"Coat\")\nelif temp < 25:\n    print(\"Hoodie\")\nelse:\n    print(\"T-shirt\")"
                ),
                testCases = listOf(
                    CodeTestCase("m2_l2_t1", "5°C -> Coat", listOf("5"), "Coat"),
                    CodeTestCase("m2_l2_t2", "18°C -> Hoodie", listOf("18"), "Hoodie"),
                    CodeTestCase("m2_l2_t3", "30°C -> T-shirt", listOf("30"), "T-shirt")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l2",
                    topicTag = "Elif Chains",
                    prompt = "If x = 5, what prints from:\nif x < 10: print('A')\nelif x < 20: print('B')",
                    options = listOf("A", "B", "Both A and B", "Nothing"),
                    correctIndex = 0,
                    explanation = "Because 'if x < 10' matched first, Python skips the elif block completely!"
                )
            ),
            Lesson(
                id = "m2_l3",
                moduleId = "mod_2",
                orderIndex = 3,
                title = "Combining Rules (and / or)",
                topicTag = "Boolean Logic",
                durationMinutes = 5,
                xpReward = 60,
                analogyTitle = "Roller Coaster Boarding Rules",
                analogyStory = "To board a roller coaster, you must be tall enough AND have a ticket—BOTH rules must be true! Meanwhile, to get a student discount, you need a student ID OR be under 18—just ONE rule needs to be true.",
                problemTitle = "Amusement Park Ride Gate",
                problemDescription = "Read two whole numbers from input():\nLine 1: height (in cm)\nLine 2: age (in years)\nA visitor can ride if height >= 120 AND age >= 8. Print Ride allowed! if both are true, otherwise print Sorry, not yet.",
                exampleInput = "130\n10",
                exampleOutput = "Ride allowed!",
                conceptTakeaway = "Use 'and' when BOTH rules must pass. Use 'or' when AT LEAST ONE rule must pass.",
                logicSteps = listOf(
                    LogicStep("s1", "Read height and age as whole numbers", "2 int(input()) lines"),
                    LogicStep("s2", "Check if BOTH height >= 120 AND age >= 8", "if height >= 120 and age >= 8:"),
                    LogicStep("s3", "Print 'Ride allowed!' when true, else print 'Sorry, not yet'", "if / else print")
                ),
                starterCode = "height = int(input())\nage = int(input())\n# Check both rules using 'and'\n",
                solutionCode = "height = int(input())\nage = int(input())\nif height >= 120 and age >= 8:\n    print(\"Ride allowed!\")\nelse:\n    print(\"Sorry, not yet\")",
                hints = ProgressiveHints(
                    logicNudge = "Combine two comparisons on one line using the lowercase word 'and'.",
                    structureHint = "if height >= 120 and age >= 8:\n    print(\"Ride allowed!\")\nelse:\n    print(\"Sorry, not yet\")",
                    lineByLineWalkthrough = "Line 3: if height >= 120 and age >= 8:\nLine 4:     print(\"Ride allowed!\")\nLine 5: else:\nLine 6:     print(\"Sorry, not yet\")"
                ),
                testCases = listOf(
                    CodeTestCase("m2_l3_t1", "Tall & old enough -> Ride allowed!", listOf("130", "10"), "Ride allowed!"),
                    CodeTestCase("m2_l3_t2", "Tall enough but too young -> Sorry, not yet", listOf("125", "6"), "Sorry, not yet"),
                    CodeTestCase("m2_l3_t3", "Old enough but too short -> Sorry, not yet", listOf("110", "12"), "Sorry, not yet")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l3",
                    topicTag = "Boolean Logic",
                    prompt = "When is (A or B) True?",
                    options = listOf(
                        "Only when both A and B are True",
                        "When at least one of A or B is True",
                        "Only when both are False",
                        "Never"
                    ),
                    correctIndex = 1,
                    explanation = "'or' passes as long as A is True, B is True, or both are True!"
                )
            ),
            Lesson(
                id = "m2_l4",
                moduleId = "mod_2",
                orderIndex = 4,
                title = "Checking Every Item (for Loops)",
                topicTag = "For Loops",
                durationMinutes = 6,
                xpReward = 65,
                analogyTitle = "Cashier Scanning a Grocery Cart",
                analogyStory = "Imagine scanning 5 items at checkout. You start with total = 0. For each item in the cart, you add its price to total. That's a 'for' loop! Using range(1, n + 1) lets you visit every number from 1 up to n without copying and pasting code.",
                problemTitle = "Savings Jar 1 to N Counter",
                problemDescription = "You challenge yourself to save $1 on Day 1, $2 on Day 2, $3 on Day 3, all the way up to Day N.\nRead a whole number N from input(), use a for loop to add 1 + 2 + ... + N into a total box, and print the final total.",
                exampleInput = "5",
                exampleOutput = "15",
                conceptTakeaway = "Start total = 0 BEFORE the loop. Use range(1, n + 1) because range stops right before the second number!",
                logicSteps = listOf(
                    LogicStep("s1", "Read N as a whole number and create total = 0", "n = int(input()), total = 0"),
                    LogicStep("s2", "Loop day through every number from 1 up to N (using range(1, n + 1))", "for day in range(1, n + 1):"),
                    LogicStep("s3", "Inside the loop, add day to total", "total = total + day"),
                    LogicStep("s4", "After the loop finishes (not indented!), print total", "print(total)")
                ),
                starterCode = "n = int(input())\ntotal = 0\n# Loop from 1 to n and add each number to total\n",
                solutionCode = "n = int(input())\ntotal = 0\nfor day in range(1, n + 1):\n    total = total + day\nprint(total)",
                hints = ProgressiveHints(
                    logicNudge = "Remember range(1, n) stops at n - 1! Use range(1, n + 1) so Day N is included.",
                    structureHint = "for day in range(1, n + 1):\n    total += day\nprint(total)  # Outside the loop!",
                    lineByLineWalkthrough = "Line 3: for day in range(1, n + 1):\nLine 4:     total = total + day\nLine 5: print(total)"
                ),
                testCases = listOf(
                    CodeTestCase("m2_l4_t1", "Sum 1 to 5 -> 15", listOf("5"), "15"),
                    CodeTestCase("m2_l4_t2", "Sum 1 to 10 -> 55", listOf("10"), "55"),
                    CodeTestCase("m2_l4_t3", "Sum 1 to 1 -> 1", listOf("1"), "1")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l4",
                    topicTag = "For Loops",
                    prompt = "Which numbers does range(1, 5) produce in Python?",
                    options = listOf("1, 2, 3, 4, 5", "1, 2, 3, 4", "0, 1, 2, 3, 4", "2, 3, 4, 5"),
                    correctIndex = 1,
                    explanation = "range(start, stop) starts at start and stops right BEFORE stop—so range(1, 5) gives 1, 2, 3, 4."
                )
            ),
            Lesson(
                id = "m2_l5",
                moduleId = "mod_2",
                orderIndex = 5,
                title = "Loop + Decision Pattern (Counting Matches)",
                topicTag = "Loop Patterns",
                durationMinutes = 6,
                xpReward = 70,
                analogyTitle = "Counting Sunny Days on a Calendar",
                analogyStory = "Look at a week's list of temperatures. How do you count how many days were hot (30°C or above)? Hold up 0 fingers (count = 0). Check each day one by one: IF it's >= 30, raise one more finger (count += 1). This Loop + If pattern solves half of all beginner coding puzzles!",
                problemTitle = "Grocery Bargain Counter",
                problemDescription = "You are given a list of item prices already stored in the variable prices (for example: [4, 12, 7, 20, 9]).\nCount how many items cost LESS than 10 dollars and print that count.",
                exampleInput = "(prices = [4, 12, 7, 20, 9])",
                exampleOutput = "3",
                conceptTakeaway = "Loop through items with 'for price in prices:', put an 'if' inside to filter, and add 1 to count on matches.",
                logicSteps = listOf(
                    LogicStep("s1", "Create a counter box starting at 0 (bargains = 0)", "bargains = 0"),
                    LogicStep("s2", "Loop through each price in the prices list", "for price in prices:"),
                    LogicStep("s3", "Inside the loop, if price < 10, add 1 to bargains", "if price < 10: bargains += 1"),
                    LogicStep("s4", "After the loop finishes, print bargains", "print(bargains)")
                ),
                starterCode = "# 'prices' is already given by the test runner (e.g., [4, 12, 7, 20, 9])\nbargains = 0\n# Loop through prices and count items under 10\n",
                solutionCode = "bargains = 0\nfor price in prices:\n    if price < 10:\n        bargains += 1\nprint(bargains)",
                hints = ProgressiveHints(
                    logicNudge = "Do NOT redefine prices—just loop over it with 'for price in prices:' and check if price < 10.",
                    structureHint = "for price in prices:\n    if price < 10:\n        bargains += 1\nprint(bargains)",
                    lineByLineWalkthrough = "Line 1: bargains = 0\nLine 2: for price in prices:\nLine 3:     if price < 10:\nLine 4:         bargains += 1\nLine 5: print(bargains)"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m2_l5_t1",
                        description = "Counts 3 bargains in [4, 12, 7, 20, 9]",
                        setupCode = "prices = [4, 12, 7, 20, 9]",
                        expectedOutput = "3"
                    ),
                    CodeTestCase(
                        id = "m2_l5_t2",
                        description = "Counts 0 bargains when everything is >= 10",
                        setupCode = "prices = [10, 15, 25]",
                        expectedOutput = "0"
                    ),
                    CodeTestCase(
                        id = "m2_l5_t3",
                        description = "Counts all 4 bargains in [1, 2, 5, 9]",
                        setupCode = "prices = [1, 2, 5, 9]",
                        expectedOutput = "4"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l5",
                    topicTag = "Loop Patterns",
                    prompt = "Where should you put count = 0 when counting matching items in a list?",
                    options = listOf(
                        "Inside the for loop so it resets each time",
                        "BEFORE the for loop starts",
                        "After the for loop finishes",
                        "Inside the if block"
                    ),
                    correctIndex = 1,
                    explanation = "If you put count = 0 inside the loop, it would wipe your count back to 0 on every single item!"
                )
            ),
            Lesson(
                id = "m2_l6",
                moduleId = "mod_2",
                orderIndex = 6,
                title = "Keep Going Until Done (while Loops)",
                topicTag = "While Loops",
                durationMinutes = 6,
                xpReward = 70,
                analogyTitle = "Filling a Water Bottle Until Full",
                analogyStory = "Sometimes you don't know ahead of time how many pours it takes to fill a bottle—you just think: 'WHILE the water level is under 1000ml, pour another cup!' In a while loop, always make sure something changes inside so the loop eventually stops.",
                problemTitle = "Rocket Countdown Timer",
                problemDescription = "Read a starting countdown number N from input() (for example, 3).\nUse a while loop to print each number down to 1 (one per line), and after the loop ends, print Liftoff!",
                exampleInput = "3",
                exampleOutput = "3\n2\n1\nLiftoff!",
                conceptTakeaway = "A while loop repeats as long as its condition is True. Always update your counter (n = n - 1) inside!",
                logicSteps = listOf(
                    LogicStep("s1", "Read the starting number n from input()", "n = int(input())"),
                    LogicStep("s2", "Repeat WHILE n is greater than 0", "while n > 0:"),
                    LogicStep("s3", "Inside the loop: print n, then subtract 1 from n", "print(n) and n -= 1"),
                    LogicStep("s4", "After the loop finishes, print 'Liftoff!'", "print(\"Liftoff!\")")
                ),
                starterCode = "n = int(input())\n# Countdown to 1 using a while loop, then print Liftoff!\n",
                solutionCode = "n = int(input())\nwhile n > 0:\n    print(n)\n    n = n - 1\nprint(\"Liftoff!\")",
                hints = ProgressiveHints(
                    logicNudge = "Print n first, then decrease n by 1 so the countdown actually moves toward 0.",
                    structureHint = "while n > 0:\n    print(n)\n    n -= 1\nprint(\"Liftoff!\")",
                    lineByLineWalkthrough = "Line 1: n = int(input())\nLine 2: while n > 0:\nLine 3:     print(n)\nLine 4:     n = n - 1\nLine 5: print(\"Liftoff!\")"
                ),
                testCases = listOf(
                    CodeTestCase("m2_l6_t1", "Countdown from 3", listOf("3"), "3\n2\n1\nLiftoff!"),
                    CodeTestCase("m2_l6_t2", "Countdown from 1", listOf("1"), "1\nLiftoff!")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m2_l6",
                    topicTag = "While Loops",
                    prompt = "What goes wrong in this code?\nn = 5\nwhile n > 0:\n    print(n)",
                    options = listOf(
                        "It prints 5, 4, 3, 2, 1",
                        "It causes an infinite loop because n never decreases",
                        "It causes a SyntaxError",
                        "It prints nothing"
                    ),
                    correctIndex = 1,
                    explanation = "Since n stays 5 forever, n > 0 is always True! Always update the variable inside a while loop."
                )
            )
        ),
        bossTest = BossTest(
            moduleId = "mod_2",
            title = "Module 2 Boss Challenge",
            subtitle = "Score 80%+ (at least 5 of 6) to master Subject 1 and unlock Python Core & OOP!",
            passPercent = 80,
            xpReward = 175,
            mcqs = listOf(
                LogicMcq(
                    id = "b2_mcq1",
                    topicTag = "If / Else",
                    prompt = "What prints when x = 10?",
                    codeSnippet = "if x > 10:\n    print('Big')\nelif x == 10:\n    print('Exact')\nelse:\n    print('Small')",
                    options = listOf("Big", "Exact", "Small", "Nothing"),
                    correctIndex = 1,
                    explanation = "10 > 10 is False, so Python checks elif x == 10, which is True and prints 'Exact'."
                ),
                LogicMcq(
                    id = "b2_mcq2",
                    topicTag = "For Loops",
                    prompt = "How many times does 'Hi' print?",
                    codeSnippet = "for i in range(3):\n    print('Hi')",
                    options = listOf("2 times", "3 times", "4 times", "0 times"),
                    correctIndex = 1,
                    explanation = "range(3) gives 0, 1, 2—exactly 3 rounds!"
                ),
                LogicMcq(
                    id = "b2_mcq3",
                    topicTag = "Boolean Logic",
                    prompt = "Which expression checks if a number n is EVEN?",
                    options = listOf("n // 2 == 0", "n % 2 == 0", "n / 2 == 1", "n % 2 == 1"),
                    correctIndex = 1,
                    explanation = "An even number splits evenly by 2 with 0 leftover remainder: n % 2 == 0!"
                )
            ),
            miniProblems = listOf(
                BossMiniProblem(
                    id = "b2_p1",
                    title = "Even or Odd Checker",
                    topicTag = "If / Else",
                    scenario = "Read a whole number n from input(). Print Even if it divides evenly by 2 (n % 2 == 0), otherwise print Odd.",
                    exampleInput = "8",
                    exampleOutput = "Even",
                    starterCode = "n = int(input())\n# Print Even or Odd\n",
                    solutionCode = "n = int(input())\nif n % 2 == 0:\n    print(\"Even\")\nelse:\n    print(\"Odd\")",
                    hint = "Use if n % 2 == 0: to test for even numbers.",
                    testCases = listOf(
                        CodeTestCase("b2_p1_t1", "8 -> Even", listOf("8"), "Even"),
                        CodeTestCase("b2_p1_t2", "7 -> Odd", listOf("7"), "Odd")
                    )
                ),
                BossMiniProblem(
                    id = "b2_p2",
                    title = "Sum of Even Numbers",
                    topicTag = "For Loops",
                    scenario = "Read a whole number N from input(). Add up ONLY the even numbers from 1 to N (inclusive) and print the total.",
                    exampleInput = "6",
                    exampleOutput = "12",
                    starterCode = "n = int(input())\ntotal = 0\n# Loop 1 to n, add even numbers to total\n",
                    solutionCode = "n = int(input())\ntotal = 0\nfor i in range(1, n + 1):\n    if i % 2 == 0:\n        total += i\nprint(total)",
                    hint = "Loop for i in range(1, n + 1): and inside check if i % 2 == 0: total += i.",
                    testCases = listOf(
                        CodeTestCase("b2_p2_t1", "1..6 evens (2+4+6) -> 12", listOf("6"), "12"),
                        CodeTestCase("b2_p2_t2", "1..5 evens (2+4) -> 6", listOf("5"), "6")
                    )
                ),
                BossMiniProblem(
                    id = "b2_p3",
                    title = "Find the Biggest Score",
                    topicTag = "Loop Patterns",
                    scenario = "A list called scores is provided (e.g., [14, 29, 8, 41, 19]). Find the largest number using a loop (or max) and print it.",
                    exampleInput = "(scores = [14, 29, 8, 41, 19])",
                    exampleOutput = "41",
                    starterCode = "# 'scores' list is already provided\nbiggest = scores[0]\n# Loop through scores to find the largest\n",
                    solutionCode = "biggest = scores[0]\nfor s in scores:\n    if s > biggest:\n        biggest = s\nprint(biggest)",
                    hint = "Start with biggest = scores[0], loop for s in scores:, and whenever s > biggest, update biggest = s.",
                    testCases = listOf(
                        CodeTestCase("b2_p3_t1", "Max of [14, 29, 8, 41, 19] -> 41", setupCode = "scores = [14, 29, 8, 41, 19]", expectedOutput = "41"),
                        CodeTestCase("b2_p3_t2", "Max of [5, 2, 9] -> 9", setupCode = "scores = [5, 2, 9]", expectedOutput = "9")
                    )
                )
            )
        )
    )
}
