package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.WeekendRevisionItem
import com.example.ui.AppUiState
import com.example.ui.components.TactileButton
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors
import kotlinx.coroutines.delay

@Composable
fun WeekendRevisionScreen(
    uiState: AppUiState,
    onToggleWeekendOverride: (Boolean) -> Unit,
    onCompleteSession: (correctLessonIds: List<String>, resolvedMistakeIds: List<Long>, xpBonus: Int) -> Unit,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    var sessionActive by remember { mutableStateOf(false) }
    var sessionItems by remember { mutableStateOf<List<WeekendRevisionItem>>(emptyList()) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var checkedCurrent by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(15 * 60) }
    var sessionDone by remember { mutableStateOf(false) }

    val correctLessonIds = remember { mutableStateListOf<String>() }
    val resolvedMistakeIds = remember { mutableStateListOf<Long>() }
    var correctCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(sessionActive, sessionDone) {
        if (sessionActive && !sessionDone) {
            while (secondsLeft > 0 && sessionActive && !sessionDone) {
                delay(1000L)
                secondsLeft--
            }
        }
    }

    fun startSession() {
        val queue = uiState.weekendQueue
        if (queue.isEmpty()) return
        sessionItems = queue
        currentIdx = 0
        selectedOption = null
        checkedCurrent = false
        secondsLeft = 15 * 60
        correctLessonIds.clear()
        resolvedMistakeIds.clear()
        correctCount = 0
        sessionDone = false
        sessionActive = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (sessionActive && sessionItems.isNotEmpty()) {
            if (sessionDone) {
                WeekendSessionSummary(
                    correctCount = correctCount,
                    total = sessionItems.size,
                    onClose = { sessionActive = false }
                )
            } else {
                val item = sessionItems[currentIdx]
                val mins = secondsLeft / 60
                val secs = secondsLeft % 60
                val timerText = "%02d:%02d".format(mins, secs)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 660.dp)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Card ${currentIdx + 1} of ${sessionItems.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = ext.weekendContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = "Session timer",
                                    tint = ext.weekendAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = timerText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = CodeFontFamily),
                                    color = ext.weekendAccent
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (currentIdx + 1f) / sessionItems.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = ext.weekendAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (item.isFromMistakeBank) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = item.sourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.isFromMistakeBank) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = item.lesson.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.mcq.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        item.mcq.codeSnippet?.let { snippet ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ext.codeBackground,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = snippet,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                                    color = ext.codeText,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        if (item.mistakeHint != null && !checkedCurrent) {
                            Text(
                                text = "Tip: ${item.mistakeHint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item.mcq.options.forEachIndexed { idx, optText ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == item.mcq.correctIndex
                            val bgColor = when {
                                checkedCurrent && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                checkedCurrent && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable(enabled = !checkedCurrent) { selectedOption = idx }
                                    .testTag("revision_option_$idx")
                            ) {
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    if (checkedCurrent) {
                        val wasRight = selectedOption == item.mcq.correctIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (wasRight) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (if (wasRight) "Nice recall! " else "Good catch: ") + item.mcq.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (wasRight) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { sessionActive = false },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 52.dp)
                        ) {
                            Text("Exit", style = MaterialTheme.typography.labelLarge)
                        }
                        if (!checkedCurrent) {
                            TactileButton(
                                text = "Check Answer",
                                enabled = selectedOption != null,
                                onClick = {
                                    checkedCurrent = true
                                    if (selectedOption == item.mcq.correctIndex) {
                                        correctCount++
                                        correctLessonIds.add(item.lesson.id)
                                        item.mistakeRecordId?.let { resolvedMistakeIds.add(it) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                tag = "revision_check_button"
                            )
                        } else {
                            TactileButton(
                                text = if (currentIdx + 1 < sessionItems.size) "Next Card" else "Finish Session",
                                onClick = {
                                    if (currentIdx + 1 < sessionItems.size) {
                                        currentIdx++
                                        selectedOption = null
                                        checkedCurrent = false
                                    } else {
                                        val xpBonus = 40 + (correctCount * 15)
                                        onCompleteSession(
                                            correctLessonIds.toList(),
                                            resolvedMistakeIds.toList(),
                                            xpBonus
                                        )
                                        sessionDone = true
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                tag = "revision_next_button"
                            )
                        }
                    }
                }
            }
        } else {
            val completedLessons = CurriculumRepository.allLessons.filter {
                uiState.progressByLesson[it.id]?.isCompleted == true
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_weekend_boost),
                                contentDescription = stringResource(R.string.cd_weekend_boost),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x22000000), Color(0xCC0D2E2C))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = if (uiState.isCalendarWeekend) "WEEKEND MODE ACTIVE" else "WEEKEND REVISION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF99F6E4)
                                )
                                Text(
                                    text = "15-Minute Active Recall",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Text(
                            text = "Pulls only from your Mistake Bank and completed lessons due for spaced repetition. Highlights automatically on Saturday & Sunday.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Clean Switch Row
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Practice Anytime Override",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (uiState.isCalendarWeekend) "On automatically today"
                                        else "Toggle on to test Weekend Mode now",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Switch(
                                    checked = uiState.profile.weekendOverrideEnabled,
                                    onCheckedChange = onToggleWeekendOverride,
                                    modifier = Modifier.testTag("weekend_override_switch")
                                )
                            }
                        }

                        val queueCount = uiState.weekendQueue.size
                        val canStart = uiState.isWeekendRevisionHighlighted && queueCount > 0

                        if (queueCount == 0) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Finish 1 lesson (or hit an error in a lesson) to fill your personalized revision queue.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "$queueCount cards queued • ${uiState.weekendQueue.count { it.isFromMistakeBank }} from Mistakes, ${uiState.weekendQueue.count { !it.isFromMistakeBank }} Spaced Review",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.weekendAccent
                            )
                        }

                        TactileButton(
                            text = when {
                                queueCount == 0 -> "Complete a Lesson First"
                                !uiState.isWeekendRevisionHighlighted -> "Turn On Override to Start"
                                else -> "Start 15-Min Session ($queueCount)"
                            },
                            icon = Icons.Filled.PlayArrow,
                            containerColor = ext.weekendAccent,
                            shadowColor = Color(0xFF0F766E),
                            enabled = canStart,
                            onClick = ::startSession,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "start_weekend_session_button"
                        )
                    }
                }

                item { HorizontalDivider(color = ext.subtleDivider) }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Concept Mastery",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${uiState.profile.weekendSessionsCompleted} done",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (completedLessons.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Your 0–100% mastery bars appear here as you finish lessons.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(completedLessons, key = { it.id }) { lesson ->
                        val prog = uiState.progressByLesson[lesson.id]
                        val mastery = prog?.masteryScore ?: 0
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenLesson(lesson.id) }
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$mastery%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (mastery >= 80) MaterialTheme.colorScheme.primary else ext.xpGold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { mastery / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = if (mastery >= 80) MaterialTheme.colorScheme.primary else ext.xpGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekendSessionSummary(
    correctCount: Int,
    total: Int,
    onClose: () -> Unit
) {
    val ext = LocalPyPathColors.current
    val pct = if (total > 0) (correctCount * 100) / total else 100
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = ext.xpGold,
                    modifier = Modifier.size(68.dp)
                )
                Text(
                    text = "Revision Complete!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "You recalled $correctCount of $total cards ($pct%). Your mastery scores have been boosted!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                TactileButton(
                    text = "Done",
                    icon = Icons.Filled.CheckCircle,
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "close_revision_summary"
                )
            }
        }
    }
}
