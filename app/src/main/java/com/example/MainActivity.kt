package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.curriculum.CurriculumRepository
import com.example.ui.AppViewModel
import com.example.ui.screens.BossTestScreen
import com.example.ui.screens.LearnPathScreen
import com.example.ui.screens.LessonWorkspaceScreen
import com.example.ui.screens.MistakeBankScreen
import com.example.ui.screens.SandboxScreen
import com.example.ui.screens.WeekendRevisionScreen
import com.example.ui.theme.LocalPyPathColors
import com.example.ui.theme.PyPathTheme

private const val ROUTE_LEARN = "learn"
private const val ROUTE_MISTAKES = "mistakes"
private const val ROUTE_REVISION = "revision"
private const val ROUTE_SANDBOX = "sandbox"
private const val ROUTE_LESSON = "lesson/{lessonId}"
private const val ROUTE_BOSS = "boss/{moduleId}"

private data class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topTabs = listOf(
    TopTab(ROUTE_LEARN, R.string.nav_learn, Icons.Filled.Route, Icons.Outlined.Route),
    TopTab(ROUTE_MISTAKES, R.string.nav_mistakes, Icons.Filled.BugReport, Icons.Outlined.BugReport),
    TopTab(ROUTE_REVISION, R.string.nav_revision, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    TopTab(ROUTE_SANDBOX, R.string.nav_sandbox, Icons.Filled.Terminal, Icons.Outlined.Terminal)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PyPathApp()
        }
    }
}

@Composable
fun PyPathApp(appViewModel: AppViewModel = viewModel()) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

    PyPathTheme(darkThemeMode = uiState.profile.darkThemeMode) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ROUTE_LEARN
        val showPrimaryNav = currentRoute in setOf(ROUTE_LEARN, ROUTE_MISTAKES, ROUTE_REVISION, ROUTE_SANDBOX)

        fun navigateTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showPrimaryNav && !useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        TabBadgedIcon(
                                            tab = tab,
                                            selected = selected,
                                            unresolvedMistakes = uiState.unresolvedMistakeCount,
                                            weekendHighlighted = uiState.isWeekendRevisionHighlighted
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showPrimaryNav && useNavigationRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        TabBadgedIcon(
                                            tab = tab,
                                            selected = selected,
                                            unresolvedMistakes = uiState.unresolvedMistakeCount,
                                            weekendHighlighted = uiState.isWeekendRevisionHighlighted
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_LEARN
                        ) {
                            composable(ROUTE_LEARN) {
                                LearnPathScreen(
                                    uiState = uiState,
                                    onSelectSubject = appViewModel::selectSubject,
                                    onOpenLesson = { lessonId -> navController.navigate("lesson/$lessonId") },
                                    onOpenBossTest = { moduleId -> navController.navigate("boss/$moduleId") },
                                    onOpenRevisionTab = { navigateTopTab(ROUTE_REVISION) },
                                    onCycleTheme = appViewModel::cycleThemeMode
                                )
                            }

                            composable(ROUTE_MISTAKES) {
                                MistakeBankScreen(
                                    mistakes = uiState.mistakes,
                                    onPracticeLesson = { lessonId -> navController.navigate("lesson/$lessonId") },
                                    onResolveMistake = appViewModel::resolveMistake,
                                    onDeleteMistake = appViewModel::deleteMistake
                                )
                            }

                            composable(ROUTE_REVISION) {
                                WeekendRevisionScreen(
                                    uiState = uiState,
                                    onToggleWeekendOverride = appViewModel::toggleWeekendOverride,
                                    onCompleteSession = appViewModel::finishWeekendRevision,
                                    onOpenLesson = { lessonId -> navController.navigate("lesson/$lessonId") }
                                )
                            }

                            composable(ROUTE_SANDBOX) {
                                SandboxScreen()
                            }

                            composable(
                                route = ROUTE_LESSON,
                                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                            ) { entry ->
                                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                                val lesson = CurriculumRepository.getLesson(lessonId)
                                if (lesson != null) {
                                    val saved = uiState.progressByLesson[lesson.id]?.savedCode.orEmpty()
                                    LessonWorkspaceScreen(
                                        lesson = lesson,
                                        savedCode = saved,
                                        onBack = { navController.popBackStack() },
                                        onSaveDraft = { code -> appViewModel.saveDraftCode(lesson.id, lesson.moduleId, code) },
                                        onLogMistake = { code, exp ->
                                            appViewModel.logMistake(lesson.id, lesson.moduleId, lesson.topicTag, code, exp)
                                        },
                                        onLessonCompleted = { code, hintsUsed, wrongAttempts, onXp ->
                                            appViewModel.completeLesson(lesson, code, hintsUsed, wrongAttempts, onXp)
                                        },
                                        onOpenNextLesson = { nextId ->
                                            navController.navigate("lesson/$nextId") {
                                                popUpTo(ROUTE_LEARN) { inclusive = false }
                                            }
                                        }
                                    )
                                }
                            }

                            composable(
                                route = ROUTE_BOSS,
                                arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                            ) { entry ->
                                val moduleId = entry.arguments?.getString("moduleId").orEmpty()
                                val module = CurriculumRepository.getModule(moduleId)
                                val boss = module?.bossTest
                                if (module != null && boss != null) {
                                    val playableLessons = module.lessons.filter { it.isPlayable }
                                    val doneCount = uiState.completedPlayableCount(module.id)
                                    val unlocked = uiState.isBossUnlocked(module.id)
                                    val nextIncomplete = playableLessons.firstOrNull {
                                        uiState.progressByLesson[it.id]?.isCompleted != true
                                    }?.id
                                    BossTestScreen(
                                        bossTest = boss,
                                        isUnlocked = unlocked,
                                        remainingLessonsCount = (playableLessons.size - doneCount).coerceAtLeast(0),
                                        nextIncompleteLessonId = nextIncomplete,
                                        onBack = { navController.popBackStack() },
                                        onOpenLesson = { lessonId ->
                                            navController.navigate("lesson/$lessonId") {
                                                popUpTo(ROUTE_LEARN) { inclusive = false }
                                            }
                                        },
                                        onLogMistake = { topic, code, exp ->
                                            appViewModel.logMistake(
                                                lessonId = module.lessons.first().id,
                                                moduleId = module.id,
                                                topicTag = topic,
                                                userCode = code,
                                                explanation = exp
                                            )
                                        },
                                        onFinishBossTest = { scorePct, onDone ->
                                            appViewModel.recordBossTestResult(
                                                moduleId = module.id,
                                                scorePercent = scorePct,
                                                passThreshold = boss.passPercent,
                                                xpReward = boss.xpReward,
                                                onDone = onDone
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabBadgedIcon(
    tab: TopTab,
    selected: Boolean,
    unresolvedMistakes: Int,
    weekendHighlighted: Boolean
) {
    val ext = LocalPyPathColors.current
    val iconVec = if (selected) tab.selectedIcon else tab.unselectedIcon
    when (tab.route) {
        ROUTE_MISTAKES -> {
            BadgedBox(
                badge = {
                    if (unresolvedMistakes > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text(unresolvedMistakes.coerceAtMost(99).toString())
                        }
                    }
                }
            ) {
                Icon(imageVector = iconVec, contentDescription = stringResource(tab.labelRes))
            }
        }
        ROUTE_REVISION -> {
            BadgedBox(
                badge = {
                    if (weekendHighlighted) {
                        Badge(containerColor = ext.weekendAccent)
                    }
                }
            ) {
                Icon(imageVector = iconVec, contentDescription = stringResource(tab.labelRes))
            }
        }
        else -> {
            Icon(imageVector = iconVec, contentDescription = stringResource(tab.labelRes))
        }
    }
}
