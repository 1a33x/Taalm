package com.example.data.repository

import android.content.Context
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.QuizScoreEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TaallamDao
import com.example.data.model.BundledQuranData
import com.example.data.remote.QuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

sealed class SurahLoadResult {
    data class Success(val ayahs: List<AyahEntity>, val fromOfflineCache: Boolean) : SurahLoadResult()
    data class Error(val message: String, val cachedAyahs: List<AyahEntity>) : SurahLoadResult()
}

class QuranRepository(
    private val context: Context,
    private val dao: TaallamDao,
    private val api: QuranApiService,
    private val okHttpClient: OkHttpClient
) {
    private val audioRootDir: File by lazy {
        File(context.filesDir, "quran_audio").also { it.mkdirs() }
    }

    val surahs: Flow<List<SurahEntity>> = dao.observeAllSurahs()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val downloadedAudio: Flow<List<DownloadedAudioEntity>> = dao.observeDownloadedAudio()
    val recentQuizScores: Flow<List<QuizScoreEntity>> = dao.observeRecentScores()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countSurahs() < 114) {
            dao.insertSurahs(BundledQuranData.allSurahMetas())
            dao.insertAyahs(BundledQuranData.starterAyahs())
        }
    }

    fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>> = dao.observeAyahs(surahNumber)

    suspend fun getAllCachedAyahs(): List<AyahEntity> = withContext(Dispatchers.IO) {
        dao.getAllCachedAyahs()
    }

    suspend fun fetchSurahIfNeeded(surahNumber: Int, forceRefresh: Boolean = false): SurahLoadResult =
        withContext(Dispatchers.IO) {
            val cached = dao.getAyahsOnce(surahNumber)
            if (cached.isNotEmpty() && !forceRefresh) {
                return@withContext SurahLoadResult.Success(cached, fromOfflineCache = true)
            }
            return@withContext try {
                val response = api.getSurahWithTafsirAndTranslation(surahNumber)
                val editions = response.data
                val uthmani = editions.firstOrNull { it.edition.identifier == "quran-uthmani" }
                val tafsir = editions.firstOrNull { it.edition.identifier == "ar.muyassar" }
                val english = editions.firstOrNull { it.edition.identifier == "en.sahih" }

                if (uthmani == null || uthmani.ayahs.isEmpty()) {
                    SurahLoadResult.Error("لم يتم العثور على آيات السورة", cached)
                } else {
                    val tafsirMap = tafsir?.ayahs?.associateBy { it.numberInSurah }.orEmpty()
                    val enMap = english?.ayahs?.associateBy { it.numberInSurah }.orEmpty()
                    val entities = uthmani.ayahs.map { a ->
                        AyahEntity(
                            surahNumber = surahNumber,
                            numberInSurah = a.numberInSurah,
                            globalNumber = a.number,
                            arabicText = a.text,
                            tafsirText = tafsirMap[a.numberInSurah]?.text ?: "",
                            englishTranslation = enMap[a.numberInSurah]?.text ?: ""
                        )
                    }
                    dao.insertAyahs(entities)
                    dao.markSurahCached(surahNumber)
                    SurahLoadResult.Success(entities, fromOfflineCache = false)
                }
            } catch (e: Exception) {
                if (cached.isNotEmpty()) {
                    SurahLoadResult.Success(cached, fromOfflineCache = true)
                } else {
                    SurahLoadResult.Error(e.localizedMessage ?: "تعذر الاتصال بالخادم", emptyList())
                }
            }
        }

    fun localAudioFile(reciterId: String, globalAyahNumber: Int): File {
        val dir = File(audioRootDir, reciterId)
        return File(dir, "$globalAyahNumber.mp3")
    }

    fun hasOfflineAudio(reciterId: String, globalAyahNumber: Int): Boolean {
        val f = localAudioFile(reciterId, globalAyahNumber)
        return f.exists() && f.length() > 1024
    }

    suspend fun downloadSurahAudio(
        reciterId: String,
        surahNumber: Int,
        ayahs: List<AyahEntity>,
        onProgress: (downloaded: Int, total: Int) -> Unit
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (ayahs.isEmpty()) return@withContext Result.failure(IllegalStateException("لا توجد آيات للتحميل"))
        val dir = File(audioRootDir, reciterId).also { it.mkdirs() }
        var totalBytes = 0L
        var doneCount = 0
        try {
            ayahs.forEach { ayah ->
                val outFile = File(dir, "${ayah.globalNumber}.mp3")
                if (!outFile.exists() || outFile.length() < 1024) {
                    val url = QuranApiService.audioUrl(reciterId, ayah.globalNumber)
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36")
                        .build()
                    okHttpClient.newCall(request).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            throw IllegalStateException("HTTP ${resp.code}")
                        }
                        val body = resp.body ?: throw IllegalStateException("Empty body")
                        val tmpFile = File(dir, "${ayah.globalNumber}.tmp")
                        FileOutputStream(tmpFile).use { fos ->
                            body.byteStream().copyTo(fos)
                        }
                        if (!tmpFile.exists() || tmpFile.length() < 1024) {
                            tmpFile.delete()
                            throw IllegalStateException("Incomplete audio file")
                        }
                        if (outFile.exists()) outFile.delete()
                        if (!tmpFile.renameTo(outFile)) {
                            tmpFile.copyTo(outFile, overwrite = true)
                            tmpFile.delete()
                        }
                    }
                }
                totalBytes += outFile.length()
                doneCount++
                onProgress(doneCount, ayahs.size)
            }
            dao.insertDownloadedAudio(
                DownloadedAudioEntity(
                    id = "$reciterId:$surahNumber",
                    reciterId = reciterId,
                    surahNumber = surahNumber,
                    totalAyahs = ayahs.size,
                    bytesSize = totalBytes
                )
            )
            Result.success(totalBytes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSurahAudio(reciterId: String, surahNumber: Int) = withContext(Dispatchers.IO) {
        val ayahs = dao.getAyahsOnce(surahNumber)
        ayahs.forEach { a ->
            val f = localAudioFile(reciterId, a.globalNumber)
            if (f.exists()) f.delete()
        }
        dao.deleteDownloadedAudio(reciterId, surahNumber)
    }

    suspend fun totalCachedAudioBytes(): Long = withContext(Dispatchers.IO) {
        audioRootDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun clearAllAudio() = withContext(Dispatchers.IO) {
        audioRootDir.walkBottomUp().forEach { if (it != audioRootDir) it.delete() }
        dao.clearDownloadedAudio()
    }

    suspend fun toggleBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameArabic: String,
        snippet: String,
        currentlyBookmarked: Boolean
    ) = withContext(Dispatchers.IO) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(surahNumber, ayahNumber)
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahNameArabic = surahNameArabic,
                    snippet = snippet.take(90)
                )
            )
        }
    }

    suspend fun recordQuizScore(mode: String, score: Int, total: Int, starsEarned: Int) =
        withContext(Dispatchers.IO) {
            dao.insertQuizScore(
                QuizScoreEntity(
                    mode = mode,
                    score = score,
                    total = total,
                    starsEarned = starsEarned
                )
            )
        }
}
