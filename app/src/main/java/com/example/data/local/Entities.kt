package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streakDays: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val darkThemeMode: Int = 0, // 0 = System, 1 = Light, 2 = Dark
    val weekendOverrideEnabled: Boolean = false,
    val weekendSessionsCompleted: Int = 0
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val moduleId: String,
    val isCompleted: Boolean = false,
    val masteryScore: Int = 0, // 0..100
    val attempts: Int = 0,
    val hintsUsed: Int = 0,
    val savedCode: String = "",
    val lastPracticedMillis: Long = 0L,
    val nextReviewMillis: Long = 0L
)

@Entity(tableName = "mistake_bank")
data class MistakeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: String,
    val moduleId: String,
    val topicTag: String,
    val errorType: String,
    val userCode: String,
    val plainEnglishExplanation: String,
    val analogy: String,
    val quickFixTip: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)

@Entity(tableName = "boss_test_results")
data class BossTestResultEntity(
    @PrimaryKey val moduleId: String,
    val bestScorePercent: Int = 0,
    val passed: Boolean = false,
    val completedMillis: Long = System.currentTimeMillis()
)
