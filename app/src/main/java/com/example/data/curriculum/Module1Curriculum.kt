package com.example.data.curriculum

import com.example.engine.CodeTestCase

object Module1Curriculum {

    val module = LearningModule(
        id = "mod_1",
        subjectId = "subj_1",
        number = 1,
        title = "Breaking Down Problems, Variables & I/O",
        subtitle = "Think in simple steps, store data in labeled boxes, and talk to users.",
        realWorldHook = "Think of code like a clear kitchen recipe using labeled storage boxes.",
        isFullyPopulated = true,
        lessons = listOf(
            Lesson(
                id = "m1_l1",
                moduleId = "mod_1",
                orderIndex = 1,
                title = "Step-by-Step Recipes & print()",
                topicTag = "Output & Steps",
                durationMinutes = 4,
                xpReward = 50,
                analogyTitle = "Code Is Just a Recipe Card",
                analogyStory = "A computer is like a super-fast kitchen helper who follows instructions in exact order from top to bottom. If you write Step 1 then Step 2, Python runs Step 1 first and Step 2 right after. To show a message on screen, we use the print() command—like shouting an order out to the counter.",
                problemTitle = "Coffee Shop Welcome Sign",
                problemDescription = "You are setting up a digital sign for a small coffee shop. Make Python display two lines on screen:\nLine 1: Welcome to Bean Barn\nLine 2: Fresh coffee is ready!",
                exampleInput = "(No input needed)",
                exampleOutput = "Welcome to Bean Barn\nFresh coffee is ready!",
                conceptTakeaway = "Put words inside quotes inside print(\"...\"). Each print() starts a new line.",
                logicSteps = listOf(
                    LogicStep("s1", "Show the greeting 'Welcome to Bean Barn' on the first line", "First print()"),
                    LogicStep("s2", "Show 'Fresh coffee is ready!' on the second line", "Second print()")
                ),
                starterCode = "# Step 1: Print the welcome line\n\n# Step 2: Print the coffee line\n",
                solutionCode = "print(\"Welcome to Bean Barn\")\nprint(\"Fresh coffee is ready!\")",
                hints = ProgressiveHints(
                    logicNudge = "You need two separate display actions—one for each line of the sign.",
                    structureHint = "Use print(\"...\") twice, one under the other, matching the exact capital letters.",
                    lineByLineWalkthrough = "Line 1: print(\"Welcome to Bean Barn\")\nLine 2: print(\"Fresh coffee is ready!\")"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l1_t1",
                        description = "Prints both welcome lines in exact order",
                        expectedOutput = "Welcome to Bean Barn\nFresh coffee is ready!"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l1",
                    topicTag = "Output & Steps",
                    prompt = "What happens if you forget quotes around plain words inside print(Hello)?",
                    options = listOf(
                        "Python prints Hello normally",
                        "Python shows a NameError because it looks for a box named Hello",
                        "Python prints nothing",
                        "Python waits for user input"
                    ),
                    correctIndex = 1,
                    explanation = "Without quotes, Python thinks Hello is a variable name (a storage box) instead of plain text."
                )
            ),
            Lesson(
                id = "m1_l2",
                moduleId = "mod_1",
                orderIndex = 2,
                title = "Labeled Storage Boxes (Variables)",
                topicTag = "Variables",
                durationMinutes = 5,
                xpReward = 50,
                analogyTitle = "Variables = Moving Boxes With Sticky Labels",
                analogyStory = "Imagine packing for a trip. Instead of remembering what's inside every box, you stick a label like 'snacks' or 'score' on the outside. In Python, writing score = 10 creates a box labeled score and puts 10 inside. Later, you can swap what's inside the same box!",
                problemTitle = "Game Scoreboard Update",
                problemDescription = "A player starts a game with a score of 100. Then they find a treasure chest worth 50 more points. Store the starting score in a variable called score, add 50 to it, and print the final score.",
                exampleInput = "(No input needed)",
                exampleOutput = "150",
                conceptTakeaway = "Use variable = value to store data. Update it with score = score + 50 (or score += 50).",
                logicSteps = listOf(
                    LogicStep("s1", "Create a labeled box called 'score' and put 100 inside", "score = 100"),
                    LogicStep("s2", "Add 50 to what is inside the 'score' box and save it back", "score = score + 50"),
                    LogicStep("s3", "Show the final number inside 'score' on screen", "print(score)")
                ),
                starterCode = "# Create the score box and update it\nscore = 100\n",
                solutionCode = "score = 100\nscore = score + 50\nprint(score)",
                hints = ProgressiveHints(
                    logicNudge = "First start with 100 in score, then increase score by 50 before displaying it.",
                    structureHint = "Line 1: score = 100\nLine 2: score = score + 50\nLine 3: print(score)",
                    lineByLineWalkthrough = "1. score = 100 puts 100 in the box.\n2. score = score + 50 replaces 100 with 150.\n3. print(score) displays 150."
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l2_t1",
                        description = "Prints the updated score of 150",
                        expectedOutput = "150"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l2",
                    topicTag = "Variables",
                    prompt = "What will this code print?",
                    codeSnippet = "apples = 4\napples = apples + 3\nprint(apples)",
                    options = listOf("4", "3", "7", "43"),
                    correctIndex = 2,
                    explanation = "The box 'apples' starts with 4, then gets replaced by 4 + 3, which is 7."
                )
            ),
            Lesson(
                id = "m1_l3",
                moduleId = "mod_1",
                orderIndex = 3,
                title = "Everyday Math & Checkout Totals",
                topicTag = "Math Operators",
                durationMinutes = 5,
                xpReward = 50,
                analogyTitle = "Python Is a Pocket Calculator on Steroids",
                analogyStory = "At a grocery store, the register multiplies price by quantity, adds items up, and subtracts discounts. Python uses + (add), - (subtract), * (multiply), / (divide), // (whole-number divide), and % (leftover remainder, like leftover pizza slices!).",
                problemTitle = "Pizza Party Leftovers",
                problemDescription = "You bought 23 slices of pizza for 5 friends. Every friend gets the exact same number of whole slices, and the leftover slices go in the fridge.\nPrint two lines:\nLine 1: How many slices each friend gets (using //)\nLine 2: How many leftover slices remain (using %)",
                exampleInput = "(slices = 23, friends = 5)",
                exampleOutput = "4\n3",
                conceptTakeaway = "23 // 5 gives 4 (whole groups). 23 % 5 gives 3 (the leftover remainder).",
                logicSteps = listOf(
                    LogicStep("s1", "Store 23 in a 'slices' box and 5 in a 'friends' box", "Setup boxes"),
                    LogicStep("s2", "Find whole slices per friend using whole division (//)", "slices // friends"),
                    LogicStep("s3", "Find leftover slices using remainder (%)", "slices % friends"),
                    LogicStep("s4", "Print slices per friend first, then leftover slices", "Two print() calls")
                ),
                starterCode = "slices = 23\nfriends = 5\n# Calculate and print per_friend and leftovers\n",
                solutionCode = "slices = 23\nfriends = 5\nper_friend = slices // friends\nleftovers = slices % friends\nprint(per_friend)\nprint(leftovers)",
                hints = ProgressiveHints(
                    logicNudge = "Normal division 23 / 5 gives 4.6, which has decimals. Use // for whole slices and % for what's left over.",
                    structureHint = "per_friend = slices // friends\nleftovers = slices % friends\nThen print both!",
                    lineByLineWalkthrough = "Line 3: per_friend = slices // friends\nLine 4: leftovers = slices % friends\nLine 5: print(per_friend)\nLine 6: print(leftovers)"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l3_t1",
                        description = "Prints 4 slices per friend and 3 leftovers",
                        expectedOutput = "4\n3"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l3",
                    topicTag = "Math Operators",
                    prompt = "If you share 14 cookies equally among 4 kids, what does 14 % 4 give you?",
                    options = listOf("3 (cookies per kid)", "3.5", "2 (leftover cookies)", "10"),
                    correctIndex = 2,
                    explanation = "4 goes into 14 three times (12 cookies), leaving 2 cookies left over. % always gives the remainder!"
                )
            ),
            Lesson(
                id = "m1_l4",
                moduleId = "mod_1",
                orderIndex = 4,
                title = "Talking to Users with input()",
                topicTag = "Input & Strings",
                durationMinutes = 5,
                xpReward = 55,
                analogyTitle = "Barista Writing Your Name on a Cup",
                analogyStory = "When you walk into a cafe, the barista asks 'What is your name?', waits for you to answer, writes it on a cup, and calls out 'Hello, Maya!'. In Python, name = input() waits for the user to type something and puts their answer into the 'name' box.",
                problemTitle = "Friendly Name Tag Printer",
                problemDescription = "Read a person's name using input() and print a welcome badge message:\nHello, <name>!\nFor example, if the user enters Maya, print: Hello, Maya!",
                exampleInput = "Maya",
                exampleOutput = "Hello, Maya!",
                conceptTakeaway = "input() reads a line of text. Use an f-string like f\"Hello, {name}!\" to slot variables neatly into text.",
                logicSteps = listOf(
                    LogicStep("s1", "Ask for the user's name and save it in a 'name' box", "name = input()"),
                    LogicStep("s2", "Build the greeting by putting 'Hello, ', the name, and '!' together", "f\"Hello, {name}!\""),
                    LogicStep("s3", "Print the greeting message on screen", "print(...)")
                ),
                starterCode = "# Read the user's name and print: Hello, <name>!\nname = input()\n",
                solutionCode = "name = input()\nprint(f\"Hello, {name}!\")",
                hints = ProgressiveHints(
                    logicNudge = "Store input() in name, then combine 'Hello, ' + name + '!' (or use an f-string).",
                    structureHint = "Use print(f\"Hello, {name}!\") — notice the letter f right before the opening quote!",
                    lineByLineWalkthrough = "Line 1: name = input()\nLine 2: print(f\"Hello, {name}!\")"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l4_t1",
                        description = "Greets Maya properly",
                        stdinLines = listOf("Maya"),
                        expectedOutput = "Hello, Maya!"
                    ),
                    CodeTestCase(
                        id = "m1_l4_t2",
                        description = "Greets Carlos properly",
                        stdinLines = listOf("Carlos"),
                        expectedOutput = "Hello, Carlos!"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l4",
                    topicTag = "Input & Strings",
                    prompt = "What kind of data does input() ALWAYS return in Python, even if the user types 25?",
                    options = listOf("A whole number (int)", "Plain text (str)", "A decimal (float)", "A True/False value"),
                    correctIndex = 1,
                    explanation = "input() always hands back plain text (str). To do math with it, wrap it in int(input())."
                )
            ),
            Lesson(
                id = "m1_l5",
                moduleId = "mod_1",
                orderIndex = 5,
                title = "Text vs Numbers (Type Conversion)",
                topicTag = "Types & Casting",
                durationMinutes = 5,
                xpReward = 55,
                analogyTitle = "A Sticker Saying '5' vs 5 Real Apples",
                analogyStory = "If someone writes \"5\" on a sticky note and \"3\" on another sticky note, taping them side-by-side gives \"53\", not 8! Because input() always gives text, you must unwrap it into a real number using int() before doing math.",
                problemTitle = "Double Your Savings",
                problemDescription = "Read a number from input() representing how many dollars a student saved this month. Convert it to a whole number with int(), multiply it by 2 (a parent matching bonus!), and print:\nTotal: <result>",
                exampleInput = "35",
                exampleOutput = "Total: 70",
                conceptTakeaway = "Wrap input() inside int(input()) whenever you want to do math with what the user typed.",
                logicSteps = listOf(
                    LogicStep("s1", "Read the user's text input and turn it into a whole number using int()", "savings = int(input())"),
                    LogicStep("s2", "Multiply the number by 2 to get the doubled total", "total = savings * 2"),
                    LogicStep("s3", "Print 'Total: ' followed by the final number", "print(f\"Total: {total}\")")
                ),
                starterCode = "# Read savings as a whole number, double it, and print Total: <result>\n",
                solutionCode = "savings = int(input())\ntotal = savings * 2\nprint(f\"Total: {total}\")",
                hints = ProgressiveHints(
                    logicNudge = "If you multiply text by 2, \"35\" * 2 becomes \"3535\"! Turn it into an int first.",
                    structureHint = "savings = int(input())\ntotal = savings * 2\nprint(f\"Total: {total}\")",
                    lineByLineWalkthrough = "Line 1: savings = int(input())\nLine 2: total = savings * 2\nLine 3: print(f\"Total: {total}\")"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l5_t1",
                        description = "Doubles 35 to Total: 70",
                        stdinLines = listOf("35"),
                        expectedOutput = "Total: 70"
                    ),
                    CodeTestCase(
                        id = "m1_l5_t2",
                        description = "Doubles 120 to Total: 240",
                        stdinLines = listOf("120"),
                        expectedOutput = "Total: 240"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l5",
                    topicTag = "Types & Casting",
                    prompt = "What does \"4\" + \"2\" evaluate to in Python?",
                    options = listOf("6", "\"42\"", "TypeError", "8"),
                    correctIndex = 1,
                    explanation = "Adding two text strings glues them together side by side, giving \"42\"!"
                )
            ),
            Lesson(
                id = "m1_l6",
                moduleId = "mod_1",
                orderIndex = 6,
                title = "Mini-Project: Cafe Bill Splitter",
                topicTag = "Problem Breakdown",
                durationMinutes = 6,
                xpReward = 70,
                analogyTitle = "Splitting a Diner Tab With Friends",
                analogyStory = "After dinner with friends, you take the meal price, add the tip, and divide evenly by the number of friends. Breaking a big real-world task into 3 tiny steps makes coding feel effortless!",
                problemTitle = "Even Bill Splitter",
                problemDescription = "Read three whole numbers from input() (one per line):\n1. bill (meal cost)\n2. tip (tip amount)\n3. friends (number of people)\nCalculate the total cost (bill + tip), divide it evenly among friends using whole division //, and print:\nEach pays: <share>",
                exampleInput = "80\n16\n4",
                exampleOutput = "Each pays: 24",
                conceptTakeaway = "Big problems are just tiny steps stacked together: Read inputs -> Compute intermediate box -> Print answer.",
                logicSteps = listOf(
                    LogicStep("s1", "Read bill, tip, and friends as whole numbers using int(input())", "3 input boxes"),
                    LogicStep("s2", "Add bill and tip together into a 'total' box", "total = bill + tip"),
                    LogicStep("s3", "Divide total by friends using // to get each person's share", "share = total // friends"),
                    LogicStep("s4", "Print 'Each pays: ' followed by share", "print(f\"Each pays: {share}\")")
                ),
                starterCode = "# Read bill, tip, and friends (one per line)\nbill = int(input())\ntip = int(input())\nfriends = int(input())\n\n# Compute total and share, then print Each pays: <share>\n",
                solutionCode = "bill = int(input())\ntip = int(input())\nfriends = int(input())\ntotal = bill + tip\nshare = total // friends\nprint(f\"Each pays: {share}\")",
                hints = ProgressiveHints(
                    logicNudge = "Add bill and tip first BEFORE dividing by friends.",
                    structureHint = "total = bill + tip\nshare = total // friends\nprint(f\"Each pays: {share}\")",
                    lineByLineWalkthrough = "1. bill = int(input())\n2. tip = int(input())\n3. friends = int(input())\n4. total = bill + tip\n5. share = total // friends\n6. print(f\"Each pays: {share}\")"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m1_l6_t1",
                        description = "Splits $80 bill + $16 tip among 4 friends",
                        stdinLines = listOf("80", "16", "4"),
                        expectedOutput = "Each pays: 24"
                    ),
                    CodeTestCase(
                        id = "m1_l6_t2",
                        description = "Splits $100 bill + $20 tip among 3 friends",
                        stdinLines = listOf("100", "20", "3"),
                        expectedOutput = "Each pays: 40"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m1_l6",
                    topicTag = "Problem Breakdown",
                    prompt = "What is the best first step when facing a new coding problem?",
                    options = listOf(
                        "Start typing random Python keywords right away",
                        "Write out the plain-English steps from input to output before coding",
                        "Memorize solutions from the internet",
                        "Skip testing with examples"
                    ),
                    correctIndex = 1,
                    explanation = "Breaking the problem into plain-English steps first removes panic and makes translating to Python simple!"
                )
            )
        ),
        bossTest = BossTest(
            moduleId = "mod_1",
            title = "Module 1 Boss Challenge",
            subtitle = "Score 80%+ (at least 5 of 6) to unlock Module 2: Decisions & Loops!",
            passPercent = 80,
            xpReward = 150,
            mcqs = listOf(
                LogicMcq(
                    id = "b1_mcq1",
                    topicTag = "Variables",
                    prompt = "What does this short program print?",
                    codeSnippet = "x = 5\ny = x * 2\nx = 1\nprint(y)",
                    options = listOf("2", "10", "5", "1"),
                    correctIndex = 1,
                    explanation = "y saved the number 10 when x was 5. Changing x later does NOT change what is already inside box y!"
                ),
                LogicMcq(
                    id = "b1_mcq2",
                    topicTag = "Math Operators",
                    prompt = "You have 17 minutes of video and want full 5-minute clips. Which expression gives the leftover minutes?",
                    options = listOf("17 / 5", "17 // 5", "17 % 5", "17 - 5"),
                    correctIndex = 2,
                    explanation = "17 % 5 gives the remainder: 2 leftover minutes."
                ),
                LogicMcq(
                    id = "b1_mcq3",
                    topicTag = "Types & Casting",
                    prompt = "Why does print(\"Age: \" + 16) cause a TypeError?",
                    options = listOf(
                        "16 is too big",
                        "You can't add plain text (str) directly to a number (int) with +",
                        "print() cannot show numbers",
                        "Missing a colon at the end"
                    ),
                    correctIndex = 1,
                    explanation = "Python won't mix str and int with +. Use str(16) or f\"Age: {16}\" instead."
                )
            ),
            miniProblems = listOf(
                BossMiniProblem(
                    id = "b1_p1",
                    title = "Minutes to Hours & Leftovers",
                    topicTag = "Math Operators",
                    scenario = "Read a total number of minutes (whole number) from input(). Print how many full hours that is on line 1, and how many leftover minutes on line 2.",
                    exampleInput = "135",
                    exampleOutput = "2\n15",
                    starterCode = "minutes = int(input())\n# Print full hours, then leftover minutes\n",
                    solutionCode = "minutes = int(input())\nprint(minutes // 60)\nprint(minutes % 60)",
                    hint = "There are 60 minutes in an hour. Use // 60 for full hours and % 60 for leftover minutes.",
                    testCases = listOf(
                        CodeTestCase("b1_p1_t1", "135 mins -> 2 hours, 15 mins", listOf("135"), "2\n15"),
                        CodeTestCase("b1_p1_t2", "60 mins -> 1 hour, 0 mins", listOf("60"), "1\n0")
                    )
                ),
                BossMiniProblem(
                    id = "b1_p2",
                    title = "Custom Badge Greeting",
                    topicTag = "Input & Strings",
                    scenario = "Read two lines: a person's first name and their favorite color. Print:\n<name> loves <color>!",
                    exampleInput = "Sam\nblue",
                    exampleOutput = "Sam loves blue!",
                    starterCode = "name = input()\ncolor = input()\n# Print <name> loves <color>!\n",
                    solutionCode = "name = input()\ncolor = input()\nprint(f\"{name} loves {color}!\")",
                    hint = "Use an f-string: print(f\"{name} loves {color}!\")",
                    testCases = listOf(
                        CodeTestCase("b1_p2_t1", "Sam & blue", listOf("Sam", "blue"), "Sam loves blue!"),
                        CodeTestCase("b1_p2_t2", "Ava & green", listOf("Ava", "green"), "Ava loves green!")
                    )
                ),
                BossMiniProblem(
                    id = "b1_p3",
                    title = "Rectangle Fence Perimeter",
                    topicTag = "Problem Breakdown",
                    scenario = "Read the length and width of a backyard garden (two whole numbers). Print the total fence length around all 4 sides: 2 * (length + width).",
                    exampleInput = "10\n4",
                    exampleOutput = "28",
                    starterCode = "length = int(input())\nwidth = int(input())\n# Calculate and print perimeter\n",
                    solutionCode = "length = int(input())\nwidth = int(input())\nperimeter = 2 * (length + width)\nprint(perimeter)",
                    hint = "Add length and width inside parentheses, multiply by 2, and print it.",
                    testCases = listOf(
                        CodeTestCase("b1_p3_t1", "10x4 garden -> 28", listOf("10", "4"), "28"),
                        CodeTestCase("b1_p3_t2", "7x3 garden -> 20", listOf("7", "3"), "20")
                    )
                )
            )
        )
    )
}
