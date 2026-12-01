package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.MistakeRecordEntity
import com.example.ui.components.TactileButton
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.LocalPyPathColors

@Composable
fun MistakeBankScreen(
    mistakes: List<MistakeRecordEntity>,
    onPracticeLesson: (String) -> Unit,
    onResolveMistake: (Long) -> Unit,
    onDeleteMistake: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    var showOnlyUnresolved by remember { mutableStateOf(true) }
    var selectedTopic by remember { mutableStateOf("All") }

    val topicTags = remember(mistakes) {
        listOf("All") + mistakes.map { it.topicTag }.distinct().sorted()
    }

    val filtered = remember(mistakes, showOnlyUnresolved, selectedTopic) {
        mistakes.filter { item ->
            (!showOnlyUnresolved || !item.isResolved) &&
                (selectedTopic == "All" || item.topicTag == selectedTopic)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Mistake Bank",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Every bug you hit is explained in simple English and saved here for your weekend review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = showOnlyUnresolved,
                        onClick = { showOnlyUnresolved = true },
                        label = { Text("To Fix (${mistakes.count { !it.isResolved }})") },
                        modifier = Modifier.testTag("filter_unresolved_mistakes")
                    )
                    FilterChip(
                        selected = !showOnlyUnresolved,
                        onClick = { showOnlyUnresolved = false },
                        label = { Text("All (${mistakes.size})") },
                        modifier = Modifier.testTag("filter_all_mistakes")
                    )
                }
                if (topicTags.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        topicTags.forEach { tag ->
                            FilterChip(
                                selected = selectedTopic == tag,
                                onClick = { selectedTopic = tag },
                                label = { Text(tag) }
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = ext.subtleDivider)

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(68.dp)
                        )
                        Text(
                            text = if (mistakes.isEmpty()) "All Clear!" else "All Filtered Mistakes Fixed!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "When a Python error or wrong test output happens in a lesson, PyPath saves a simple explanation right here.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(filtered, key = { it.id }) { mistake ->
                        MistakeBankCard(
                            mistake = mistake,
                            onPractice = { onPracticeLesson(mistake.lessonId) },
                            onResolve = { onResolveMistake(mistake.id) },
                            onDelete = { onDeleteMistake(mistake.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeBankCard(
    mistake: MistakeRecordEntity,
    onPractice: () -> Unit,
    onResolve: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalPyPathColors.current
    val lessonTitle = remember(mistake.lessonId) {
        CurriculumRepository.getLesson(mistake.lessonId)?.title ?: mistake.topicTag
    }
    var expandedCode by remember(mistake.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_card_${mistake.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (mistake.isResolved) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = mistake.errorType,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (mistake.isResolved) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = mistake.topicTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete mistake record",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = lessonTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = mistake.plainEnglishExplanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = mistake.analogy,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (mistake.userCode.isNotBlank()) {
                Text(
                    text = if (expandedCode) "Hide code snippet" else "Show code snippet",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable { expandedCode = !expandedCode }
                )
                if (expandedCode) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.codeBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mistake.userCode,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                            color = ext.codeText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Text(
                text = "Fix Tip: ${mistake.quickFixTip}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (CurriculumRepository.getLesson(mistake.lessonId) != null) {
                    TactileButton(
                        text = "Practice",
                        icon = Icons.Filled.PlayArrow,
                        onClick = onPractice,
                        modifier = Modifier.weight(1.2f),
                        tag = "practice_mistake_${mistake.id}"
                    )
                }
                if (!mistake.isResolved) {
                    OutlinedButton(
                        onClick = onResolve,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("resolve_mistake_${mistake.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Got It", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
