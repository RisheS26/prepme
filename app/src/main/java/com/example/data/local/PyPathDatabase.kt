package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LessonProgressEntity::class,
        MistakeRecordEntity::class,
        BossTestResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PyPathDatabase : RoomDatabase() {
    abstract fun pyPathDao(): PyPathDao

    companion object {
        @Volatile
        private var INSTANCE: PyPathDatabase? = null

        fun getInstance(context: Context): PyPathDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PyPathDatabase::class.java,
                    "pypath_offline_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
