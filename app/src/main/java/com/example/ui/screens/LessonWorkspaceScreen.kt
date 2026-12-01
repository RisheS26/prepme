package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.Lesson
import com.example.data.curriculum.LogicStep
import com.example.engine.ExecutionResult
import com.example.engine.MistakeExplanation
import com.example.engine.PythonInterpreter
import com.example.engine.TestSuiteResult
import com.example.engine.TraceFrame
import com.example.ui.components.CodeTraceVisualizerCard
import com.example.ui.components.ConsoleOutputCard
import com.example.ui.components.MistakeExplainerCard
import com.example.ui.components.PythonCodeEditorCard
import com.example.ui.components.TactileButton
import com.example.ui.components.TestSuiteResultCard
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors

@Composable
fun LessonWorkspaceScreen(
    lesson: Lesson,
    savedCode: String,
    onBack: () -> Unit,
    onSaveDraft: (String) -> Unit,
    onLogMistake: (String, MistakeExplanation) -> Unit,
    onLessonCompleted: (code: String, hintsUsed: Int, wrongAttempts: Int, onXp: (Int) -> Unit) -> Unit,
    onOpenNextLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = {
        onSaveDraft(savedCode)
        onBack()
    })

    // 3 crisp tabs: 0 = Learn (Stage 1), 1 = Plan (Stage 2), 2 = Code (Stages 3-4)
    var currentStage by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var logicVerified by rememberSaveable(lesson.id) { mutableStateOf(lesson.logicSteps.isEmpty()) }
    var logicFeedback by remember(lesson.id) { mutableStateOf<String?>(null) }

    val shuffledSteps = remember(lesson.id) {
        val steps = lesson.logicSteps
        if (steps.size <= 1) steps else steps.reversed()
    }
    val selectedStepIds = remember(lesson.id) { mutableStateListOf<String>() }

    var code by rememberSaveable(lesson.id) {
        mutableStateOf(savedCode.ifBlank { lesson.starterCode })
    }
    var customStdin by rememberSaveable(lesson.id) {
        mutableStateOf(lesson.testCases.firstOrNull()?.stdinLines?.joinToString("\n").orEmpty())
    }
    var hintLevel by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable(lesson.id) { mutableIntStateOf(0) }

    var runResult by remember(lesson.id) { mutableStateOf<ExecutionResult?>(null) }
    var suiteResult by remember(lesson.id) { mutableStateOf<TestSuiteResult?>(null) }
    var traceFrames by remember(lesson.id) { mutableStateOf<List<TraceFrame>>(emptyList()) }
    var traceIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var earnedXp by rememberSaveable(lesson.id) { mutableStateOf<Int?>(null) }
    var showStepsCheatSheet by remember(lesson.id) { mutableStateOf(true) }

    val ext = LocalPyPathColors.current
    val stageProgress = when {
        earnedXp != null -> 1f
        currentStage == 0 -> 0.28f
        currentStage == 1 -> 0.56f
        else -> 0.85f
    }

    // Determine if a line in the editor should be highlighted (for Trace or Error)
    val errorLine = runResult?.error?.line ?: suiteResult?.primaryExplanation?.line
    val activeTraceLine = traceFrames.getOrNull(traceIndex)?.line
    val highlightedLine = activeTraceLine ?: errorLine
    val isErrorLineHighlight = activeTraceLine == null && errorLine != null

    fun executeQuickRun(withTrace: Boolean = false) {
        onSaveDraft(code)
        val stdinLines = if (customStdin.isBlank()) emptyList() else customStdin.lines()
        val setup = lesson.testCases.firstOrNull()?.setupCode.orEmpty()
        val setupLineCount = if (setup.isBlank()) 0 else setup.lines().size
        val fullCode = if (setup.isNotBlank()) "$setup\n$code" else code
        val result = PythonInterpreter(stdinLines = stdinLines, recordTrace = withTrace).execute(fullCode)
        runResult = result
        suiteResult = null
        if (withTrace) {
            traceFrames = result.traceFrames.map { f ->
                f.copy(line = (f.line - setupLineCount).coerceAtLeast(1))
            }
            traceIndex = 0
        } else {
            traceFrames = emptyList()
        }
        if (result.explanation != null) {
            wrongAttempts++
            onLogMistake(code, result.explanation)
        }
    }

    fun executeTests() {
        onSaveDraft(code)
        traceFrames = emptyList()
        val suite = PythonInterpreter.runTestSuite(code, lesson.testCases)
        suiteResult = suite
        runResult = null
        if (suite.allPassed) {
            onLessonCompleted(code, hintLevel, wrongAttempts) { xp ->
                earnedXp = xp
            }
        } else {
            wrongAttempts++
            suite.primaryExplanation?.let { exp ->
                onLogMistake(code, exp)
            }
        }
    }

    // Clean Victory Dialog (never crowds or pushes the code editor!)
    val xp = earnedXp
    if (xp != null) {
        AlertDialog(
            onDismissRequest = { earnedXp = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = ext.xpGold,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "All Tests Passed! +$xp XP",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "Awesome work on ${lesson.topicTag}! Your solution passed every check and is scheduled for spaced repetition.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TactileButton(
                    text = "Next Lesson",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = {
                        earnedXp = null
                        val next = CurriculumRepository.getNextLesson(lesson.id)
                        if (next != null && next.moduleId == lesson.moduleId) {
                            onOpenNextLesson(next.id)
                        } else {
                            onBack()
                        }
                    },
                    tag = "next_lesson_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { earnedXp = null }) {
                    Text("Keep Exploring", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Simple, spacious Lesson Top Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onSaveDraft(code)
                        onBack()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("lesson_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.topicTag,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = ext.xpGoldBg
                ) {
                    Text(
                        text = "+${lesson.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.xpGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { stageProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            // Clean 3-tab pill switcher — never truncates or blocks clicks
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CleanStageTab(
                        label = "1. Learn",
                        active = currentStage == 0,
                        onClick = { currentStage = 0 },
                        modifier = Modifier.weight(1f),
                        tag = "stage_tab_learn"
                    )
                    CleanStageTab(
                        label = "2. Plan",
                        active = currentStage == 1,
                        onClick = { currentStage = 1 },
                        modifier = Modifier.weight(1f),
                        tag = "stage_tab_plan"
                    )
                    CleanStageTab(
                        label = "3. Code",
                        active = currentStage == 2,
                        onClick = { currentStage = 2 },
                        modifier = Modifier.weight(1f),
                        tag = "stage_tab_code"
                    )
                }
            }
        }
        HorizontalDivider(color = ext.subtleDivider)

        // Adaptive Workspace: Split-Screen on Tablets/Landscape, Clean Single Scroll on Phones
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isSplitScreen = maxWidth >= 740.dp

            if (isSplitScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Stage1ProblemContent(lesson = lesson)
                        Stage2LogicBuilderContent(
                            lesson = lesson,
                            shuffledSteps = shuffledSteps,
                            selectedStepIds = selectedStepIds,
                            logicVerified = logicVerified,
                            logicFeedback = logicFeedback,
                            onTapStep = { stepId ->
                                logicFeedback = null
                                if (selectedStepIds.contains(stepId)) selectedStepIds.remove(stepId)
                                else selectedStepIds.add(stepId)
                            },
                            onResetSteps = {
                                selectedStepIds.clear()
                                logicFeedback = null
                            },
                            onVerifySteps = {
                                val expectedIds = lesson.logicSteps.map { it.id }
                                if (selectedStepIds.toList() == expectedIds) {
                                    logicVerified = true
                                    logicFeedback = "Spot on! Translate each step to Python on the right."
                                    currentStage = 2
                                } else {
                                    logicFeedback = "Not quite in order yet — think: input first, work in the middle, print last!"
                                }
                            }
                        )
                        ProgressiveHintsSection(
                            lesson = lesson,
                            hintLevel = hintLevel,
                            onRevealNextHint = { if (hintLevel < 3) hintLevel++ }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CodingAndVerifyPane(
                            lesson = lesson,
                            code = code,
                            onCodeChange = { code = it },
                            onResetCode = {
                                code = lesson.starterCode
                                traceFrames = emptyList()
                                runResult = null
                                suiteResult = null
                            },
                            highlightedLine = highlightedLine,
                            isErrorHighlight = isErrorLineHighlight,
                            customStdin = customStdin,
                            onStdinChange = { customStdin = it },
                            showCheatSheet = false,
                            onToggleCheatSheet = {},
                            onRunQuick = { executeQuickRun(withTrace = false) },
                            onRunTrace = { executeQuickRun(withTrace = true) },
                            onRunTests = ::executeTests,
                            runResult = runResult,
                            suiteResult = suiteResult,
                            traceFrames = traceFrames,
                            traceIndex = traceIndex,
                            onTraceIndexChange = { traceIndex = it }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    when (currentStage) {
                        0 -> {
                            Stage1ProblemContent(lesson = lesson)
                            TactileButton(
                                text = "Next: Build Logic Plan",
                                icon = Icons.Filled.Psychology,
                                onClick = { currentStage = 1 },
                                modifier = Modifier.fillMaxWidth(),
                                tag = "go_to_logic_builder_button"
                            )
                        }
                        1 -> {
                            Stage2LogicBuilderContent(
                                lesson = lesson,
                                shuffledSteps = shuffledSteps,
                                selectedStepIds = selectedStepIds,
                                logicVerified = logicVerified,
                                logicFeedback = logicFeedback,
                                onTapStep = { stepId ->
                                    logicFeedback = null
                                    if (selectedStepIds.contains(stepId)) selectedStepIds.remove(stepId)
                                    else selectedStepIds.add(stepId)
                                },
                                onResetSteps = {
                                    selectedStepIds.clear()
                                    logicFeedback = null
                                },
                                onVerifySteps = {
                                    val expectedIds = lesson.logicSteps.map { it.id }
                                    if (selectedStepIds.toList() == expectedIds) {
                                        logicVerified = true
                                        logicFeedback = "Great thinking! Now translate each step into Python."
                                    } else {
                                        logicFeedback = "Almost! Gather inputs first, do the work next, and show the result last."
                                    }
                                }
                            )
                            TactileButton(
                                text = if (logicVerified) "Next: Write Python Code" else "Skip to Code Editor",
                                icon = Icons.Filled.Code,
                                containerColor = if (logicVerified) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondary,
                                shadowColor = if (logicVerified) ext.emeraldShadow else ext.codeBorder,
                                onClick = { currentStage = 2 },
                                modifier = Modifier.fillMaxWidth(),
                                tag = "go_to_code_stage_button"
                            )
                        }
                        else -> {
                            CodingAndVerifyPane(
                                lesson = lesson,
                                code = code,
                                onCodeChange = { code = it },
                                onResetCode = {
                                    code = lesson.starterCode
                                    traceFrames = emptyList()
                                    runResult = null
                                    suiteResult = null
                                },
                                highlightedLine = highlightedLine,
                                isErrorHighlight = isErrorLineHighlight,
                                customStdin = customStdin,
                                onStdinChange = { customStdin = it },
                                showCheatSheet = showStepsCheatSheet,
                                onToggleCheatSheet = { showStepsCheatSheet = !showStepsCheatSheet },
                                onRunQuick = { executeQuickRun(withTrace = false) },
                                onRunTrace = { executeQuickRun(withTrace = true) },
                                onRunTests = ::executeTests,
                                runResult = runResult,
                                suiteResult = suiteResult,
                                traceFrames = traceFrames,
                                traceIndex = traceIndex,
                                onTraceIndexChange = { traceIndex = it }
                            )
                            ProgressiveHintsSection(
                                lesson = lesson,
                                hintLevel = hintLevel,
                                onRevealNextHint = { if (hintLevel < 3) hintLevel++ }
                            )
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun CleanStageTab(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (active) 2.dp else 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Stage1ProblemContent(lesson: Lesson) {
    // Soft Analogy Spotlight (no harsh borders)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Real-World Analogy",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Text(
                text = lesson.analogyTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Text(
                text = lesson.analogyStory,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }

    // Open, uncluttered Problem Reading Section
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "THE CHALLENGE",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = lesson.problemTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = lesson.problemDescription,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "INPUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lesson.exampleInput,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "OUTPUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lesson.exampleOutput,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Key Idea: ${lesson.conceptTakeaway}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun Stage2LogicBuilderContent(
    lesson: Lesson,
    shuffledSteps: List<LogicStep>,
    selectedStepIds: List<String>,
    logicVerified: Boolean,
    logicFeedback: String?,
    onTapStep: (String) -> Unit,
    onResetSteps: () -> Unit,
    onVerifySteps: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("logic_builder_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "THINK BEFORE CODING",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Tap the steps in order",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (selectedStepIds.isNotEmpty() && !logicVerified) {
                IconButton(onClick = onResetSteps) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Clear selected steps"
                    )
                }
            }
        }

        // User's ordered plan
        if (selectedStepIds.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "YOUR SOLUTION PLAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    selectedStepIds.forEachIndexed { idx, id ->
                        val step = lesson.logicSteps.firstOrNull { it.id == id }
                        if (step != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable(enabled = !logicVerified) { onTapStep(id) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = step.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        val remaining = shuffledSteps.filter { !selectedStepIds.contains(it.id) }
        if (remaining.isNotEmpty()) {
            Text(
                text = "Tap the next step below:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            remaining.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clickable { onTapStep(step.id) }
                        .testTag("logic_step_${step.id}")
                ) {
                    Text(
                        text = step.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        if (logicFeedback != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (logicVerified) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = logicFeedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (logicVerified) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (!logicVerified) {
            TactileButton(
                text = "Check My Logic Plan",
                icon = Icons.Filled.TaskAlt,
                enabled = selectedStepIds.size == lesson.logicSteps.size,
                onClick = onVerifySteps,
                modifier = Modifier.fillMaxWidth(),
                tag = "verify_logic_button"
            )
        }
    }
}

@Composable
private fun CodingAndVerifyPane(
    lesson: Lesson,
    code: String,
    onCodeChange: (String) -> Unit,
    onResetCode: () -> Unit,
    highlightedLine: Int?,
    isErrorHighlight: Boolean,
    customStdin: String,
    onStdinChange: (String) -> Unit,
    showCheatSheet: Boolean,
    onToggleCheatSheet: () -> Unit,
    onRunQuick: () -> Unit,
    onRunTrace: () -> Unit,
    onRunTests: () -> Unit,
    runResult: ExecutionResult?,
    suiteResult: TestSuiteResult?,
    traceFrames: List<TraceFrame>,
    traceIndex: Int,
    onTraceIndexChange: (Int) -> Unit
) {
    val ext = LocalPyPathColors.current

    if (lesson.logicSteps.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleCheatSheet)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (showCheatSheet) "YOUR STEPS (TAP TO HIDE)" else "Tap to peek at your logic steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                AnimatedVisibility(visible = showCheatSheet) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        lesson.logicSteps.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. ${step.text}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }

    PythonCodeEditorCard(
        code = code,
        onCodeChange = onCodeChange,
        onReset = onResetCode,
        highlightedLine = highlightedLine,
        isErrorHighlight = isErrorHighlight
    )

    if (lesson.testCases.any { it.stdinLines.isNotEmpty() }) {
        OutlinedTextField(
            value = customStdin,
            onValueChange = onStdinChange,
            label = { Text("Sample Input (one value per line)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stdin_input_field"),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
            shape = RoundedCornerShape(16.dp),
            maxLines = 3
        )
    }

    // Spacious, zero-overlap action controls
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TactileButton(
            text = "Check All Tests",
            icon = Icons.Filled.CheckCircle,
            containerColor = MaterialTheme.colorScheme.primary,
            shadowColor = ext.emeraldShadow,
            onClick = onRunTests,
            modifier = Modifier.fillMaxWidth(),
            tag = "run_tests_button"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onRunQuick,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("run_code_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Run", style = MaterialTheme.typography.labelLarge)
            }
            FilledTonalButton(
                onClick = onRunTrace,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("trace_code_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Step Trace", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    // Step-by-Step Interactive Variable Visualizer
    if (traceFrames.isNotEmpty()) {
        CodeTraceVisualizerCard(
            frames = traceFrames,
            currentFrameIndex = traceIndex,
            onFrameIndexChange = onTraceIndexChange
        )
    }

    runResult?.let { res ->
        if (traceFrames.isEmpty() || !res.isSuccess) {
            ConsoleOutputCard(
                output = res.output.ifBlank { res.error?.message.orEmpty() },
                isError = !res.isSuccess
            )
        }
        res.explanation?.let { exp ->
            MistakeExplainerCard(explanation = exp)
        }
    }

    suiteResult?.let { suite ->
        TestSuiteResultCard(suite = suite)
        suite.primaryExplanation?.let { exp ->
            MistakeExplainerCard(explanation = exp)
        }
    }
}

@Composable
private fun ProgressiveHintsSection(
    lesson: Lesson,
    hintLevel: Int,
    onRevealNextHint: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Smart Hints ($hintLevel/3)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (hintLevel < 3) {
                OutlinedButton(
                    onClick = onRevealNextHint,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("reveal_hint_button")
                ) {
                    val nextLabel = when (hintLevel) {
                        0 -> "Hint 1: Nudge"
                        1 -> "Hint 2: Structure"
                        else -> "Hint 3: Walkthrough"
                    }
                    Text(nextLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (hintLevel >= 1) {
            HintBubble("Hint 1 • Logic Nudge", lesson.hints.logicNudge, isCode = false)
        }
        if (hintLevel >= 2) {
            HintBubble("Hint 2 • Code Structure", lesson.hints.structureHint, isCode = true)
        }
        if (hintLevel >= 3) {
            HintBubble("Hint 3 • Walkthrough", lesson.hints.lineByLineWalkthrough, isCode = true)
        }
    }
}

@Composable
private fun HintBubble(title: String, body: String, isCode: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = if (isCode) MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily)
                else MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
