package com.example.data.curriculum

import com.example.engine.CodeTestCase

data class Subject(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val moduleIds: List<String>
)

data class LogicStep(
    val id: String,
    val text: String,
    val codeHintLabel: String
)

data class ProgressiveHints(
    val logicNudge: String,       // Hint 1
    val structureHint: String,    // Hint 2
    val lineByLineWalkthrough: String // Hint 3
)

data class Lesson(
    val id: String,
    val moduleId: String,
    val orderIndex: Int,
    val title: String,
    val topicTag: String,
    val durationMinutes: Int = 5,
    val xpReward: Int = 50,
    val isPlayable: Boolean = true,
    // Stage 1: Real-World Problem & Analogy
    val analogyTitle: String,
    val analogyStory: String,
    val problemTitle: String,
    val problemDescription: String,
    val exampleInput: String,
    val exampleOutput: String,
    val conceptTakeaway: String,
    // Stage 2: Step-by-Step Logic Builder (correct order)
    val logicSteps: List<LogicStep>,
    // Stage 3 & 4: Code + Hints + Tests
    val starterCode: String,
    val solutionCode: String,
    val hints: ProgressiveHints,
    val testCases: List<CodeTestCase>,
    // Spaced Repetition MCQ for Weekend Revision
    val reviewQuestion: LogicMcq
)

data class LogicMcq(
    val id: String,
    val topicTag: String,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class BossMiniProblem(
    val id: String,
    val title: String,
    val topicTag: String,
    val scenario: String,
    val exampleInput: String,
    val exampleOutput: String,
    val starterCode: String,
    val solutionCode: String,
    val hint: String,
    val testCases: List<CodeTestCase>
)

data class BossTest(
    val moduleId: String,
    val title: String,
    val subtitle: String,
    val passPercent: Int = 80,
    val xpReward: Int = 150,
    val mcqs: List<LogicMcq>,
    val miniProblems: List<BossMiniProblem>
)

data class LearningModule(
    val id: String,
    val subjectId: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val realWorldHook: String,
    val isFullyPopulated: Boolean,
    val lessons: List<Lesson>,
    val bossTest: BossTest?
)
