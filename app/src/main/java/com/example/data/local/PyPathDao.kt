package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PyPathDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM lesson_progress")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgressOnce(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM mistake_bank ORDER BY timestampMillis DESC")
    fun observeMistakes(): Flow<List<MistakeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeRecordEntity)

    @Query("UPDATE mistake_bank SET isResolved = 1 WHERE id = :id")
    suspend fun resolveMistake(id: Long)

    @Query("UPDATE mistake_bank SET isResolved = 1 WHERE lessonId = :lessonId")
    suspend fun resolveMistakesForLesson(lessonId: String)

    @Query("DELETE FROM mistake_bank WHERE id = :id")
    suspend fun deleteMistake(id: Long)

    @Query("SELECT * FROM boss_test_results")
    fun observeBossResults(): Flow<List<BossTestResultEntity>>

    @Query("SELECT * FROM boss_test_results WHERE moduleId = :moduleId")
    suspend fun getBossResultOnce(moduleId: String): BossTestResultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBossResult(result: BossTestResultEntity)
}
