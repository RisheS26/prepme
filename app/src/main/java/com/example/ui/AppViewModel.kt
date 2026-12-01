package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.Lesson
import com.example.data.local.BossTestResultEntity
import com.example.data.local.LearningRepository
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MistakeRecordEntity
import com.example.data.local.PyPathDatabase
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeekendRevisionItem
import com.example.engine.MistakeExplanation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val selectedSubjectId: String = "subj_1",
    val progressByLesson: Map<String, LessonProgressEntity> = emptyMap(),
    val mistakes: List<MistakeRecordEntity> = emptyList(),
    val bossResultsByModule: Map<String, BossTestResultEntity> = emptyMap(),
    val isCalendarWeekend: Boolean = LearningRepository.isCalendarWeekend(),
    val weekendQueue: List<WeekendRevisionItem> = emptyList()
) {
    val isWeekendRevisionHighlighted: Boolean
        get() = isCalendarWeekend || profile.weekendOverrideEnabled

    val unresolvedMistakeCount: Int
        get() = mistakes.count { !it.isResolved }

    fun moduleMasteryPercent(moduleId: String): Int {
        val playable = CurriculumRepository.getModule(moduleId)?.lessons?.filter { it.isPlayable }.orEmpty()
        if (playable.isEmpty()) return 0
        val total = playable.sumOf { progressByLesson[it.id]?.masteryScore ?: 0 }
        return total / playable.size
    }

    fun completedPlayableCount(moduleId: String): Int {
        val playable = CurriculumRepository.getModule(moduleId)?.lessons?.filter { it.isPlayable }.orEmpty()
        return playable.count { progressByLesson[it.id]?.isCompleted == true }
    }

    fun isBossUnlocked(moduleId: String): Boolean {
        val playable = CurriculumRepository.getModule(moduleId)?.lessons?.filter { it.isPlayable }.orEmpty()
        if (playable.isEmpty()) return false
        return playable.all { progressByLesson[it.id]?.isCompleted == true }
    }

    fun isModuleUnlocked(moduleId: String): Boolean {
        return when (moduleId) {
            "mod_1" -> true
            "mod_2" -> bossResultsByModule["mod_1"]?.passed == true ||
                completedPlayableCount("mod_1") >= 4 // Also allow eager learners who complete most of Mod 1 or pass Boss Test
            "mod_3" -> bossResultsByModule["mod_2"]?.passed == true
            else -> bossResultsByModule["mod_2"]?.passed == true
        }
    }

    fun isModuleStrictlyUnlockedByBoss(moduleId: String): Boolean {
        return when (moduleId) {
            "mod_1" -> true
            "mod_2" -> bossResultsByModule["mod_1"]?.passed == true
            "mod_3" -> bossResultsByModule["mod_2"]?.passed == true
            else -> bossResultsByModule["mod_2"]?.passed == true
        }
    }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LearningRepository

    private val selectedSubjectId = MutableStateFlow("subj_1")

    init {
        val db = PyPathDatabase.getInstance(application)
        repository = LearningRepository(db.pyPathDao())
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    val uiState: StateFlow<AppUiState> = combine(
        repository.userProfile,
        selectedSubjectId,
        repository.lessonProgressList,
        repository.mistakes,
        repository.bossResults
    ) { profile, subjectId, progressList, mistakes, bossResults ->
        AppUiState(
            profile = profile,
            selectedSubjectId = subjectId,
            progressByLesson = progressList.associateBy { it.lessonId },
            mistakes = mistakes,
            bossResultsByModule = bossResults.associateBy { it.moduleId },
            isCalendarWeekend = LearningRepository.isCalendarWeekend(),
            weekendQueue = repository.buildWeekendRevisionQueue(mistakes, progressList)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    fun selectSubject(subjectId: String) {
        selectedSubjectId.value = subjectId
    }

    fun cycleThemeMode() {
        viewModelScope.launch { repository.cycleThemeMode() }
    }

    fun toggleWeekendOverride(enabled: Boolean) {
        viewModelScope.launch { repository.setWeekendOverride(enabled) }
    }

    fun saveDraftCode(lessonId: String, moduleId: String, code: String) {
        viewModelScope.launch { repository.saveDraftCode(lessonId, moduleId, code) }
    }

    fun completeLesson(
        lesson: Lesson,
        code: String,
        hintsUsed: Int,
        wrongAttempts: Int,
        onXpAwarded: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val xp = repository.recordLessonCompleted(lesson, code, hintsUsed, wrongAttempts)
            onXpAwarded(xp)
        }
    }

    fun logMistake(
        lessonId: String,
        moduleId: String,
        topicTag: String,
        userCode: String,
        explanation: MistakeExplanation
    ) {
        viewModelScope.launch {
            repository.logMistake(lessonId, moduleId, topicTag, userCode, explanation)
        }
    }

    fun resolveMistake(id: Long) {
        viewModelScope.launch { repository.resolveMistake(id) }
    }

    fun deleteMistake(id: Long) {
        viewModelScope.launch { repository.deleteMistake(id) }
    }

    fun recordBossTestResult(
        moduleId: String,
        scorePercent: Int,
        passThreshold: Int,
        xpReward: Int,
        onDone: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val passed = repository.recordBossTestResult(moduleId, scorePercent, passThreshold, xpReward)
            onDone(passed)
        }
    }

    fun finishWeekendRevision(
        correctLessonIds: List<String>,
        resolvedMistakeIds: List<Long>,
        xpBonus: Int
    ) {
        viewModelScope.launch {
            repository.completeWeekendRevision(correctLessonIds, resolvedMistakeIds, xpBonus)
        }
    }
}
