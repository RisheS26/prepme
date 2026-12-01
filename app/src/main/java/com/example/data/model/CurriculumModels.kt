package com.example.data.model

import com.example.engine.CodeTestCase

data class Subject(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val moduleIds: List<String>
)

data class ModuleItem(
    val id: String,
    val subjectId: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val analogyTagline: String,
    val isFullInteractive: Boolean,
    val prerequisiteModuleId: String? = null,
    val lessons: List<Lesson>,
    val bossTest: BossTest? = null
)

data class LogicStep(
    val id: String,
    val text: String
)

data class ProgressiveHints(
    val hint1LogicNudge: String,
    val hint2StructureHint: String,
    val hint3LineByLine: String
)

data class Lesson(
    val id: String,
    val moduleId: String,
    val orderIndex: Int,
    val title: String,
    val topicTag: String,
    val durationMinutes: Int = 5,
    val xpReward: Int = 50,
    val isScaffoldPreview: Boolean = false,
    // Stage 1: Real-World Problem & Analogy
    val analogyTitle: String,
    val analogyExplanation: String,
    val realWorldProblem: String,
    val exampleInput: String,
    val exampleOutput: String,
    // Stage 2: Step-by-Step Logic Builder (Plain English Pseudocode)
    val correctLogicOrder: List<LogicStep>,
    val logicBuilderTip: String,
    // Stage 3 & 4: Translate to Python + Run & Verify
    val starterCode: String,
    val solutionCode: String,
    val testCases: List<CodeTestCase>,
    val hints: ProgressiveHints,
    // Active recall MCQ for Weekend Revision & Spaced Repetition
    val reviewQuestion: LogicMcq? = null
)

data class LogicMcq(
    val id: String,
    val topicTag: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class BossCodeChallenge(
    val id: String,
    val title: String,
    val topicTag: String,
    val scenario: String,
    val exampleInput: String,
    val exampleOutput: String,
    val starterCode: String,
    val solutionCode: String,
    val testCases: List<CodeTestCase>,
    val hint: String
)

data class BossTest(
    val moduleId: String,
    val title: String,
    val subtitle: String,
    val passThresholdPercent: Int = 80,
    val xpReward: Int = 150,
    val mcqs: List<LogicMcq>,
    val codingChallenges: List<BossCodeChallenge>
)

data class SandboxTemplate(
    val id: String,
    val title: String,
    val tag: String,
    val code: String,
    val sampleInput: String = ""
)
