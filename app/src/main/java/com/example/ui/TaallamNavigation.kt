package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.VOICE_PREVIEW_TEXT
import com.example.data.local.SurahEntity
import com.example.data.model.AdhkarSectionTab
import com.example.data.model.AhlulbaytSectionTab
import com.example.i18n.LocalAppStrings
import com.example.ui.screens.AdhkarAndFiqhScreen
import com.example.ui.screens.AhlulbaytAndProphetsScreen
import com.example.ui.screens.ArabicKidsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.WorshipKidsScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.TaallamViewModel

enum class MainTab { HOME, QURAN, WORSHIP, ARABIC, QUIZ }

@Composable
fun TaallamMainApp(
    viewModel: TaallamViewModel,
    onReplaySplash: () -> Unit
) {
    val strings = LocalAppStrings.current
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val recentScores by viewModel.recentScores.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val cachedAudioBytes by viewModel.cachedAudioBytes.collectAsStateWithLifecycle()
    val cachedAyahsForQuiz by viewModel.cachedAyahsForQuiz.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isLoadingVoice by viewModel.isLoadingVoice.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceError.collectAsStateWithLifecycle()
    val voicePreloadProgress by viewModel.voicePreloadProgress.collectAsStateWithLifecycle()
    val voicePreloadDone by viewModel.voicePreloadDone.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var inReader by rememberSaveable { mutableStateOf(false) }
    var inSettings by rememberSaveable { mutableStateOf(false) }
    var inAdhkar by rememberSaveable { mutableStateOf(false) }
    var adhkarInitialTab by rememberSaveable { mutableStateOf(AdhkarSectionTab.MORNING_EVENING) }
    var inAhlulbayt by rememberSaveable { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(voiceError, inSettings, inReader, inAdhkar, inAhlulbayt) {
        val msg = voiceError
        if (!msg.isNullOrBlank()) {
            viewModel.clearVoiceError()
            if (inSettings || inReader || inAdhkar || inAhlulbayt) {
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
            } else {
                snackbarHostState.showSnackbar(
                    message = msg,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val openSurahReader: (SurahEntity) -> Unit = { surah ->
        viewModel.openSurah(surah)
        inSettings = false
        inReader = true
    }

    if (inSettings) {
        SettingsScreen(
            prefs = prefs,
            cachedAudioBytes = cachedAudioBytes,
            onBack = { inSettings = false },
            onSelectLanguage = viewModel::setLanguage,
            onSelectTheme = viewModel::setThemeMode,
            onSelectReciter = viewModel::setReciter,
            onToggleNaturalVoice = viewModel::setUseNaturalVoice,
            onSelectNarrationVoice = viewModel::setNarrationVoice,
            onPreviewNarrationVoice = { voiceId ->
                viewModel.speak(VOICE_PREVIEW_TEXT, "ar", overrideVoiceId = voiceId)
            },
            onUpdateReminder = viewModel::setReminder,
            onSendTestNotification = viewModel::sendTestNotification,
            onClearAllAudio = viewModel::clearAllAudio,
            onReplaySplash = {
                inSettings = false
                onReplaySplash()
            }
        )
        return
    }

    if (inAdhkar) {
        AdhkarAndFiqhScreen(
            initialTab = adhkarInitialTab,
            isSpeaking = isSpeaking,
            isLoadingVoice = isLoadingVoice,
            onBack = {
                viewModel.stopSpeaking()
                inAdhkar = false
            },
            onListenText = { text, locale -> viewModel.speak(text, locale) },
            onStopVoice = viewModel::stopSpeaking,
            onPopChime = viewModel::playPopChime,
            onSuccessChime = viewModel::playSuccessChime
        )
        return
    }

    if (inAhlulbayt) {
        AhlulbaytAndProphetsScreen(
            initialTab = AhlulbaytSectionTab.AHLULBAYT,
            isSpeaking = isSpeaking,
            isLoadingVoice = isLoadingVoice,
            onBack = {
                viewModel.stopSpeaking()
                inAhlulbayt = false
            },
            onListenText = { text, locale -> viewModel.speak(text, locale) },
            onStopVoice = viewModel::stopSpeaking
        )
        return
    }

    if (inReader && readerState.surah != null) {
        val currentSurah = readerState.surah!!
        val isAudioDownloaded = downloadedAudio.any {
            it.reciterId == prefs.reciterId && it.surahNumber == currentSurah.number
        }
        SurahReaderScreen(
            readerState = readerState,
            audioState = audioState,
            bookmarks = bookmarks,
            reciterId = prefs.reciterId,
            isAudioDownloaded = isAudioDownloaded,
            fontSizeScale = prefs.fontSizeScale,
            onBack = { inReader = false },
            onPlayAyah = viewModel::playAyah,
            onTogglePlayPause = viewModel::togglePlayPause,
            onNextAyah = viewModel::nextAyah,
            onPrevAyah = viewModel::prevAyah,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onCycleSpeed = viewModel::cycleSpeed,
            onSelectReciter = viewModel::setReciter,
            onDownloadAudio = viewModel::downloadCurrentSurahAudio,
            onDeleteAudio = { viewModel.deleteSurahAudio(prefs.reciterId, currentSurah.number) },
            onToggleBookmark = viewModel::toggleBookmark,
            onFontSizeChange = viewModel::setFontSizeScale,
            onRetry = { viewModel.openSurah(currentSurah, forceRefresh = true) },
            onClearDownloadMessage = viewModel::clearDownloadMessage
        )
        return
    }

    data class NavDest(
        val tab: MainTab,
        val label: String,
        val selectedIcon: ImageVector? = null,
        val unselectedIcon: ImageVector? = null,
        val selectedDrawable: Int? = null,
        val unselectedDrawable: Int? = null
    )

    val navItems = listOf(
        NavDest(MainTab.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NavDest(MainTab.QURAN, strings.navQuran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
        NavDest(
            tab = MainTab.WORSHIP,
            label = strings.navWorship,
            selectedDrawable = R.drawable.ic_prayer_sujood,
            unselectedDrawable = R.drawable.ic_prayer_sujood_outlined
        ),
        NavDest(MainTab.ARABIC, strings.navArabic, Icons.Filled.Abc, Icons.Filled.Abc),
        NavDest(MainTab.QUIZ, strings.navQuiz, Icons.Filled.Quiz, Icons.Outlined.Quiz)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = item.tab },
                                icon = {
                                    val drawableRes = if (selected) item.selectedDrawable else item.unselectedDrawable
                                    val vec = if (selected) item.selectedIcon else item.unselectedIcon
                                    if (drawableRes != null) {
                                        Icon(
                                            painter = painterResource(drawableRes),
                                            contentDescription = item.label
                                        )
                                    } else if (vec != null) {
                                        Icon(
                                            imageVector = vec,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = item.tab },
                                icon = {
                                    val drawableRes = if (selected) item.selectedDrawable else item.unselectedDrawable
                                    val vec = if (selected) item.selectedIcon else item.unselectedIcon
                                    if (drawableRes != null) {
                                        Icon(
                                            painter = painterResource(drawableRes),
                                            contentDescription = item.label
                                        )
                                    } else if (vec != null) {
                                        Icon(
                                            imageVector = vec,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            prefs = prefs,
                            lastSurah = surahs.firstOrNull { it.number == prefs.lastSurahNumber } ?: surahs.firstOrNull(),
                            downloadedCount = downloadedAudio.map { it.surahNumber }.distinct().size,
                            onContinueQuran = openSurahReader,
                            onNavigateQuran = { currentTab = MainTab.QURAN },
                            onNavigateWorship = { currentTab = MainTab.WORSHIP },
                            onNavigateArabic = { currentTab = MainTab.ARABIC },
                            onNavigateQuiz = { currentTab = MainTab.QUIZ },
                            onNavigateAdhkar = {
                                adhkarInitialTab = AdhkarSectionTab.MORNING_EVENING
                                inAdhkar = true
                            },
                            onNavigateAhlulbayt = {
                                inAhlulbayt = true
                            },
                            onNavigateSettings = {
                                viewModel.refreshCachedStorageAndQuizPool()
                                inSettings = true
                            },
                            onToggleDarkMode = {
                                val next = if (prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                viewModel.setThemeMode(next)
                            }
                        )

                        MainTab.QURAN -> QuranScreen(
                            surahs = surahs,
                            bookmarks = bookmarks,
                            downloadedAudio = downloadedAudio,
                            onSelectSurah = openSurahReader
                        )

                        MainTab.WORSHIP -> WorshipKidsScreen(
                            wuduStepsDone = prefs.wuduStepsDone,
                            prayerStepsDone = prefs.prayerStepsDone,
                            isSpeaking = isSpeaking,
                            isLoadingVoice = isLoadingVoice,
                            onListenText = { text, locale -> viewModel.speak(text, locale) },
                            onPlayRealClip = viewModel::playRealReciterClip,
                            onStopVoice = viewModel::stopSpeaking,
                            onMarkWuduStep = viewModel::markWuduStep,
                            onResetWudu = viewModel::resetWudu,
                            onMarkPrayerStep = viewModel::markPrayerStep,
                            onResetPrayer = viewModel::resetPrayer,
                            onOpenAdhkarTab = { tab ->
                                adhkarInitialTab = tab
                                inAdhkar = true
                            }
                        )

                        MainTab.ARABIC -> ArabicKidsScreen(
                            practicedLetters = prefs.lettersPracticed,
                            voicePreloadProgress = voicePreloadProgress,
                            voicePreloadDone = voicePreloadDone,
                            onPreloadVoices = viewModel::preloadArabicVoices,
                            onSpeak = { text, locale -> viewModel.speak(text, locale) },
                            onPopChime = viewModel::playPopChime,
                            onSuccessChime = viewModel::playSuccessChime,
                            onWrongChime = viewModel::playGentleWrong,
                            onLetterPracticed = viewModel::markLetterPracticed,
                            onAwardStar = { viewModel.awardStars(1) }
                        )

                        MainTab.QUIZ -> QuizScreen(
                            surahs = surahs,
                            cachedAyahs = cachedAyahsForQuiz,
                            recentScores = recentScores,
                            onSuccessChime = viewModel::playSuccessChime,
                            onWrongChime = viewModel::playGentleWrong,
                            onSaveScore = viewModel::saveQuizResult
                        )
                    }
                }
            }
        }
    }
}
