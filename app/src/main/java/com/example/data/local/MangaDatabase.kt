package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        CritiqueSubmissionEntity::class,
        ChatMessageEntity::class,
        PracticeLogEntity::class,
        BootcampDayEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class MangaDatabase : RoomDatabase() {
    abstract fun mangaDao(): MangaDao

    companion object {
        @Volatile
        private var INSTANCE: MangaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN imageResKey TEXT")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN imageCaption TEXT")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN diagramTypeName TEXT")
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN relatedLessonId TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `practice_logs` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`dateKey` TEXT NOT NULL, " +
                        "`category` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`minutesSpent` INTEGER NOT NULL, " +
                        "`xpEarned` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bootcamp_days` (" +
                        "`dayNumber` INTEGER NOT NULL, " +
                        "`isCompleted` INTEGER NOT NULL, " +
                        "`completedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`dayNumber`))"
                )
            }
        }

        fun getInstance(context: Context): MangaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MangaDatabase::class.java,
                    "manga_sensei_local.db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
