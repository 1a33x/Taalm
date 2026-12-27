package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import com.example.data.local.AyahEntity
import com.example.data.remote.QuranApiService
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class RepeatMode { OFF, ONE, THREE, ALL }

data class AudioPlaybackState(
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null,
    val reciterId: String = "ar.alafasy",
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isOfflineFile: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val repeatRemaining: Int = 1,
    val speed: Float = 1.0f,
    val error: String? = null
)

class QuranAudioPlayer(private val repository: QuranRepository) {
    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<AyahEntity> = emptyList()
    private var currentIndex: Int = -1
    private var currentReciterId: String = "ar.alafasy"
    private var repeatCounter: Int = 0

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    var onAyahChanged: ((surahNumber: Int, ayahNumber: Int) -> Unit)? = null

    fun playSurahFrom(
        surahNumber: Int,
        ayahs: List<AyahEntity>,
        startAyahNumber: Int,
        reciterId: String
    ) {
        if (ayahs.isEmpty()) return
        playlist = ayahs
        currentReciterId = reciterId
        currentIndex = ayahs.indexOfFirst { it.numberInSurah == startAyahNumber }.coerceAtLeast(0)
        repeatCounter = 0
        playCurrentIndex()
    }

    private fun playCurrentIndex() {
        val ayah = playlist.getOrNull(currentIndex) ?: return
        releasePlayer()

        val localFile = repository.localAudioFile(currentReciterId, ayah.globalNumber)
        val useOffline = localFile.exists() && localFile.length() > 1024
        val source = if (useOffline) localFile.absolutePath else QuranApiService.audioUrl(
            currentReciterId,
            ayah.globalNumber
        )

        _state.update {
            it.copy(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.numberInSurah,
                reciterId = currentReciterId,
                isLoading = true,
                isPlaying = false,
                isOfflineFile = useOffline,
                error = null
            )
        }
        onAyahChanged?.invoke(ayah.surahNumber, ayah.numberInSurah)

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { player ->
                    applySpeed(player, _state.value.speed)
                    player.start()
                    _state.update { it.copy(isLoading = false, isPlaying = true, error = null) }
                }
                setOnCompletionListener {
                    handleTrackCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            error = "تعذّر تشغيل الصوت. تحقق من الاتصال أو حمّل السورة."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    error = e.localizedMessage ?: "خطأ في تشغيل الصوت"
                )
            }
        }
    }

    private fun handleTrackCompleted() {
        val mode = _state.value.repeatMode
        when (mode) {
            RepeatMode.ONE -> {
                playCurrentIndex()
            }
            RepeatMode.THREE -> {
                repeatCounter++
                if (repeatCounter < 3) {
                    playCurrentIndex()
                } else {
                    repeatCounter = 0
                    advanceNext(stopAtEnd = false)
                }
            }
            RepeatMode.ALL -> {
                advanceNext(stopAtEnd = false)
            }
            RepeatMode.OFF -> {
                _state.update { it.copy(isPlaying = false) }
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            if (_state.value.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else if (!_state.value.isLoading) {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
            }
        } else if (playlist.isNotEmpty() && currentIndex in playlist.indices) {
            playCurrentIndex()
        }
    }

    fun nextAyah() {
        repeatCounter = 0
        advanceNext(stopAtEnd = true)
    }

    private fun advanceNext(stopAtEnd: Boolean) {
        if (playlist.isEmpty()) return
        if (currentIndex + 1 < playlist.size) {
            currentIndex++
            playCurrentIndex()
        } else if (!stopAtEnd) {
            _state.update { it.copy(isPlaying = false) }
        }
    }

    fun prevAyah() {
        if (playlist.isEmpty()) return
        repeatCounter = 0
        if (currentIndex > 0) {
            currentIndex--
            playCurrentIndex()
        }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.THREE
            RepeatMode.THREE -> RepeatMode.OFF
            RepeatMode.OFF -> RepeatMode.ALL
        }
        repeatCounter = 0
        _state.update { it.copy(repeatMode = next) }
    }

    fun cycleSpeed() {
        val nextSpeed = when (_state.value.speed) {
            0.75f -> 1.0f
            1.0f -> 1.25f
            1.25f -> 1.5f
            else -> 0.75f
        }
        _state.update { it.copy(speed = nextSpeed) }
        mediaPlayer?.let { if (it.isPlaying) applySpeed(it, nextSpeed) }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                player.playbackParams = player.playbackParams.setSpeed(speed)
            } catch (_: Exception) {
                // Some devices reject speed change before buffering completes
            }
        }
    }

    fun stop() {
        releasePlayer()
        _state.update { it.copy(isPlaying = false, isLoading = false, ayahNumber = null, surahNumber = null) }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }
}
