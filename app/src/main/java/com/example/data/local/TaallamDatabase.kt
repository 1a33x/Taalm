package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        DownloadedAudioEntity::class,
        QuizScoreEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TaallamDatabase : RoomDatabase() {
    abstract fun dao(): TaallamDao

    companion object {
        @Volatile
        private var INSTANCE: TaallamDatabase? = null

        fun getInstance(context: Context): TaallamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaallamDatabase::class.java,
                    "taallam_database.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
