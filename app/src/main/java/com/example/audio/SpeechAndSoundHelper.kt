package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Log
import com.example.data.model.ArabicKidsData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "GeminiLiveVoice"
private const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
private const val TTS_TIMEOUT_MS = 28_000L

data class TeacherVoiceOption(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val labelFa: String
)

val AvailableTeacherVoices = listOf(
    TeacherVoiceOption("Kore", "معلمة دافئة وواضحة (Kore)", "Warm Clear Teacher (Kore)", "معلم گرم و واضح (Kore)"),
    TeacherVoiceOption("Aoede", "صوت تعليمي مشرق (Aoede)", "Bright Friendly Voice (Aoede)", "صدای شاد آموزشی (Aoede)"),
    TeacherVoiceOption("Puck", "صوت مرح للأطفال (Puck)", "Playful Kids Voice (Puck)", "صدای کودکانه و شاد (Puck)"),
    TeacherVoiceOption("Charon", "معلم هادئ ووقور (Charon)", "Calm Wise Teacher (Charon)", "معلم آرام و متین (Charon)"),
    TeacherVoiceOption("Fenrir", "معلم واضح وقوي (Fenrir)", "Clear Strong Teacher (Fenrir)", "معلم رسا و قوی (Fenrir)")
)

/**
 * Live human-quality teacher voice engine powered by Firebase AI Logic Gemini TTS
 * (`gemini-3.1-flash-tts-preview`), with permanent local WAV/MP3 caching so every
 * Arabic letter, word, and Shia Wudu/Prayer step plays instantaneously offline on repeat taps.
 *
 * Also plays real Quranic reciter MP3s for Quranic verses/Bismillah in the Worship guide.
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

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isLoadingVoice = MutableStateFlow(false)
    val isLoadingVoice: StateFlow<Boolean> = _isLoadingVoice.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    var useNaturalLiveVoice: Boolean = true
    var selectedTeacherVoice: String = "Kore"
        set(value) {
            if (field != value) {
                field = value
                modelCache.clear()
            }
        }

    // Lazily created per selected voice so Firebase.ai is never evaluated eagerly on startup.
    private val modelCache = mutableMapOf<String, GenerativeModel>()

    @OptIn(PublicPreviewAPI::class)
    private fun getOrCreateTtsModel(voiceName: String): GenerativeModel {
        return modelCache.getOrPut(voiceName) {
            val cfg = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice(voiceName))
            }
            Firebase.ai.generativeModel(
                modelName = TTS_MODEL_NAME,
                generationConfig = cfg
            )
        }
    }

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    tts?.setSpeechRate(0.90f)
                    tts?.setPitch(1.0f)
                    selectBestDeviceVoice("ar")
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
     * Speaks text with Gemini live human teacher voice (cached locally as WAV/MP3).
     */
    fun speak(text: String, localeTag: String = "ar") {
        val cleaned = cleanForSpeech(text)
        if (cleaned.isBlank()) return

        stopSpeaking()
        _voiceError.value = null

        if (!useNaturalLiveVoice) {
            speakWithBestDeviceVoice(cleaned, localeTag)
            return
        }

        val voiceName = selectedTeacherVoice
        val langCode = mapToLang(localeTag)

        speechJob = scope.launch {
            _isLoadingVoice.value = true
            try {
                val cachedFile = findCachedGeminiFile(cleaned, langCode, voiceName)
                if (cachedFile != null) {
                    _isLoadingVoice.value = false
                    _isSpeaking.value = true
                    playLocalAudioAndWait(cachedFile)
                    return@launch
                }

                val generatedFile = synthesizeWithGeminiAndCache(cleaned, langCode, voiceName)
                if (generatedFile != null && generatedFile.exists() && generatedFile.length() > 512L) {
                    _isLoadingVoice.value = false
                    _isSpeaking.value = true
                    playLocalAudioAndWait(generatedFile)
                } else {
                    _isLoadingVoice.value = false
                    _voiceError.value = genericErrorMessage(langCode)
                    withContext(Dispatchers.Main) {
                        speakWithBestDeviceVoice(cleaned, localeTag)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini TTS request timed out", e)
                _isLoadingVoice.value = false
                _voiceError.value = timeoutMessage(langCode)
                withContext(Dispatchers.Main) {
                    speakWithBestDeviceVoice(cleaned, localeTag)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed", e)
                _isLoadingVoice.value = false
                _voiceError.value = if (isQuotaError(e)) {
                    quotaMessage(langCode)
                } else {
                    genericErrorMessage(langCode)
                }
                withContext(Dispatchers.Main) {
                    speakWithBestDeviceVoice(cleaned, localeTag)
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
                    val req = Request.Builder().url(url).build()
                    okHttpClient.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            resp.body?.let { body ->
                                val tmp = File(voiceCacheDir, "${file.name}.tmp")
                                FileOutputStream(tmp).use { out -> body.byteStream().copyTo(out) }
                                tmp.renameTo(file)
                            }
                        }
                    }
                }
                if (file.exists() && file.length() > 1024L) {
                    _isLoadingVoice.value = false
                    _isSpeaking.value = true
                    playLocalAudioAndWait(file)
                } else {
                    _isLoadingVoice.value = false
                    speak(fallbackText, "ar")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Real reciter clip failed", e)
                _isLoadingVoice.value = false
                speak(fallbackText, "ar")
            } finally {
                _isLoadingVoice.value = false
                _isSpeaking.value = false
            }
        }
    }

    /**
     * Pre-generates & caches all 28 Arabic letter audio clips with Gemini live human voice
     * so kids get instant, joyful, studio-grade offline playback on every tap!
     */
    suspend fun preloadArabicLettersCache(
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        val letters = ArabicKidsData.letters
        val voiceName = selectedTeacherVoice
        var cachedCount = 0
        try {
            letters.forEachIndexed { idx, item ->
                val text = cleanForSpeech("${item.nameAr}، ${item.exampleAr}")
                val existing = findCachedGeminiFile(text, "ar", voiceName)
                if (existing != null) {
                    cachedCount++
                } else {
                    val created = synthesizeWithGeminiAndCache(text, "ar", voiceName)
                    if (created != null && created.exists() && created.length() > 512L) {
                        cachedCount++
                    }
                }
                onProgress(idx + 1, letters.size)
            }
            Result.success(cachedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Preload Arabic letters failed", e)
            val msg = if (isQuotaError(e)) quotaMessage("ar") else genericErrorMessage("ar")
            Result.failure(Exception(msg, e))
        }
    }

    private fun isQuotaError(e: Throwable): Boolean {
        if (e is QuotaExceededException) return true
        val msg = e.message.orEmpty().lowercase(Locale.ROOT)
        return "quota" in msg || "429" in msg || "resource_exhausted" in msg ||
            "resource exhausted" in msg || "billing" in msg
    }

    private fun quotaMessage(langCode: String): String = when (langCode) {
        "en" -> "Free live voice quota reached. Playing device voice temporarily — try again later or enable billing."
        "fa" -> "سهمیه رایگان صدای زنده موقتاً تمام شد. فعلاً با صدای دستگاه پخش می‌شود."
        else -> "انتهت الحصة المجانية للصوت الحي مؤقتاً. يتم التشغيل بصوت الجهاز حالياً — حاول لاحقاً أو فعّل الفوترة."
    }

    private fun timeoutMessage(langCode: String): String = when (langCode) {
        "en" -> "Live voice timed out. Playing device voice temporarily."
        "fa" -> "زمان بارگذاری صدای زنده تمام شد. موقتاً از صدای دستگاه استفاده می‌شود."
        else -> "انتهت مهلة تحميل الصوت الحي. يتم التشغيل بصوت الجهاز مؤقتاً."
    }

    private fun genericErrorMessage(langCode: String): String = when (langCode) {
        "en" -> "Live voice unavailable right now. Playing device voice temporarily."
        "fa" -> "صدای زنده فعلاً در دسترس نیست. موقتاً با صدای دستگاه پخش می‌شود."
        else -> "تعذّر تشغيل الصوت الحي حالياً. يتم التشغيل بصوت الجهاز مؤقتاً."
    }

    private fun cacheBaseKey(text: String, langCode: String, voiceName: String): String {
        return "gemini_${voiceName}_${langCode}_${sha256(text)}"
    }

    private fun findCachedGeminiFile(text: String, langCode: String, voiceName: String): File? {
        val base = cacheBaseKey(text, langCode, voiceName)
        return listOf("wav", "mp3", "ogg")
            .map { File(voiceCacheDir, "$base.$it") }
            .firstOrNull { it.exists() && it.length() > 512L }
    }

    private suspend fun synthesizeWithGeminiAndCache(
        text: String,
        langCode: String,
        voiceName: String
    ): File? {
        val instruction = when (langCode) {
            "en" -> "Read the following clearly in a warm, friendly, natural teacher voice for kids. Do not add extra words:\n$text"
            "fa" -> "متن زیر را با صدای گرم، طبیعی و واضح معلم برای کودکان بخوان. کلمه اضافه‌ای اضافه نکن:\n$text"
            else -> "اقرأ النص التالي بصوت معلم بشري دافئ وطبيعي وواضح جداً ومحبب للأطفال، بدون إضافة أي كلمات أخرى:\n$text"
        }

        val response = withTimeout(TTS_TIMEOUT_MS) {
            getOrCreateTtsModel(voiceName).generateContent(instruction)
        }

        val audioParts = response.candidates.firstOrNull()?.content?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.filter { it.mimeType.startsWith("audio", ignoreCase = true) }
            .orEmpty()

        if (audioParts.isEmpty()) {
            Log.w(TAG, "Gemini TTS returned no audio parts for text length=${text.length}")
            return null
        }

        val mime = audioParts.first().mimeType.lowercase(Locale.ROOT)
        val combinedBytes = if (audioParts.size == 1) {
            audioParts.first().inlineData
        } else {
            ByteArrayOutputStream().apply {
                audioParts.forEach { write(it.inlineData) }
            }.toByteArray()
        }

        if (combinedBytes.isEmpty()) return null

        val base = cacheBaseKey(text, langCode, voiceName)
        val (finalBytes, ext) = when {
            mime.contains("mpeg") || mime.contains("mp3") -> combinedBytes to "mp3"
            mime.contains("ogg") -> combinedBytes to "ogg"
            mime.contains("wav") -> combinedBytes to "wav"
            else -> {
                // Gemini typically returns raw 24kHz 16-bit mono linear PCM (audio/L16 or audio/pcm).
                val sampleRate = Regex("rate=(\\d+)").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
                wrapPcm16MonoAsWav(combinedBytes, sampleRate) to "wav"
            }
        }

        val outFile = File(voiceCacheDir, "$base.$ext")
        val tmp = File(voiceCacheDir, "${outFile.name}.tmp")
        FileOutputStream(tmp).use { it.write(finalBytes) }
        tmp.renameTo(outFile)
        return outFile
    }

    /**
     * Wraps raw little-endian 16-bit mono PCM bytes with a standard 44-byte RIFF/WAV header
     * so Android MediaPlayer plays it cleanly and seekably.
     */
    private fun wrapPcm16MonoAsWav(pcm: ByteArray, sampleRate: Int): ByteArray {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcm.size
        val totalSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1.toShort()) // AudioFormat = 1 (PCM)
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return header + pcm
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

    private suspend fun playLocalAudioAndWait(file: File) {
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

    private fun speakWithBestDeviceVoice(text: String, localeTag: String) {
        if (!ttsReady) return
        try {
            selectBestDeviceVoice(localeTag)
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(1.02f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "taallam_${System.currentTimeMillis()}")
        } catch (_: Exception) {}
    }

    private fun selectBestDeviceVoice(localeTag: String) {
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
