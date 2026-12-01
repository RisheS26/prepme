package com.example.data.local

import com.example.data.curriculum.CurriculumRepository
import com.example.data.curriculum.Lesson
import com.example.data.curriculum.LogicMcq
import com.example.engine.MistakeExplanation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class WeekendRevisionItem(
    val id: String,
    val sourceLabel: String, // "From Your Mistake Bank" or "Spaced Repetition Review"
    val isFromMistakeBank: Boolean,
    val lesson: Lesson,
    val mcq: LogicMcq,
    val mistakeRecordId: Long? = null,
    val mistakeHint: String? = null
)

class LearningRepository(private val dao: PyPathDao) {

    val userProfile: Flow<UserProfileEntity> = dao.observeProfile().map {
        it ?: UserProfileEntity(lastActiveEpochDay = currentEpochDay())
    }

    val lessonProgressList: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    val mistakes: Flow<List<MistakeRecordEntity>> = dao.observeMistakes()
    val bossResults: Flow<List<BossTestResultEntity>> = dao.observeBossResults()

    suspend fun ensureInitialized() {
        val existing = dao.getProfileOnce()
        val today = currentEpochDay()
        if (existing == null) {
            dao.upsertProfile(UserProfileEntity(lastActiveEpochDay = today, streakDays = 1))
        } else if (existing.lastActiveEpochDay != today) {
            val diff = today - existing.lastActiveEpochDay
            val newStreak = when {
                diff == 1L -> existing.streakDays + 1
                diff > 1L -> 1
                else -> existing.streakDays
            }
            dao.upsertProfile(existing.copy(streakDays = newStreak, lastActiveEpochDay = today))
        }
    }

    suspend fun cycleThemeMode() {
        val current = dao.getProfileOnce() ?: UserProfileEntity(lastActiveEpochDay = currentEpochDay())
        val nextMode = when (current.darkThemeMode) {
            0 -> 2 // System -> Dark
            2 -> 1 // Dark -> Light
            else -> 0 // Light -> System
        }
        dao.upsertProfile(current.copy(darkThemeMode = nextMode))
    }

    suspend fun setWeekendOverride(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: UserProfileEntity(lastActiveEpochDay = currentEpochDay())
        dao.upsertProfile(current.copy(weekendOverrideEnabled = enabled))
    }

    suspend fun saveDraftCode(lessonId: String, moduleId: String, code: String) {
        val existing = dao.getLessonProgressOnce(lessonId)
        val updated = existing?.copy(savedCode = code) ?: LessonProgressEntity(
            lessonId = lessonId,
            moduleId = moduleId,
            savedCode = code
        )
        dao.upsertLessonProgress(updated)
    }

    suspend fun recordLessonCompleted(
        lesson: Lesson,
        code: String,
        hintsUsed: Int,
        wrongAttempts: Int
    ): Int {
        val now = System.currentTimeMillis()
        val existing = dao.getLessonProgressOnce(lesson.id)
        val penalty = (hintsUsed * 10) + (wrongAttempts * 8)
        val calculatedMastery = (100 - penalty).coerceIn(55, 100)
        val finalMastery = maxOf(existing?.masteryScore ?: 0, calculatedMastery)

        // Spaced repetition interval: higher mastery = longer review interval (1d, 3d, 6d)
        val reviewDays = when {
            finalMastery >= 90 -> 6L
            finalMastery >= 75 -> 3L
            else -> 1L
        }
        val nextReview = now + TimeUnit.DAYS.toMillis(reviewDays)

        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lesson.id,
                moduleId = lesson.moduleId,
                isCompleted = true,
                masteryScore = finalMastery,
                attempts = (existing?.attempts ?: 0) + wrongAttempts + 1,
                hintsUsed = (existing?.hintsUsed ?: 0) + hintsUsed,
                savedCode = code,
                lastPracticedMillis = now,
                nextReviewMillis = nextReview
            )
        )
        dao.resolveMistakesForLesson(lesson.id)

        val xpEarned = if (existing?.isCompleted == true) 15 else lesson.xpReward
        awardXp(xpEarned)
        return xpEarned
    }

    suspend fun logMistake(
        lessonId: String,
        moduleId: String,
        topicTag: String,
        userCode: String,
        explanation: MistakeExplanation
    ) {
        dao.insertMistake(
            MistakeRecordEntity(
                lessonId = lessonId,
                moduleId = moduleId,
                topicTag = topicTag,
                errorType = explanation.errorType,
                userCode = userCode,
                plainEnglishExplanation = explanation.plainEnglish,
                analogy = explanation.analogy,
                quickFixTip = explanation.quickFixTip,
                timestampMillis = System.currentTimeMillis(),
                isResolved = false
            )
        )
        // Slightly lower mastery on mistakes to prioritize spaced repetition
        val existing = dao.getLessonProgressOnce(lessonId)
        if (existing != null && existing.masteryScore > 40) {
            dao.upsertLessonProgress(
                existing.copy(
                    masteryScore = (existing.masteryScore - 8).coerceAtLeast(35),
                    attempts = existing.attempts + 1,
                    nextReviewMillis = System.currentTimeMillis() // Due for review!
                )
            )
        }
    }

    suspend fun resolveMistake(id: Long) = dao.resolveMistake(id)
    suspend fun deleteMistake(id: Long) = dao.deleteMistake(id)

    suspend fun recordBossTestResult(moduleId: String, scorePercent: Int, passThreshold: Int, xpReward: Int): Boolean {
        val passed = scorePercent >= passThreshold
        val existing = dao.getBossResultOnce(moduleId)
        val best = maxOf(existing?.bestScorePercent ?: 0, scorePercent)
        val wasPassed = existing?.passed == true
        dao.upsertBossResult(
            BossTestResultEntity(
                moduleId = moduleId,
                bestScorePercent = best,
                passed = wasPassed || passed,
                completedMillis = System.currentTimeMillis()
            )
        )
        if (passed && !wasPassed) {
            awardXp(xpReward)
        } else if (passed) {
            awardXp(30)
        }
        return passed
    }

    suspend fun completeWeekendRevision(
        correctLessonIds: List<String>,
        resolvedMistakeIds: List<Long>,
        xpBonus: Int
    ) {
        val now = System.currentTimeMillis()
        for (lessonId in correctLessonIds.distinct()) {
            val existing = dao.getLessonProgressOnce(lessonId)
            if (existing != null) {
                val boosted = (existing.masteryScore + 15).coerceAtMost(100)
                val nextDays = if (boosted >= 90) 7L else 3L
                dao.upsertLessonProgress(
                    existing.copy(
                        masteryScore = boosted,
                        lastPracticedMillis = now,
                        nextReviewMillis = now + TimeUnit.DAYS.toMillis(nextDays)
                    )
                )
            }
        }
        for (mId in resolvedMistakeIds) {
            dao.resolveMistake(mId)
        }
        val profile = dao.getProfileOnce() ?: UserProfileEntity(lastActiveEpochDay = currentEpochDay())
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + xpBonus,
                weekendSessionsCompleted = profile.weekendSessionsCompleted + 1,
                lastActiveEpochDay = currentEpochDay()
            )
        )
    }

    private suspend fun awardXp(amount: Int) {
        val today = currentEpochDay()
        val current = dao.getProfileOnce() ?: UserProfileEntity(lastActiveEpochDay = today)
        val streak = when {
            current.lastActiveEpochDay == today -> current.streakDays.coerceAtLeast(1)
            today - current.lastActiveEpochDay == 1L -> current.streakDays + 1
            else -> 1
        }
        dao.upsertProfile(
            current.copy(
                xp = current.xp + amount,
                streakDays = streak,
                lastActiveEpochDay = today
            )
        )
    }

    fun buildWeekendRevisionQueue(
        mistakes: List<MistakeRecordEntity>,
        progressList: List<LessonProgressEntity>
    ): List<WeekendRevisionItem> {
        val items = mutableListOf<WeekendRevisionItem>()
        val usedLessonIds = mutableSetOf<String>()
        val now = System.currentTimeMillis()

        // 1. Pull directly from Mistake Bank (unresolved first, then recent mistakes from the last 7 days)
        val weekAgo = now - TimeUnit.DAYS.toMillis(7)
        val prioritizedMistakes = mistakes
            .filter { !it.isResolved || it.timestampMillis >= weekAgo }
            .sortedBy { it.isResolved }

        for (m in prioritizedMistakes) {
            if (items.size >= 4) break
            val lesson = CurriculumRepository.getLesson(m.lessonId) ?: continue
            if (usedLessonIds.add(lesson.id)) {
                items.add(
                    WeekendRevisionItem(
                        id = "wk_mistake_${m.id}",
                        sourceLabel = "Mistake Bank • ${m.errorType}",
                        isFromMistakeBank = true,
                        lesson = lesson,
                        mcq = lesson.reviewQuestion,
                        mistakeRecordId = m.id,
                        mistakeHint = m.quickFixTip
                    )
                )
            }
        }

        // 2. Pull from previously completed modules due for Spaced Repetition (lowest mastery / due first)
        val completedDue = progressList
            .filter { it.isCompleted }
            .sortedWith(
                compareBy<LessonProgressEntity> { it.nextReviewMillis > now }
                    .thenBy { it.masteryScore }
                    .thenBy { it.lastPracticedMillis }
            )

        for (prog in completedDue) {
            if (items.size >= 6) break
            val lesson = CurriculumRepository.getLesson(prog.lessonId) ?: continue
            if (usedLessonIds.add(lesson.id)) {
                items.add(
                    WeekendRevisionItem(
                        id = "wk_sr_${lesson.id}",
                        sourceLabel = "Spaced Repetition • ${prog.masteryScore}% mastery",
                        isFromMistakeBank = false,
                        lesson = lesson,
                        mcq = lesson.reviewQuestion
                    )
                )
            }
        }

        return items
    }

    companion object {
        fun isCalendarWeekend(): Boolean {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            return day == Calendar.SATURDAY || day == Calendar.SUNDAY
        }

        fun currentEpochDay(): Long = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
    }
}
