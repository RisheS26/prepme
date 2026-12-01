package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.LearningModule
import com.example.data.curriculum.Lesson
import com.example.ui.AppUiState
import com.example.ui.theme.LocalPyPathColors
import kotlin.math.sin

@Composable
fun LearnPathScreen(
    uiState: AppUiState,
    onSelectSubject: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenBossTest: (String) -> Unit,
    onOpenRevisionTab: () -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    val modules = CurriculumRepository.getModulesForSubject(uiState.selectedSubjectId)
    val level = (uiState.profile.xp / 200) + 1
    val xpIntoLevel = uiState.profile.xp % 200

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Simple, spacious Top Bar (zero clutter or overlap on narrow phones)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "PyPath",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Streak Pill
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = ext.streakFlameBg,
                    modifier = Modifier.testTag("streak_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Daily streak",
                            tint = ext.streakFlame,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${uiState.profile.streakDays}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.streakFlame
                        )
                    }
                }

                // XP Pill
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = ext.xpGoldBg,
                    modifier = Modifier.testTag("xp_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Experience points",
                            tint = ext.xpGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${uiState.profile.xp}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.xpGold
                        )
                    }
                }

                IconButton(
                    onClick = onCycleTheme,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("theme_toggle_button")
                ) {
                    val icon = when (uiState.profile.darkThemeMode) {
                        1 -> Icons.Filled.LightMode
                        2 -> Icons.Filled.DarkMode
                        else -> Icons.Outlined.BrightnessAuto
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        HorizontalDivider(color = ext.subtleDivider)

        // Open, airy scrollable skill path
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 660.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Weekend Revision Highlight Banner when Sat/Sun or override enabled
                if (uiState.isWeekendRevisionHighlighted) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ext.weekendContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenRevisionTab)
                                .testTag("weekend_highlight_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = ext.weekendAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Weekend Revision Ready",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Tap for your 15-min review from Mistake Bank & due lessons.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Hero Illustration + Slim XP Level Bar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_mascot),
                                contentDescription = stringResource(R.string.cd_hero_mascot),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xE00A2E1E),
                                                Color(0x990A2E1E),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(20.dp)
                                    .widthIn(max = 260.dp)
                            ) {
                                Text(
                                    text = "Think First. Code Easy.",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "100% Offline Python • Simple Steps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }

                        // Open XP Progress Row (no extra card wrapper!)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Level $level Thinker",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "$xpIntoLevel / 200 XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (xpIntoLevel / 200f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = ext.xpGold,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                // Clean Pill Subject Switcher
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CurriculumRepository.subjects.forEach { subj ->
                            val selected = subj.id == uiState.selectedSubjectId
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { onSelectSubject(subj.id) }
                                    .testTag("subject_tab_${subj.id}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${subj.number}. ${subj.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Modules & Open Winding Skill Tree
                modules.forEach { module ->
                    item(key = "header_${module.id}") {
                        ModuleBanner(
                            module = module,
                            masteryPercent = uiState.moduleMasteryPercent(module.id),
                            completedCount = uiState.completedPlayableCount(module.id),
                            totalPlayable = module.lessons.count { it.isPlayable },
                            bossPassed = uiState.bossResultsByModule[module.id]?.passed == true
                        )
                    }

                    item(key = "tree_${module.id}") {
                        ModuleSkillTree(
                            module = module,
                            uiState = uiState,
                            onOpenLesson = onOpenLesson,
                            onOpenBossTest = onOpenBossTest
                        )
                    }
                }

                item { Spacer(Modifier.height(28.dp)) }
            }
        }
    }
}

@Composable
private fun ModuleBanner(
    module: LearningModule,
    masteryPercent: Int,
    completedCount: Int,
    totalPlayable: Int,
    bossPassed: Boolean
) {
    val bannerColor = when (module.subjectId) {
        "subj_1" -> MaterialTheme.colorScheme.primary
        "subj_2" -> MaterialTheme.colorScheme.secondary
        else -> LocalPyPathColors.current.bossAccent
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bannerColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("module_header_${module.id}")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MODULE ${module.number}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Black.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = when {
                            bossPassed -> "Mastered • $masteryPercent%"
                            !module.isFullyPopulated -> "Starter Ready"
                            else -> "$completedCount / $totalPlayable Done"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = module.realWorldHook,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun ModuleSkillTree(
    module: LearningModule,
    uiState: AppUiState,
    onOpenLesson: (String) -> Unit,
    onOpenBossTest: (String) -> Unit
) {
    val ext = LocalPyPathColors.current
    val firstIncompleteId = module.lessons.firstOrNull {
        it.isPlayable && uiState.progressByLesson[it.id]?.isCompleted != true
    }?.id

    val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        module.lessons.forEachIndexed { index, lesson ->
            val progress = uiState.progressByLesson[lesson.id]
            val isCompleted = progress?.isCompleted == true
            val isActive = lesson.id == firstIncompleteId && lesson.isPlayable
            // Gentle winding offset that never pushes text off narrow screens
            val xOffsetDp = (sin(index * 1.1) * 34.0).dp

            LessonPathNode(
                lesson = lesson,
                isCompleted = isCompleted,
                isActive = isActive,
                masteryScore = progress?.masteryScore ?: 0,
                pulseScale = if (isActive) pulseScale else 1f,
                modifier = Modifier.offset(x = xOffsetDp),
                onClick = {
                    if (lesson.isPlayable) onOpenLesson(lesson.id)
                }
            )
        }

        // Clean Module Boss Test Banner
        val boss = module.bossTest
        if (boss != null) {
            val bossUnlocked = uiState.isBossUnlocked(module.id)
            val bossResult = uiState.bossResultsByModule[module.id]
            val bossPassed = bossResult?.passed == true

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (bossUnlocked || bossPassed) ext.bossContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBossTest(module.id) }
                    .testTag("boss_test_node_${module.id}")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_boss_trophy),
                        contentDescription = stringResource(R.string.cd_boss_trophy),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (bossPassed) Icons.Filled.EmojiEvents else if (bossUnlocked) Icons.Filled.Star else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (bossUnlocked || bossPassed) ext.bossAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    bossPassed -> "PASSED (${bossResult?.bestScorePercent}%)"
                                    bossUnlocked -> "UNLOCKED • BOSS TEST"
                                    else -> "BOSS TEST • 80% TO UNLOCK NEXT"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (bossUnlocked || bossPassed) ext.bossAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = boss.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "3 MCQs + 3 Mini Problems • +${boss.xpReward} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonPathNode(
    lesson: Lesson,
    isCompleted: Boolean,
    isActive: Boolean,
    masteryScore: Int,
    pulseScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPyPathColors.current
    val nodeBg = when {
        !lesson.isPlayable -> ext.lockedNodeBg
        isCompleted -> ext.xpGold
        isActive -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    val nodeShadow = when {
        !lesson.isPlayable -> ext.lockedNodeShadow
        isCompleted -> Color(0xFFB45309)
        isActive -> ext.emeraldShadow
        else -> Color(0xFF1D4ED8)
    }

    Column(
        modifier = modifier
            .widthIn(max = 240.dp)
            .clickable(enabled = lesson.isPlayable, onClick = onClick)
            .testTag("lesson_node_${lesson.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isActive) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "START",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        // Smooth tactile circular button
        Box(
            modifier = Modifier
                .scale(pulseScale)
                .size(78.dp)
                .clip(CircleShape)
                .background(nodeShadow)
                .padding(bottom = 6.dp)
                .clip(CircleShape)
                .background(nodeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    !lesson.isPlayable -> Icons.Filled.Lock
                    isCompleted -> Icons.Filled.Check
                    isActive -> Icons.Filled.PlayArrow
                    else -> Icons.Filled.Star
                },
                contentDescription = lesson.title,
                tint = if (lesson.isPlayable) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (lesson.isPlayable) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = when {
                !lesson.isPlayable -> "Coming Soon"
                isCompleted -> "Mastery $masteryScore%"
                else -> "${lesson.durationMinutes} min • +${lesson.xpReward} XP"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
