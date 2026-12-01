package com.example.data.curriculum

import com.example.engine.CodeTestCase

object FutureModulesCurriculum {

    val module3 = LearningModule(
        id = "mod_3",
        subjectId = "subj_2",
        number = 3,
        title = "Functions & Scope",
        subtitle = "Break big tasks into reusable small machines with clean inputs and outputs.",
        realWorldHook = "A function is like a toaster: drop bread in, get warm toast back every time.",
        isFullyPopulated = false,
        lessons = listOf(
            Lesson(
                id = "m3_l1",
                moduleId = "mod_3",
                orderIndex = 1,
                title = "Build Your First Mini-Machine (def)",
                topicTag = "Functions",
                durationMinutes = 5,
                xpReward = 60,
                isPlayable = true,
                analogyTitle = "A Toaster Is a Function",
                analogyStory = "You don't rebuild a toaster every morning—you just put bread in and press the lever! In Python, 'def' builds a reusable mini-machine once, and 'return' hands back the finished result.",
                problemTitle = "Double-Price Discount Machine",
                problemDescription = "Write a function called apply_discount(price) that subtracts 5 from price and returns the new price. Our test will call apply_discount(20) and apply_discount(50).",
                exampleInput = "apply_discount(20)",
                exampleOutput = "15",
                conceptTakeaway = "Define with def name(input): and hand back the answer with return.",
                logicSteps = listOf(
                    LogicStep("s1", "Define a function named apply_discount that takes 'price'", "def apply_discount(price):"),
                    LogicStep("s2", "Return price minus 5", "return price - 5")
                ),
                starterCode = "def apply_discount(price):\n    # Return price minus 5\n    pass\n",
                solutionCode = "def apply_discount(price):\n    return price - 5",
                hints = ProgressiveHints(
                    logicNudge = "Replace 'pass' with a return statement that subtracts 5 from price.",
                    structureHint = "def apply_discount(price):\n    return price - 5",
                    lineByLineWalkthrough = "Line 1: def apply_discount(price):\nLine 2:     return price - 5"
                ),
                testCases = listOf(
                    CodeTestCase("m3_l1_t1", "apply_discount(20) -> 15", validationCode = "print(apply_discount(20))", expectedOutput = "15"),
                    CodeTestCase("m3_l1_t2", "apply_discount(50) -> 45", validationCode = "print(apply_discount(50))", expectedOutput = "45")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m3_l1",
                    topicTag = "Functions",
                    prompt = "What is the difference between print() and return inside a function?",
                    options = listOf(
                        "They do the exact same thing",
                        "print() only displays text; return hands a value back so other code can use it",
                        "return stops the whole program",
                        "print() is faster than return"
                    ),
                    correctIndex = 1,
                    explanation = "return gives the answer back to whoever called the function so it can be saved or used in math."
                )
            ),
            scaffoldLesson("m3_l2", "mod_3", 2, "Multiple Inputs & Default Settings", "Functions", "Like a coffee machine that defaults to Medium unless you ask for Large."),
            scaffoldLesson("m3_l3", "mod_3", 3, "Local vs Global Boxes (Scope)", "Scope", "Tools inside a kitchen stay in that kitchen unless handed out."),
            scaffoldLesson("m3_l4", "mod_3", 4, "Calling Functions Inside Functions", "Functions", "A sandwich shop assembly line where each helper does one job."),
            scaffoldLesson("m3_l5", "mod_3", 5, "Mini-Project: Smart Calculator Helpers", "Functions", "Combine small clean helper functions into a toolkit.")
        ),
        bossTest = null
    )

    val module4 = LearningModule(
        id = "mod_4",
        subjectId = "subj_2",
        number = 4,
        title = "Object-Oriented Programming (OOP)",
        subtitle = "Design clean Classes, Objects, and Inheritance using Bank Accounts & Libraries.",
        realWorldHook = "A Class is a house blueprint; every Object is a real house built from it.",
        isFullyPopulated = false,
        lessons = listOf(
            Lesson(
                id = "m4_l1",
                moduleId = "mod_4",
                orderIndex = 1,
                title = "House Blueprints (Classes & Objects)",
                topicTag = "OOP Basics",
                durationMinutes = 6,
                xpReward = 70,
                isPlayable = true,
                analogyTitle = "Classes = House Blueprints",
                analogyStory = "An architect draws ONE house blueprint (a Class). From that single drawing, builders can construct 100 real houses (Objects), each with its own paint color and address!",
                problemTitle = "Simple Bank Account Blueprint",
                problemDescription = "Complete the BankAccount class so deposit(self, amount) adds amount to self.balance. Our test creates an account starting at 100, deposits 40, and prints the balance.",
                exampleInput = "acc = BankAccount(100); acc.deposit(40)",
                exampleOutput = "140",
                conceptTakeaway = "'self' simply means 'this specific object' (this specific bank account).",
                logicSteps = listOf(
                    LogicStep("s1", "Store the starting balance inside self.balance in __init__", "self.balance = balance"),
                    LogicStep("s2", "In deposit(), add amount onto self.balance", "self.balance += amount")
                ),
                starterCode = "class BankAccount:\n    def __init__(self, balance):\n        self.balance = balance\n\n    def deposit(self, amount):\n        # Add amount to self.balance\n        pass\n",
                solutionCode = "class BankAccount:\n    def __init__(self, balance):\n        self.balance = balance\n\n    def deposit(self, amount):\n        self.balance += amount",
                hints = ProgressiveHints(
                    logicNudge = "Inside deposit, update self.balance by adding amount.",
                    structureHint = "self.balance = self.balance + amount",
                    lineByLineWalkthrough = "Replace 'pass' with: self.balance += amount"
                ),
                testCases = listOf(
                    CodeTestCase(
                        id = "m4_l1_t1",
                        description = "Deposits 40 into $100 account -> 140",
                        validationCode = "acc = BankAccount(100)\nacc.deposit(40)\nprint(acc.balance)",
                        expectedOutput = "140"
                    )
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m4_l1",
                    topicTag = "OOP Basics",
                    prompt = "Using the blueprint analogy, what is a Class vs an Object?",
                    options = listOf(
                        "Class = blueprint, Object = real thing built from it",
                        "Object = blueprint, Class = real thing",
                        "They are identical",
                        "Classes only store numbers"
                    ),
                    correctIndex = 0,
                    explanation = "A Class defines the blueprint, while each Object is an individual instance created from that blueprint."
                )
            ),
            scaffoldLesson("m4_l2", "mod_4", 2, "Protecting Data (Withdrawals & Rules)", "OOP Basics", "An ATM won't let you withdraw more money than you have."),
            scaffoldLesson("m4_l3", "mod_4", 3, "Library Book Checkout System", "OOP Design", "Track books and borrowers cleanly as cooperating objects."),
            scaffoldLesson("m4_l4", "mod_4", 4, "Inheritance (Upgraded Blueprints)", "Inheritance", "A SavingsAccount copies BankAccount and adds interest!"),
            scaffoldLesson("m4_l5", "mod_4", 5, "Mini-Project: Mini Library Manager", "OOP Design", "Combine classes, methods, and lists into one system.")
        ),
        bossTest = null
    )

    val module5 = LearningModule(
        id = "mod_5",
        subjectId = "subj_3",
        number = 5,
        title = "Lists, Dictionaries, Stacks & Queues",
        subtitle = "Pick the right organizer for your data—visualized with everyday objects.",
        realWorldHook = "Dictionaries = a phone contact list; Stacks = a pile of plates; Queues = a coffee line.",
        isFullyPopulated = false,
        lessons = listOf(
            Lesson(
                id = "m5_l1",
                moduleId = "mod_5",
                orderIndex = 1,
                title = "Phone Contact Lists (Dictionaries / HashMaps)",
                topicTag = "HashMaps",
                durationMinutes = 6,
                xpReward = 70,
                isPlayable = true,
                analogyTitle = "HashMap = Your Phone's Contact List",
                analogyStory = "You don't scroll through 500 phone numbers to find Mom—you look up the name 'Mom' and instantly jump to her number! A Python Dictionary (HashMap) maps a unique Key ('Mom') directly to its Value ('555-0199').",
                problemTitle = "Fruit Stand Price Lookup",
                problemDescription = "A dictionary called prices is provided (e.g., {'apple': 2, 'mango': 5}). Read a fruit name from input(). Print its price if it's in prices, or print Not found using prices.get(fruit, 'Not found').",
                exampleInput = "mango",
                exampleOutput = "5",
                conceptTakeaway = "Use my_dict.get(key, default) for instant, crash-free lookups!",
                logicSteps = listOf(
                    LogicStep("s1", "Read the fruit name from input()", "fruit = input()"),
                    LogicStep("s2", "Look up fruit inside prices safely with .get(fruit, 'Not found')", "prices.get(fruit, 'Not found')"),
                    LogicStep("s3", "Print the result", "print(...)")
                ),
                starterCode = "# 'prices' dictionary is provided by the test\nfruit = input()\n# Look up fruit safely and print\n",
                solutionCode = "fruit = input()\nprint(prices.get(fruit, \"Not found\"))",
                hints = ProgressiveHints(
                    logicNudge = "Use prices.get(fruit, \"Not found\") so missing fruits don't cause a KeyError.",
                    structureHint = "print(prices.get(fruit, \"Not found\"))",
                    lineByLineWalkthrough = "Line 1: fruit = input()\nLine 2: print(prices.get(fruit, \"Not found\"))"
                ),
                testCases = listOf(
                    CodeTestCase("m5_l1_t1", "Finds mango -> 5", listOf("mango"), "5", setupCode = "prices = {'apple': 2, 'mango': 5}"),
                    CodeTestCase("m5_l1_t2", "Missing kiwi -> Not found", listOf("kiwi"), "Not found", setupCode = "prices = {'apple': 2, 'mango': 5}")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m5_l1",
                    topicTag = "HashMaps",
                    prompt = "Why are Dictionaries (HashMaps) awesome for looking up items by name?",
                    options = listOf(
                        "They jump straight to the key instantly instead of checking every item one by one",
                        "They only hold 10 items",
                        "They automatically sort everything A-Z",
                        "They never use memory"
                    ),
                    correctIndex = 0,
                    explanation = "HashMaps give instant key-to-value lookup, just like jumping straight to a name in your contacts!"
                )
            ),
            scaffoldLesson("m5_l2", "mod_5", 2, "Lists & Slicing Tricks", "Lists", "Cutting a neat slice out of a loaf of bread."),
            scaffoldLesson("m5_l3", "mod_5", 3, "Stacks (Pile of Plates — LIFO)", "Stacks", "The last plate you stack on top is the first one you pick up."),
            scaffoldLesson("m5_l4", "mod_5", 4, "Queues (Coffee Shop Line — FIFO)", "Queues", "First person in line gets served first!"),
            scaffoldLesson("m5_l5", "mod_5", 5, "Choosing the Right Structure", "Data Structures", "Match everyday scenarios to Lists, Dicts, Stacks, or Queues.")
        ),
        bossTest = null
    )

    val module6 = LearningModule(
        id = "mod_6",
        subjectId = "subj_3",
        number = 6,
        title = "How to Crack Easy Coding Problems",
        subtitle = "Pre-LeetCode Bridge: Frequency Counting, Two Pointers & Sliding Window—zero fear.",
        realWorldHook = "Every 'interview puzzle' is just one of 3 simple everyday patterns in disguise.",
        isFullyPopulated = false,
        lessons = listOf(
            Lesson(
                id = "m6_l1",
                moduleId = "mod_6",
                orderIndex = 1,
                title = "Pattern 1: Frequency Counting (Tally Sheet)",
                topicTag = "Frequency Count",
                durationMinutes = 6,
                xpReward = 80,
                isPlayable = true,
                analogyTitle = "Keeping a Classroom Vote Tally Sheet",
                analogyStory = "When counting votes for pizza vs tacos, you write each choice on a whiteboard and add 1 tally mark every time you hear it. In Python, a dictionary does this automatically: counts[item] = counts.get(item, 0) + 1!",
                problemTitle = "Most Popular Letter Counter",
                problemDescription = "Read a word from input() (like 'banana') and a target letter on line 2 (like 'a'). Build a frequency dictionary of all letters, then print how many times the target letter appears.",
                exampleInput = "banana\na",
                exampleOutput = "3",
                conceptTakeaway = "The universal tally pattern: counts[ch] = counts.get(ch, 0) + 1",
                logicSteps = listOf(
                    LogicStep("s1", "Read word and target letter, and start an empty dictionary counts = {}", "Setup"),
                    LogicStep("s2", "Loop through each letter in word and add 1 to its tally in counts", "counts[ch] = counts.get(ch, 0) + 1"),
                    LogicStep("s3", "Print counts.get(target, 0)", "Lookup answer")
                ),
                starterCode = "word = input()\ntarget = input()\ncounts = {}\n# Tally every letter in word, then print target's count\n",
                solutionCode = "word = input()\ntarget = input()\ncounts = {}\nfor ch in word:\n    counts[ch] = counts.get(ch, 0) + 1\nprint(counts.get(target, 0))",
                hints = ProgressiveHints(
                    logicNudge = "Loop through each character 'ch' in word and increment counts[ch] using counts.get(ch, 0) + 1.",
                    structureHint = "for ch in word:\n    counts[ch] = counts.get(ch, 0) + 1\nprint(counts.get(target, 0))",
                    lineByLineWalkthrough = "Line 4: for ch in word:\nLine 5:     counts[ch] = counts.get(ch, 0) + 1\nLine 6: print(counts.get(target, 0))"
                ),
                testCases = listOf(
                    CodeTestCase("m6_l1_t1", "Counts 'a' in banana -> 3", listOf("banana", "a"), "3"),
                    CodeTestCase("m6_l1_t2", "Counts 'z' in banana -> 0", listOf("banana", "z"), "0")
                ),
                reviewQuestion = LogicMcq(
                    id = "rev_m6_l1",
                    topicTag = "Frequency Count",
                    prompt = "What does counts.get(ch, 0) + 1 do when ch is seen for the VERY FIRST time?",
                    options = listOf(
                        "Crashes with KeyError",
                        "Returns 0 + 1 = 1 cleanly",
                        "Returns None",
                        "Deletes ch"
                    ),
                    correctIndex = 1,
                    explanation = ".get(ch, 0) safely supplies 0 when the key isn't there yet, so 0 + 1 starts its tally at 1!"
                )
            ),
            scaffoldLesson("m6_l2", "mod_6", 2, "Pattern 2: Two Pointers (Meeting in the Middle)", "Two Pointers", "Two friends starting at opposite ends of a word to check if it's a palindrome!"),
            scaffoldLesson("m6_l3", "mod_6", 3, "Two Pointers on Sorted Lists (Two Sum)", "Two Pointers", "Slide left pointer up if sum is too small, right pointer down if too big."),
            scaffoldLesson("m6_l4", "mod_6", 4, "Pattern 3: Sliding Window (Moving Frame)", "Sliding Window", "Slide a 3-day window across a week of temperatures without re-adding everything."),
            scaffoldLesson("m6_l5", "mod_6", 5, "Your Anti-Panic Problem Checklist", "Problem Solving", "Read -> Example -> Plain-English Steps -> Pattern -> Code -> Test!")
        ),
        bossTest = null
    )

    private fun scaffoldLesson(
        id: String,
        moduleId: String,
        order: Int,
        title: String,
        tag: String,
        analogyPreview: String
    ): Lesson = Lesson(
        id = id,
        moduleId = moduleId,
        orderIndex = order,
        title = title,
        topicTag = tag,
        durationMinutes = 5,
        xpReward = 60,
        isPlayable = false,
        analogyTitle = "Coming Up Next in Your Path",
        analogyStory = analogyPreview,
        problemTitle = title,
        problemDescription = analogyPreview,
        exampleInput = "",
        exampleOutput = "",
        conceptTakeaway = analogyPreview,
        logicSteps = emptyList(),
        starterCode = "",
        solutionCode = "",
        hints = ProgressiveHints("", "", ""),
        testCases = emptyList(),
        reviewQuestion = LogicMcq(
            id = "rev_$id",
            topicTag = tag,
            prompt = "Preview concept: $title",
            options = listOf("Got it!"),
            correctIndex = 0,
            explanation = analogyPreview
        )
    )
}
