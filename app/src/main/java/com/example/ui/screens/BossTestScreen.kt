package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.BossTest
import com.example.engine.MistakeExplanation
import com.example.engine.PythonInterpreter
import com.example.engine.TestSuiteResult
import com.example.ui.components.MistakeExplainerCard
import com.example.ui.components.PythonCodeEditorCard
import com.example.ui.components.TactileButton
import com.example.ui.components.TestSuiteResultCard
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors

@Composable
fun BossTestScreen(
    bossTest: BossTest,
    isUnlocked: Boolean,
    remainingLessonsCount: Int,
    nextIncompleteLessonId: String?,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onLogMistake: (topicTag: String, code: String, explanation: MistakeExplanation) -> Unit,
    onFinishBossTest: (scorePercent: Int, onDone: (Boolean) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val ext = LocalPyPathColors.current

    val totalQuestions = bossTest.mcqs.size + bossTest.miniProblems.size
    var stepIndex by remember { mutableIntStateOf(0) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var passedResult by remember { mutableStateOf(false) }

    val mcqAnswers = remember { mutableStateMapOf<Int, Int>() }
    val problemPassed = remember { mutableStateMapOf<Int, Boolean>() }
    val problemCodes = remember {
        mutableStateMapOf<Int, String>().apply {
            bossTest.miniProblems.forEachIndexed { idx, p -> put(idx, p.starterCode) }
        }
    }
    var lastSuite by remember(stepIndex) { mutableStateOf<TestSuiteResult?>(null) }
    var showHint by remember(stepIndex) { mutableStateOf(false) }

    fun computeScorePercent(): Int {
        val mcqCorrect = bossTest.mcqs.indices.count { i -> mcqAnswers[i] == bossTest.mcqs[i].correctIndex }
        val probCorrect = bossTest.miniProblems.indices.count { i -> problemPassed[i] == true }
        return if (totalQuestions == 0) 0 else ((mcqCorrect + probCorrect) * 100) / totalQuestions
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("boss_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bossTest.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Score ${bossTest.passPercent}%+ to unlock next module",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.bossAccent
                )
            }
        }
        HorizontalDivider(color = ext.subtleDivider)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (!started) {
                    Image(
                        painter = painterResource(id = R.drawable.img_boss_trophy),
                        contentDescription = stringResource(R.string.cd_boss_trophy),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Text(
                        text = bossTest.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = bossTest.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.bossContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "What's inside",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "• ${bossTest.mcqs.size} Logic Multiple-Choice Questions\n• ${bossTest.miniProblems.size} Mini Python Challenges\n• Pass with ${bossTest.passPercent}%+ to earn +${bossTest.xpReward} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isUnlocked) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Finish $remainingLessonsCount more lesson(s) in this module to unlock the Boss Test.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                        if (nextIncompleteLessonId != null) {
                            TactileButton(
                                text = "Jump to Next Lesson",
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = { onOpenLesson(nextIncompleteLessonId) },
                                modifier = Modifier.fillMaxWidth(),
                                tag = "boss_jump_next_lesson"
                            )
                        } else {
                            TactileButton(
                                text = "Back to Lessons",
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "boss_locked_back_button"
                            )
                        }
                    } else {
                        TactileButton(
                            text = "Start Boss Test",
                            icon = Icons.Filled.PlayArrow,
                            containerColor = ext.bossAccent,
                            shadowColor = ext.bossShadow,
                            onClick = { started = true },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "start_boss_test_button"
                        )
                    }
                } else if (finished) {
                    val finalScore = computeScorePercent()
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("boss_result_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = if (passedResult) ext.xpGold else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(68.dp)
                            )
                            Text(
                                text = if (passedResult) "Boss Defeated! ($finalScore%)" else "Almost There! ($finalScore%)",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (passedResult) {
                                    "You scored $finalScore% (>= ${bossTest.passPercent}%) and unlocked the next module!"
                                } else {
                                    "You need ${bossTest.passPercent}%+ to unlock the next module. Review any mistakes in your Mistake Bank and try again!"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!passedResult) {
                                    OutlinedButton(
                                        onClick = {
                                            stepIndex = 0
                                            mcqAnswers.clear()
                                            problemPassed.clear()
                                            finished = false
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 52.dp)
                                    ) {
                                        Text("Retry", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                TactileButton(
                                    text = "Back to Path",
                                    onClick = onBack,
                                    modifier = Modifier.weight(1f),
                                    tag = "boss_done_back_button"
                                )
                            }
                        }
                    }
                } else {
                    LinearProgressIndicator(
                        progress = { (stepIndex + 1f) / totalQuestions.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = ext.bossAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (stepIndex < bossTest.mcqs.size) {
                        val mcq = bossTest.mcqs[stepIndex]
                        val chosen = mcqAnswers[stepIndex]

                        Text(
                            text = "LOGIC QUESTION ${stepIndex + 1} OF ${bossTest.mcqs.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.bossAccent
                        )
                        Text(
                            text = mcq.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        mcq.codeSnippet?.let { codeSnippet ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ext.codeBackground,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = codeSnippet,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                                    color = ext.codeText,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        mcq.options.forEachIndexed { idx, opt ->
                            val selected = chosen == idx
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) ext.bossContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable { mcqAnswers[stepIndex] = idx }
                                    .testTag("boss_mcq_opt_$idx")
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        TactileButton(
                            text = "Save & Next",
                            enabled = chosen != null,
                            containerColor = ext.bossAccent,
                            shadowColor = ext.bossShadow,
                            onClick = { stepIndex++ },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "boss_next_mcq_button"
                        )
                    } else {
                        val pIdx = stepIndex - bossTest.mcqs.size
                        val problem = bossTest.miniProblems[pIdx]
                        val currentCode = problemCodes[pIdx] ?: problem.starterCode
                        val isPassed = problemPassed[pIdx] == true

                        Text(
                            text = "CODING CHALLENGE ${pIdx + 1} OF ${bossTest.miniProblems.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.bossAccent
                        )
                        Text(
                            text = problem.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = problem.scenario,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Input: ${problem.exampleInput}   ->   Output: ${problem.exampleOutput.replace("\n", " ↵ ")}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        if (showHint) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Hint: ${problem.hint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Need a nudge? Tap for a hint",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.clickable { showHint = true }
                            )
                        }

                        PythonCodeEditorCard(
                            code = currentCode,
                            onCodeChange = { problemCodes[pIdx] = it },
                            onReset = { problemCodes[pIdx] = problem.starterCode },
                            highlightedLine = lastSuite?.primaryExplanation?.line,
                            isErrorHighlight = lastSuite?.primaryExplanation?.line != null
                        )

                        TactileButton(
                            text = if (isPassed) "Passed! Re-Test" else "Run Boss Tests",
                            icon = Icons.Filled.CheckCircle,
                            onClick = {
                                val suite = PythonInterpreter.runTestSuite(currentCode, problem.testCases)
                                lastSuite = suite
                                if (suite.allPassed) {
                                    problemPassed[pIdx] = true
                                } else {
                                    suite.primaryExplanation?.let { exp ->
                                        onLogMistake(problem.topicTag, currentCode, exp)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "boss_run_tests_button"
                        )

                        lastSuite?.let { suite ->
                            TestSuiteResultCard(suite = suite)
                            suite.primaryExplanation?.let { exp ->
                                MistakeExplainerCard(explanation = exp)
                            }
                        }

                        if (stepIndex + 1 < totalQuestions) {
                            TactileButton(
                                text = if (isPassed) "Next Challenge" else "Skip to Next",
                                containerColor = if (isPassed) ext.bossAccent else MaterialTheme.colorScheme.secondary,
                                shadowColor = ext.bossShadow,
                                onClick = { stepIndex++ },
                                modifier = Modifier.fillMaxWidth(),
                                tag = "boss_next_problem_button"
                            )
                        } else {
                            TactileButton(
                                text = "Submit Boss Test",
                                icon = Icons.Filled.EmojiEvents,
                                containerColor = ext.bossAccent,
                                shadowColor = ext.bossShadow,
                                onClick = {
                                    val finalPct = computeScorePercent()
                                    onFinishBossTest(finalPct) { passed ->
                                        passedResult = passed
                                        finished = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                tag = "boss_submit_button"
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}
