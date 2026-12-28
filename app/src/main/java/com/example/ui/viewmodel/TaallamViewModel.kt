package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioPlaybackState
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.QuizScoreEntity
import com.example.data.local.SurahEntity
import com.example.data.local.UserPrefs
import com.example.data.repository.SurahLoadResult
import com.example.i18n.AppLanguage
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val surah: SurahEntity? = null,
    val ayahs: List<AyahEntity> = emptyList(),
    val isLoading: Boolean = false,
    val fromOfflineCache: Boolean = false,
    val error: String? = null,
    val isDownloadingAudio: Boolean = false,
    val downloadProgress: Int = 0,
    val downloadTotal: Int = 0,
    val downloadMessage: String? = null
)

class TaallamViewModel(
    app: Application,
    private val container: AppContainer
) : AndroidViewModel(app) {

    val userPrefs: StateFlow<UserPrefs> = container.preferences.prefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefs())

    val surahs: StateFlow<List<SurahEntity>> = container.quranRepository.surahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = container.quranRepository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedAudio: StateFlow<List<DownloadedAudioEntity>> = container.quranRepository.downloadedAudio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentScores: StateFlow<List<QuizScoreEntity>> = container.quranRepository.recentQuizScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = container.audioPlayer.state

    private val _readerState = MutableStateFlow(ReaderUiState())
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _cachedAudioBytes = MutableStateFlow(0L)
    val cachedAudioBytes: StateFlow<Long> = _cachedAudioBytes.asStateFlow()

    private val _cachedAyahsForQuiz = MutableStateFlow<List<AyahEntity>>(emptyList())
    val cachedAyahsForQuiz: StateFlow<List<AyahEntity>> = _cachedAyahsForQuiz.asStateFlow()

    val isSpeaking: StateFlow<Boolean> = container.speechAndSound.isSpeaking
    val isLoadingVoice: StateFlow<Boolean> = container.speechAndSound.isLoadingVoice
    val voiceError: StateFlow<String?> = container.speechAndSound.voiceError

    private val _voicePreloadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val voicePreloadProgress: StateFlow<Pair<Int, Int>?> = _voicePreloadProgress.asStateFlow()

    private val _voicePreloadDone = MutableStateFlow(false)
    val voicePreloadDone: StateFlow<Boolean> = _voicePreloadDone.asStateFlow()

    init {
        container.audioPlayer.onAyahChanged = { surahNum, ayahNum ->
            viewModelScope.launch {
                container.preferences.setLastRead(surahNum, ayahNum)
            }
        }
        viewModelScope.launch {
            userPrefs.collect { p ->
                container.speechAndSound.useClearOnlineVoice = p.useNaturalVoice
                container.speechAndSound.selectedVoiceId = p.teacherVoiceName
            }
        }
        viewModelScope.launch {
            container.quranRepository.ensureSeeded()
            refreshCachedStorageAndQuizPool()
        }
    }

    fun refreshCachedStorageAndQuizPool() {
        viewModelScope.launch {
            _cachedAudioBytes.value = container.quranRepository.totalCachedAudioBytes() +
                container.speechAndSound.cachedVoiceBytes()
            _cachedAyahsForQuiz.value = container.quranRepository.getAllCachedAyahs()
            _voicePreloadDone.value = container.speechAndSound.areAllArabicLettersCached()
        }
    }

    fun clearDownloadMessage() {
        _readerState.update { it.copy(downloadMessage = null) }
    }

    fun openSurah(surah: SurahEntity, forceRefresh: Boolean = false) {
        _readerState.value = ReaderUiState(surah = surah, isLoading = true)
        viewModelScope.launch {
            container.preferences.setLastRead(surah.number, 1)
            when (val res = container.quranRepository.fetchSurahIfNeeded(surah.number, forceRefresh)) {
                is SurahLoadResult.Success -> {
                    _readerState.update {
                        it.copy(
                            ayahs = res.ayahs,
                            isLoading = false,
                            fromOfflineCache = res.fromOfflineCache,
                            error = null
                        )
                    }
                    refreshCachedStorageAndQuizPool()
                }
                is SurahLoadResult.Error -> {
                    _readerState.update {
                        it.copy(
                            ayahs = res.cachedAyahs,
                            isLoading = false,
                            fromOfflineCache = res.cachedAyahs.isNotEmpty(),
                            error = res.message
                        )
                    }
                }
            }
        }
    }

    fun playAyah(ayahNumber: Int) {
        val state = _readerState.value
        val surah = state.surah ?: return
        val reciter = userPrefs.value.reciterId
        container.audioPlayer.playSurahFrom(surah.number, state.ayahs, ayahNumber, reciter)
    }

    fun togglePlayPause() = container.audioPlayer.togglePlayPause()
    fun nextAyah() = container.audioPlayer.nextAyah()
    fun prevAyah() = container.audioPlayer.prevAyah()
    fun cycleRepeatMode() = container.audioPlayer.cycleRepeatMode()
    fun cycleSpeed() = container.audioPlayer.cycleSpeed()
    fun stopAudio() = container.audioPlayer.stop()

    fun downloadCurrentSurahAudio() {
        val state = _readerState.value
        val surah = state.surah ?: return
        if (state.ayahs.isEmpty() || state.isDownloadingAudio) return
        val reciter = userPrefs.value.reciterId

        _readerState.update {
            it.copy(
                isDownloadingAudio = true,
                downloadProgress = 0,
                downloadTotal = state.ayahs.size,
                downloadMessage = null
            )
        }

        viewModelScope.launch {
            val result = container.quranRepository.downloadSurahAudio(
                reciterId = reciter,
                surahNumber = surah.number,
                ayahs = state.ayahs
            ) { done, total ->
                _readerState.update { it.copy(downloadProgress = done, downloadTotal = total) }
            }
            refreshCachedStorageAndQuizPool()
            _readerState.update {
                it.copy(
                    isDownloadingAudio = false,
                    downloadMessage = if (result.isSuccess) "ok" else (result.exceptionOrNull()?.localizedMessage ?: "error")
                )
            }
        }
    }

    fun deleteSurahAudio(reciterId: String, surahNumber: Int) {
        viewModelScope.launch {
            container.quranRepository.deleteSurahAudio(reciterId, surahNumber)
            refreshCachedStorageAndQuizPool()
        }
    }

    fun clearAllAudio() {
        viewModelScope.launch {
            container.audioPlayer.stop()
            container.speechAndSound.clearVoiceCache()
            container.quranRepository.clearAllAudio()
            _voicePreloadDone.value = false
            refreshCachedStorageAndQuizPool()
        }
    }

    fun toggleBookmark(surah: SurahEntity, ayah: AyahEntity, isBookmarked: Boolean) {
        viewModelScope.launch {
            container.quranRepository.toggleBookmark(
                surahNumber = surah.number,
                ayahNumber = ayah.numberInSurah,
                surahNameArabic = surah.nameArabic,
                snippet = ayah.arabicText,
                currentlyBookmarked = isBookmarked
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.preferences.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { container.preferences.setLanguage(language) }
    }

    fun setReciter(reciterId: String) {
        viewModelScope.launch { container.preferences.setReciter(reciterId) }
    }

    fun setFontSizeScale(scale: Float) {
        viewModelScope.launch { container.preferences.setFontSizeScale(scale) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            container.preferences.setReminder(enabled, hour, minute)
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(getApplication(), hour, minute)
            } else {
                ReminderScheduler.cancelDailyReminder(getApplication())
            }
        }
    }

    fun sendTestNotification() {
        ReminderScheduler.showReminderNotification(getApplication())
    }

    // Worship & Kids Audio/Progress helpers
    fun speak(text: String, localeTag: String = "ar", overrideVoiceId: String? = null) =
        container.speechAndSound.speak(text, localeTag, overrideVoiceId)
    fun playRealReciterClip(url: String, fallbackText: String) = container.speechAndSound.playRealReciterClip(url, fallbackText)
    fun stopSpeaking() = container.speechAndSound.stopSpeaking()
    fun setUseNaturalVoice(enabled: Boolean) {
        container.speechAndSound.useClearOnlineVoice = enabled
        viewModelScope.launch { container.preferences.setUseNaturalVoice(enabled) }
    }
    fun setNarrationVoice(voiceId: String) {
        container.speechAndSound.selectedVoiceId = voiceId
        viewModelScope.launch { container.preferences.setTeacherVoiceName(voiceId) }
    }
    fun clearVoiceError() = container.speechAndSound.clearError()
    fun preloadArabicVoices() {
        if (_voicePreloadProgress.value != null) return
        viewModelScope.launch {
            _voicePreloadProgress.value = 0 to 28
            val res = container.speechAndSound.preloadArabicLettersCache { done, total ->
                _voicePreloadProgress.value = done to total
            }
            _voicePreloadProgress.value = null
            val allDone = container.speechAndSound.areAllArabicLettersCached()
            _voicePreloadDone.value = allDone
            if (allDone || (res.isSuccess && (res.getOrNull() ?: 0) == 28)) {
                playSuccessChime()
            }
            refreshCachedStorageAndQuizPool()
        }
    }
    fun playPopChime(pitch: Double = 1.0) = container.speechAndSound.playPopChime(pitch)
    fun playSuccessChime() = container.speechAndSound.playSuccessChime()
    fun playGentleWrong() = container.speechAndSound.playGentleWrong()

    fun markWuduStep(stepIndex: Int) {
        playSuccessChime()
        viewModelScope.launch { container.preferences.markWuduStep(stepIndex) }
    }

    fun resetWudu() {
        viewModelScope.launch { container.preferences.resetWuduProgress() }
    }

    fun markPrayerStep(stepIndex: Int) {
        playSuccessChime()
        viewModelScope.launch { container.preferences.markPrayerStep(stepIndex) }
    }

    fun resetPrayer() {
        viewModelScope.launch { container.preferences.resetPrayerProgress() }
    }

    fun markLetterPracticed(letter: String) {
        viewModelScope.launch { container.preferences.markLetterPracticed(letter) }
    }

    fun awardStars(delta: Int, streak: Int = 0) {
        viewModelScope.launch { container.preferences.addStars(delta, streak) }
    }

    fun saveQuizResult(mode: String, score: Int, total: Int, bestStreak: Int) {
        val stars = score * 2 + if (score == total && total > 0) 3 else 0
        viewModelScope.launch {
            container.quranRepository.recordQuizScore(mode, score, total, stars)
            container.preferences.addStars(stars, bestStreak)
        }
    }

    class Factory(
        private val app: Application,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaallamViewModel(app, container) as T
        }
    }
}
