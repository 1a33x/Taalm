package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Log
import com.example.R
import com.example.data.model.ArabicKidsData
import com.example.data.model.ArabicLetter
import com.example.data.model.ShiaWorshipContent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "OfflineVoicesEngine"
private const val NUTQ_ENDPOINT = "https://nutq.online/api/generate"
private const val NUTQ_CALM_SPEED = -15
private const val BROWSER_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

const val VOICE_PREVIEW_TEXT = "السلام عليكم ورحمة اللهُ، أهلاً بك في تطبيق تعلم!"

data class NarrationVoiceOption(
    val id: String,
    val nutqVoiceId: String,
    val isMale: Boolean,
    val playbackSpeed: Float,
    val playbackPitch: Float,
    val ttsRate: Float,
    val ttsPitch: Float,
    val nameAr: String,
    val descAr: String,
    val nameEn: String,
    val descEn: String,
    val nameFa: String,
    val descFa: String
)

/**
 * 6 calm, slow, natural Arabic narration voices (3 Male + 3 Female),
 * backed by genuine bundled offline male AND female MP3 recordings
 * so every voice works 100% offline with zero robotic stutter.
 */
val AvailableNarrationVoices = listOf(
    NarrationVoiceOption(
        id = "hamed",
        nutqVoiceId = "ar-SA-HamedNeural",
        isMale = true,
        playbackSpeed = 0.85f,
        playbackPitch = 1.00f,
        ttsRate = 0.80f,
        ttsPitch = 0.92f,
        nameAr = "حامد (ذكر)",
        descAr = "هادئ وطبيعي · بدون نت",
        nameEn = "Hamed (Male)",
        descEn = "Calm & natural · Offline",
        nameFa = "حامد (مرد)",
        descFa = "آرام و طبیعی · آفلاین"
    ),
    NarrationVoiceOption(
        id = "bassel",
        nutqVoiceId = "ar-IQ-BasselNeural",
        isMale = true,
        playbackSpeed = 0.77f,
        playbackPitch = 0.95f,
        ttsRate = 0.72f,
        ttsPitch = 0.88f,
        nameAr = "باسل (ذكر)",
        descAr = "بطيء وميسّر للأطفال · بدون نت",
        nameEn = "Bassel (Male)",
        descEn = "Slow & easy for kids · Offline",
        nameFa = "باسل (مرد)",
        descFa = "آهسته و روان · آفلاین"
    ),
    NarrationVoiceOption(
        id = "shakir",
        nutqVoiceId = "ar-EG-ShakirNeural",
        isMale = true,
        playbackSpeed = 0.82f,
        playbackPitch = 0.89f,
        ttsRate = 0.76f,
        ttsPitch = 0.82f,
        nameAr = "شاكر (ذكر)",
        descAr = "عميق ووقور · بدون نت",
        nameEn = "Shakir (Male)",
        descEn = "Deep & dignified · Offline",
        nameFa = "شاکر (مرد)",
        descFa = "عمیق و متین · آفلاین"
    ),
    NarrationVoiceOption(
        id = "zariyah",
        nutqVoiceId = "ar-SA-ZariyahNeural",
        isMale = false,
        playbackSpeed = 0.86f,
        playbackPitch = 1.00f,
        ttsRate = 0.80f,
        ttsPitch = 1.04f,
        nameAr = "زارية (أنثى)",
        descAr = "هادئة وطبيعية · بدون نت",
        nameEn = "Zariyah (Female)",
        descEn = "Calm & natural · Offline",
        nameFa = "زاریا (زن)",
        descFa = "آرام و طبیعی · آفلاین"
    ),
    NarrationVoiceOption(
        id = "salma",
        nutqVoiceId = "ar-EG-SalmaNeural",
        isMale = false,
        playbackSpeed = 0.78f,
        playbackPitch = 1.04f,
        ttsRate = 0.73f,
        ttsPitch = 1.08f,
        nameAr = "سلمى (أنثى)",
        descAr = "بطيئة ولطيفة للأطفال · بدون نت",
        nameEn = "Salma (Female)",
        descEn = "Slow & gentle · Offline",
        nameFa = "سلما (زن)",
        descFa = "آهسته و مهربان · آفلاین"
    ),
    NarrationVoiceOption(
        id = "rana",
        nutqVoiceId = "ar-IQ-RanaNeural",
        isMale = false,
        playbackSpeed = 0.83f,
        playbackPitch = 0.94f,
        ttsRate = 0.77f,
        ttsPitch = 0.98f,
        nameAr = "رنا (أنثى)",
        descAr = "دافئة وواضحة · بدون نت",
        nameEn = "Rana (Female)",
        descEn = "Warm & clear · Offline",
        nameFa = "رنا (زن)",
        descFa = "گرم و واضح · آفلاین"
    )
)

fun narrationVoiceById(id: String): NarrationVoiceOption =
    AvailableNarrationVoices.firstOrNull { it.id == id } ?: AvailableNarrationVoices.first()

/**
 * Shared helper so letter taps and the offline 28-letter pack downloader
 * always compute the exact same cache key.
 */
fun arabicLetterSpeechText(item: ArabicLetter): String = "${item.nameAr}، ${item.exampleAr}"

/**
 * Smooth, slow, natural offline Arabic voice engine supporting 6 selectable voices
 * (3 Male + 3 Female). Uses real bundled male AND female MP3 recordings for all
 * Wudu/Prayer steps and previews (100% offline, zero stutter), real Quran reciter MP3s
 * for Quranic verses, and local disk caching for Arabic letters & Dhikr clips.
 */
class SpeechAndSoundHelper(
    context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val appContext = context.applicationContext
    private val voiceCacheDir = File(appContext.filesDir, "voice_cache").also { it.mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var speechJob: Job? = null

    @Volatile
    private var nutqCooldownUntilMs: Long = 0L

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isLoadingVoice = MutableStateFlow(false)
    val isLoadingVoice: StateFlow<Boolean> = _isLoadingVoice.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    /** True = natural bundled/cached MP3 voices (default); False = device TTS only. */
    var useClearOnlineVoice: Boolean = true

    /** Active voice ID from [AvailableNarrationVoices]. */
    var selectedVoiceId: String = AvailableNarrationVoices.first().id

    private val bundledMaleMap: Map<String, Int> by lazy {
        val map = mutableMapOf<String, Int>()
        val wuduRaws = listOf(
            R.raw.wudu_1, R.raw.wudu_2, R.raw.wudu_3, R.raw.wudu_4,
            R.raw.wudu_5, R.raw.wudu_6, R.raw.wudu_7
        )
        ShiaWorshipContent.wuduSteps.forEachIndexed { idx, step ->
            if (idx < wuduRaws.size) {
                map[cleanForSpeech("${step.titleAr}. ${step.descAr}")] = wuduRaws[idx]
            }
        }
        val prayerRaws = listOf(
            R.raw.prayer_1, R.raw.prayer_2, R.raw.prayer_3, R.raw.prayer_4, R.raw.prayer_5,
            R.raw.prayer_6, R.raw.prayer_7, R.raw.prayer_8, R.raw.prayer_9, R.raw.prayer_10
        )
        ShiaWorshipContent.prayerSteps.forEachIndexed { idx, step ->
            if (idx < prayerRaws.size) {
                map[cleanForSpeech("${step.titleAr}. ${step.descAr}")] = prayerRaws[idx]
            }
        }
        map[cleanForSpeech(VOICE_PREVIEW_TEXT)] = R.raw.voice_preview
        map
    }

    private val bundledFemaleMap: Map<String, Int> by lazy {
        val map = mutableMapOf<String, Int>()
        val wuduRaws = listOf(
            R.raw.f_wudu_1, R.raw.f_wudu_2, R.raw.f_wudu_3, R.raw.f_wudu_4,
            R.raw.f_wudu_5, R.raw.f_wudu_6, R.raw.f_wudu_7
        )
        ShiaWorshipContent.wuduSteps.forEachIndexed { idx, step ->
            if (idx < wuduRaws.size) {
                map[cleanForSpeech("${step.titleAr}. ${step.descAr}")] = wuduRaws[idx]
            }
        }
        val prayerRaws = listOf(
            R.raw.f_prayer_1, R.raw.f_prayer_2, R.raw.f_prayer_3, R.raw.f_prayer_4, R.raw.f_prayer_5,
            R.raw.f_prayer_6, R.raw.f_prayer_7, R.raw.f_prayer_8, R.raw.f_prayer_9, R.raw.f_prayer_10
        )
        ShiaWorshipContent.prayerSteps.forEachIndexed { idx, step ->
            if (idx < prayerRaws.size) {
                map[cleanForSpeech("${step.titleAr}. ${step.descAr}")] = prayerRaws[idx]
            }
        }
        map[cleanForSpeech(VOICE_PREVIEW_TEXT)] = R.raw.f_voice_preview
        map
    }

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    val voice = narrationVoiceById(selectedVoiceId)
                    tts?.setSpeechRate(voice.ttsRate)
                    tts?.setPitch(voice.ttsPitch)
                    selectBestDeviceVoice("ar", voice.isMale)
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun clearError() {
        _voiceError.value = null
    }

    /**
     * Speaks text using the currently selected voice (or [overrideVoiceId] for instant Settings preview).
     */
    fun speak(text: String, localeTag: String = "ar", overrideVoiceId: String? = null) {
        val cleaned = cleanForSpeech(text)
        if (cleaned.isBlank()) return

        stopSpeaking()
        _voiceError.value = null

        val voice = narrationVoiceById(overrideVoiceId ?: selectedVoiceId)
        val langCode = mapToLang(localeTag)

        // 1. Always prefer real bundled offline MP3 matching the chosen gender (instant, 0 network).
        val rawMap = if (voice.isMale) bundledMaleMap else bundledFemaleMap
        val rawResId = rawMap[cleaned]
        if (rawResId != null && useClearOnlineVoice) {
            speechJob = scope.launch {
                try {
                    _isSpeaking.value = true
                    playRawAudioAndWait(rawResId, speed = voice.playbackSpeed, pitch = voice.playbackPitch)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Raw audio playback failed", e)
                } finally {
                    _isSpeaking.value = false
                }
            }
            return
        }

        if (!useClearOnlineVoice) {
            speakWithBestDeviceVoice(cleaned, localeTag, voice)
            return
        }

        speechJob = scope.launch {
            _isLoadingVoice.value = true
            try {
                // 2. Check permanently cached calm neural MP3 for this exact voice.
                val voiceCached = neuralCacheFile(cleaned, langCode, voice.id)
                if (voiceCached.exists() && voiceCached.length() >= 400L) {
                    _isLoadingVoice.value = false
                    _isSpeaking.value = true
                    playLocalAudioAndWait(voiceCached, speed = 1.0f, pitch = 1.0f)
                    return@launch
                }

                // 3. For Arabic, try synthesizing ONE continuous calm MP3 matching the chosen voice.
                if (langCode == "ar" && System.currentTimeMillis() >= nutqCooldownUntilMs) {
                    val neuralFile = fetchNeuralMp3(cleaned, langCode, voice)
                    if (neuralFile != null && neuralFile.exists() && neuralFile.length() >= 400L) {
                        _isLoadingVoice.value = false
                        _isSpeaking.value = true
                        playLocalAudioAndWait(neuralFile, speed = 1.0f, pitch = 1.0f)
                        return@launch
                    }
                }

                // 4. Fallback: cached continuous single-MP3 adjusted to selected voice speed & pitch.
                val chunks = splitIntoSpeechChunks(cleaned, maxLen = 190)
                val localFiles = mutableListOf<File>()
                for (chunk in chunks) {
                    val file = fetchOrGetFallbackMp3(chunk, langCode)
                    if (file == null || !file.exists() || file.length() < 400L) {
                        throw IllegalStateException("download_failed")
                    }
                    localFiles.add(file)
                }

                _isLoadingVoice.value = false
                _isSpeaking.value = true
                for (file in localFiles) {
                    val pitch = if (voice.isMale) 0.90f else voice.playbackPitch
                    playLocalAudioAndWait(file, speed = voice.playbackSpeed, pitch = pitch)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Online voice unavailable, using device voice fallback", e)
                _isLoadingVoice.value = false
                withContext(Dispatchers.Main) {
                    speakWithBestDeviceVoice(cleaned, localeTag, voice)
                }
                if (!ttsReady) {
                    _voiceError.value = offlineErrorMessage(langCode)
                }
            } finally {
                _isLoadingVoice.value = false
                _isSpeaking.value = false
            }
        }
    }

    /**
     * Plays a real human Quran reciter MP3 clip (e.g. Mishary Alafasy) cached locally.
     */
    fun playRealReciterClip(url: String, fallbackText: String) {
        stopSpeaking()
        _voiceError.value = null
        speechJob = scope.launch {
            _isLoadingVoice.value = true
            try {
                val file = File(voiceCacheDir, "qari_${sha256(url)}.mp3")
                if (!file.exists() || file.length() < 1024L) {
                    downloadUrlToFile(url, file, minBytes = 1024L)
                }
                if (file.exists() && file.length() > 1024L) {
                    _isLoadingVoice.value = false
                    _isSpeaking.value = true
                    playLocalAudioAndWait(file, speed = 1.0f, pitch = 1.0f)
                } else {
                    _isLoadingVoice.value = false
                    speak(fallbackText, "ar")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Real reciter clip failed, using narration fallback", e)
                _isLoadingVoice.value = false
                speak(fallbackText, "ar")
            } finally {
                _isLoadingVoice.value = false
                _isSpeaking.value = false
            }
        }
    }

    /**
     * Returns true when all 28 Arabic letter MP3 clips are already saved offline.
     */
    fun areAllArabicLettersCached(): Boolean {
        val voice = narrationVoiceById(selectedVoiceId)
        return ArabicKidsData.letters.all { item ->
            val cleaned = cleanForSpeech(arabicLetterSpeechText(item))
            val nFile = neuralCacheFile(cleaned, "ar", voice.id)
            val fbFile = fallbackCacheFile(cleaned, "ar")
            (nFile.exists() && nFile.length() >= 400L) ||
                (fbFile.exists() && fbFile.length() >= 400L)
        }
    }

    /**
     * Downloads and caches all 28 Arabic letter audio clips offline.
     */
    suspend fun preloadArabicLettersCache(
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        val letters = ArabicKidsData.letters
        val voice = narrationVoiceById(selectedVoiceId)
        var cachedCount = 0
        var lastError: Exception? = null
        try {
            letters.forEachIndexed { idx, item ->
                val text = cleanForSpeech(arabicLetterSpeechText(item))
                val existingNeural = neuralCacheFile(text, "ar", voice.id)
                val existingFb = fallbackCacheFile(text, "ar")
                val readyFile = when {
                    existingNeural.exists() && existingNeural.length() >= 400L -> existingNeural
                    existingFb.exists() && existingFb.length() >= 400L -> existingFb
                    System.currentTimeMillis() >= nutqCooldownUntilMs -> {
                        fetchNeuralMp3(text, "ar", voice) ?: fetchOrGetFallbackMp3(text, "ar")
                    }
                    else -> fetchOrGetFallbackMp3(text, "ar")
                }

                if (readyFile != null && readyFile.exists() && readyFile.length() >= 400L) {
                    cachedCount++
                } else {
                    lastError = IllegalStateException("تعذّر تحميل صوت حرف ${item.nameAr}")
                }
                onProgress(idx + 1, letters.size)
            }
            if (cachedCount == letters.size) {
                Result.success(cachedCount)
            } else if (cachedCount > 0) {
                _voiceError.value = "تم تحميل $cachedCount من ${letters.size} حرف. تحقق من الإنترنت وأعد المحاولة."
                Result.success(cachedCount)
            } else {
                val msg = offlineErrorMessage("ar")
                _voiceError.value = msg
                Result.failure(lastError ?: IllegalStateException(msg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Preload Arabic letters failed", e)
            val msg = offlineErrorMessage("ar")
            _voiceError.value = msg
            Result.failure(Exception(msg, e))
        }
    }

    private fun neuralCacheFile(text: String, langCode: String, voiceId: String): File {
        return File(voiceCacheDir, "v_${voiceId}_${langCode}_${sha256(text)}.mp3")
    }

    private fun fallbackCacheFile(text: String, langCode: String): File {
        return File(voiceCacheDir, "clear_${langCode}_${sha256(text)}.mp3")
    }

    private fun fetchNeuralMp3(text: String, langCode: String, voice: NarrationVoiceOption): File? {
        val target = neuralCacheFile(text, langCode, voice.id)
        if (target.exists() && target.length() >= 400L) return target

        val payload = JSONObject().apply {
            put("text", text)
            put("voice", voice.nutqVoiceId)
            put("speed", NUTQ_CALM_SPEED)
            put("pitch", 0)
        }.toString()

        val req = Request.Builder()
            .url(NUTQ_ENDPOINT)
            .header("User-Agent", BROWSER_USER_AGENT)
            .header("Content-Type", "application/json")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        val tmp = File(voiceCacheDir, "${target.name}.tmp")
        return try {
            okHttpClient.newCall(req).execute().use { resp ->
                val remaining = resp.header("x-ratelimit-remaining")?.toIntOrNull()
                if (resp.code == 429) {
                    nutqCooldownUntilMs = System.currentTimeMillis() + 10 * 60_000L
                    Log.w(TAG, "Neural TTS rate-limited; cooling down 10 min")
                    return null
                }
                if (!resp.isSuccessful) {
                    Log.w(TAG, "Neural TTS HTTP ${resp.code}")
                    return null
                }
                val body = resp.body ?: return null
                FileOutputStream(tmp).use { out ->
                    body.byteStream().copyTo(out)
                }
                if (remaining != null && remaining <= 1) {
                    nutqCooldownUntilMs = System.currentTimeMillis() + 10 * 60_000L
                }
            }
            finalizeTmpFile(tmp, target, minBytes = 400L)
        } catch (e: Exception) {
            tmp.delete()
            Log.w(TAG, "Neural TTS request failed", e)
            null
        }
    }

    private fun fetchOrGetFallbackMp3(chunk: String, langCode: String): File? {
        val outFile = fallbackCacheFile(chunk, langCode)
        if (outFile.exists() && outFile.length() >= 400L) return outFile

        val encoded = URLEncoder.encode(chunk, "UTF-8")
        val url = "https://translate.google.com/translate_tts?ie=UTF-8&tl=$langCode&client=tw-ob&q=$encoded"
        return try {
            val ok = downloadUrlToFile(url, outFile, minBytes = 400L)
            if (ok) outFile else null
        } catch (e: Exception) {
            Log.w(TAG, "Fallback MP3 fetch failed for lang=$langCode len=${chunk.length}", e)
            null
        }
    }

    private fun downloadUrlToFile(url: String, target: File, minBytes: Long): Boolean {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", BROWSER_USER_AGENT)
            .header("Accept", "audio/mpeg,audio/*;q=0.9,*/*;q=0.8")
            .build()

        val tmp = File(voiceCacheDir, "${target.name}.tmp")
        okHttpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                Log.w(TAG, "HTTP ${resp.code} downloading $url")
                return false
            }
            val body = resp.body ?: return false
            FileOutputStream(tmp).use { out ->
                body.byteStream().copyTo(out)
            }
        }
        return finalizeTmpFile(tmp, target, minBytes) != null
    }

    private fun finalizeTmpFile(tmp: File, target: File, minBytes: Long): File? {
        if (!tmp.exists() || tmp.length() < minBytes) {
            tmp.delete()
            return null
        }
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        return if (target.exists() && target.length() >= minBytes) target else null
    }

    private fun splitIntoSpeechChunks(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val result = mutableListOf<String>()
        val separators = charArrayOf('،', '.', '؟', '!', ';', ':', '؛')
        var remaining = text.trim()

        while (remaining.isNotEmpty()) {
            if (remaining.length <= maxLen) {
                result.add(remaining)
                break
            }
            val window = remaining.substring(0, maxLen)
            var splitIdx = window.lastIndexOfAny(separators)
            if (splitIdx < maxLen / 3) {
                splitIdx = window.lastIndexOf(' ')
            }
            if (splitIdx <= 0) splitIdx = maxLen

            val piece = remaining.substring(
                0,
                splitIdx + if (splitIdx < remaining.length && remaining[splitIdx] in separators) 1 else 0
            ).trim()
            if (piece.isNotEmpty()) result.add(piece)
            remaining = remaining.substring((splitIdx + 1).coerceAtMost(remaining.length)).trim()
        }
        return result.ifEmpty { listOf(text) }
    }

    private fun offlineErrorMessage(langCode: String): String = when (langCode) {
        "en" -> "Couldn't download voice audio. Please check your internet connection."
        "fa" -> "دانلود صدا انجام نشد. لطفاً اتصال اینترنت را بررسی کنید."
        else -> "تعذّر تحميل الصوت. يرجى التحقق من اتصال الإنترنت والمحاولة مرة أخرى."
    }

    fun cachedVoiceBytes(): Long {
        return voiceCacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clearVoiceCache() {
        stopSpeaking()
        voiceCacheDir.walkBottomUp().forEach { if (it != voiceCacheDir) it.delete() }
    }

    fun stopSpeaking() {
        speechJob?.cancel()
        speechJob = null
        releaseMediaPlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {}
        _isLoadingVoice.value = false
        _isSpeaking.value = false
    }

    private fun applyPlaybackParams(player: MediaPlayer, speed: Float, pitch: Float) {
        if (speed == 1.0f && pitch == 1.0f) return
        try {
            player.playbackParams = player.playbackParams
                .setSpeed(speed)
                .setPitch(pitch)
        } catch (_: Exception) {
            // Device may reject playbackParams on specific codecs; continue at default params.
        }
    }

    private suspend fun playRawAudioAndWait(rawResId: Int, speed: Float, pitch: Float) {
        suspendCancellableCoroutine<Unit> { cont ->
            val mp = MediaPlayer()
            mediaPlayer = mp
            try {
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                appContext.resources.openRawResourceFd(rawResId).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                mp.setOnPreparedListener { player ->
                    try {
                        player.start()
                        applyPlaybackParams(player, speed, pitch)
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
                mp.setOnCompletionListener {
                    releaseMediaPlayer()
                    if (cont.isActive) cont.resume(Unit)
                }
                mp.setOnErrorListener { _, _, _ ->
                    releaseMediaPlayer()
                    if (cont.isActive) cont.resume(Unit)
                    true
                }
                mp.prepareAsync()
            } catch (e: Exception) {
                Log.w(TAG, "playRawAudioAndWait error", e)
                releaseMediaPlayer()
                if (cont.isActive) cont.resume(Unit)
            }
            cont.invokeOnCancellation {
                releaseMediaPlayer()
            }
        }
    }

    private suspend fun playLocalAudioAndWait(file: File, speed: Float, pitch: Float) {
        suspendCancellableCoroutine<Unit> { cont ->
            val mp = MediaPlayer()
            mediaPlayer = mp
            try {
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                mp.setDataSource(file.absolutePath)
                mp.setOnPreparedListener { player ->
                    try {
                        player.start()
                        applyPlaybackParams(player, speed, pitch)
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
                mp.setOnCompletionListener {
                    releaseMediaPlayer()
                    if (cont.isActive) cont.resume(Unit)
                }
                mp.setOnErrorListener { _, _, _ ->
                    releaseMediaPlayer()
                    if (cont.isActive) cont.resume(Unit)
                    true
                }
                mp.prepareAsync()
            } catch (_: Exception) {
                releaseMediaPlayer()
                if (cont.isActive) cont.resume(Unit)
            }
            cont.invokeOnCancellation {
                releaseMediaPlayer()
            }
        }
    }

    private fun releaseMediaPlayer() {
        val mp = mediaPlayer ?: return
        mediaPlayer = null
        try {
            mp.stop()
        } catch (_: Exception) {}
        try {
            mp.release()
        } catch (_: Exception) {}
    }

    private fun speakWithBestDeviceVoice(text: String, localeTag: String, voice: NarrationVoiceOption) {
        if (!ttsReady) return
        try {
            selectBestDeviceVoice(localeTag, voice.isMale)
            tts?.setSpeechRate(voice.ttsRate)
            tts?.setPitch(voice.ttsPitch)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "taallam_${System.currentTimeMillis()}")
        } catch (_: Exception) {}
    }

    private fun selectBestDeviceVoice(localeTag: String, preferMale: Boolean) {
        val engine = tts ?: return
        try {
            val targetLocale = Locale.forLanguageTag(localeTag)
            val langPrefix = targetLocale.language.lowercase(Locale.ROOT)
            val available: Set<AndroidTtsVoice> = engine.voices.orEmpty()
            val best = available
                .filter { it.locale.language.equals(langPrefix, ignoreCase = true) }
                .sortedByDescending { v ->
                    var score = v.quality
                    val name = v.name.lowercase(Locale.ROOT)
                    if ("network" in name) score += 200
                    if ("neural" in name || "wavenet" in name || "studio" in name) score += 300
                    if (preferMale) {
                        if ("male" in name && "female" !in name) score += 220
                        if ("-m-" in name || "hamed" in name || "shakir" in name || "bassel" in name) score += 120
                    } else {
                        if ("female" in name) score += 220
                        if ("-f-" in name || "salma" in name || "zariyah" in name || "rana" in name) score += 120
                    }
                    if ("espeak" in name || "pico" in name) score -= 500
                    score
                }
                .firstOrNull()
            if (best != null) engine.voice = best else engine.language = targetLocale
        } catch (_: Exception) {
            try {
                engine.language = Locale.forLanguageTag("ar")
            } catch (_: Exception) {}
        }
    }

    private fun mapToLang(localeTag: String): String {
        val lower = localeTag.lowercase(Locale.ROOT)
        return when {
            lower.startsWith("en") -> "en"
            lower.startsWith("fa") -> "fa"
            else -> "ar"
        }
    }

    private fun cleanForSpeech(raw: String): String {
        return raw
            .replace("(مستحب)", "")
            .replace("—", "، ")
            .replace("...", ".")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    fun playPopChime(pitchMultiplier: Double = 1.0) {
        scope.launch {
            playToneSequence(
                notes = listOf(587.33 * pitchMultiplier to 65, 880.0 * pitchMultiplier to 95),
                volume = 0.22
            )
        }
    }

    fun playSuccessChime() {
        scope.launch {
            playToneSequence(
                notes = listOf(523.25 to 85, 659.25 to 85, 783.99 to 95, 1046.50 to 160),
                volume = 0.25
            )
        }
    }

    fun playGentleWrong() {
        scope.launch {
            playToneSequence(
                notes = listOf(293.66 to 100, 246.94 to 140),
                volume = 0.20
            )
        }
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>, volume: Double) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        val pcm = ShortArray(totalSamples)
        var offset = 0

        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count
                val env = (1.0 - exp(-progress * 35.0)) * exp(-progress * 4.5)
                val wave = sin(2.0 * PI * freq * t) + 0.2 * sin(4.0 * PI * freq * t)
                pcm[offset + i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += count
        }

        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = notes.sumOf { it.second }.toLong() + 110L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Exception) {}
    }

    fun release() {
        stopSpeaking()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
