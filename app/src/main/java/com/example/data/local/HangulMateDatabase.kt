package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CachedPhraseEntity::class,
        LocalFlashcardProgressEntity::class,
        LocalMistakeEntity::class,
        LocalMissionProgressEntity::class,
        PendingSyncEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class HangulMateDatabase : RoomDatabase() {
    abstract fun hangulMateDao(): HangulMateDao

    companion object {
        @Volatile
        private var INSTANCE: HangulMateDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE cached_phrases ADD COLUMN isSentence INTEGER NOT NULL DEFAULT 0",
                )
            }
        }

        fun getInstance(context: Context): HangulMateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HangulMateDatabase::class.java,
                    "hangulmate_offline.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
