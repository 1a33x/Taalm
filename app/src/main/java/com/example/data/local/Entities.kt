package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val isTextCached: Boolean = false
)

@Entity(tableName = "ayahs", primaryKeys = ["surahNumber", "numberInSurah"])
data class AyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val tafsirText: String,
    val englishTranslation: String
)

@Entity(tableName = "bookmarks", primaryKeys = ["surahNumber", "ayahNumber"])
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameArabic: String,
    val snippet: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val id: String, // "$reciterId:$surahNumber"
    val reciterId: String,
    val surahNumber: Int,
    val totalAyahs: Int,
    val bytesSize: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val score: Int,
    val total: Int,
    val starsEarned: Int,
    val playedAt: Long = System.currentTimeMillis()
)
