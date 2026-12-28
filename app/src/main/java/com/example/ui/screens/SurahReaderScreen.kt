package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.RepeatMode
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.SurahEntity
import com.example.data.model.AvailableReciters
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ReaderUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    readerState: ReaderUiState,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    reciterId: String,
    isAudioDownloaded: Boolean,
    fontSizeScale: Float,
    onBack: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onDownloadAudio: () -> Unit,
    onDeleteAudio: () -> Unit,
    onToggleBookmark: (SurahEntity, AyahEntity, Boolean) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onRetry: () -> Unit,
    onClearDownloadMessage: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val surah = readerState.surah
    val listState = rememberLazyListState()

    var expandedTafsirAyahs by remember { mutableStateOf(setOf<Int>()) }
    var showFontSlider by remember { mutableStateOf(false) }
    var showReciterMenu by remember { mutableStateOf(false) }

    val activeAyahInThisSurah =
        if (audioState.surahNumber == surah?.number) audioState.ayahNumber else null

    val bookmarkedAyahNums = remember(bookmarks, surah) {
        bookmarks.filter { it.surahNumber == surah?.number }.map { it.ayahNumber }.toSet()
    }

    LaunchedEffect(activeAyahInThisSurah) {
        if (activeAyahInThisSurah != null && readerState.ayahs.isNotEmpty()) {
            val idx = readerState.ayahs.indexOfFirst { it.numberInSurah == activeAyahInThisSurah }
            if (idx >= 0) {
                listState.animateScrollToItem(index = idx + 1)
            }
        }
    }

    val currentReciter = remember(reciterId) {
        AvailableReciters.firstOrNull { it.id == reciterId } ?: AvailableReciters.first()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(readerState.downloadMessage) {
        val msg = readerState.downloadMessage
        if (!msg.isNullOrBlank()) {
            val display = if (msg == "ok") strings.audioDownloaded else "تعذّر التحميل: $msg"
            snackbarHostState.showSnackbar(display)
            onClearDownloadMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = surah?.nameArabic ?: "",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                        if (surah != null) {
                            Text(
                                text = "${surah.englishName} • ${strings.versesCount} ${surah.numberOfAyahs}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.prevStep)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showFontSlider = !showFontSlider },
                        modifier = Modifier.testTag("reader_font_button")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = strings.fontSize)
                    }
                    if (isAudioDownloaded) {
                        IconButton(
                            onClick = onDeleteAudio,
                            modifier = Modifier.testTag("reader_delete_audio_button")
                        ) {
                            Icon(
                                Icons.Filled.CloudDone,
                                contentDescription = strings.deleteAudio,
                                tint = SuccessGreen
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onDownloadAudio,
                            enabled = !readerState.isDownloadingAudio && readerState.ayahs.isNotEmpty(),
                            modifier = Modifier.testTag("reader_download_audio_button")
                        ) {
                            Icon(
                                Icons.Filled.CloudDownload,
                                contentDescription = strings.downloadAudio,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            // Docked Audio Recitation Player Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    if (readerState.isDownloadingAudio) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.downloadingAudio,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${readerState.downloadProgress} / ${readerState.downloadTotal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (readerState.downloadTotal > 0)
                                    readerState.downloadProgress.toFloat() / readerState.downloadTotal
                                else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    audioState.error?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    // Reciter + offline badge row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .clickable { showReciterMenu = true }
                                    .testTag("reader_reciter_chip")
                            ) {
                                Text(
                                    text = "${strings.reciterLabel}: ${if (lang == AppLanguage.EN) currentReciter.nameEn else currentReciter.nameAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showReciterMenu,
                                onDismissRequest = { showReciterMenu = false }
                            ) {
                                AvailableReciters.forEach { rec ->
                                    DropdownMenuItem(
                                        text = { Text(if (lang == AppLanguage.EN) rec.nameEn else "${rec.nameAr} (${rec.styleAr})") },
                                        onClick = {
                                            onSelectReciter(rec.id)
                                            showReciterMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        if (activeAyahInThisSurah != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (audioState.isOfflineFile) {
                                    Icon(
                                        Icons.Filled.WifiOff,
                                        contentDescription = strings.playingOffline,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = "${strings.ayahLabel} $activeAyahInThisSurah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (audioState.isOfflineFile) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Playback Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Repeat button
                        val repeatLabel = when (audioState.repeatMode) {
                            RepeatMode.OFF -> strings.repeatOff
                            RepeatMode.ONE -> strings.repeatOne
                            RepeatMode.THREE -> strings.repeatThree
                            RepeatMode.ALL -> strings.repeatAll
                        }
                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier.testTag("player_repeat_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (audioState.repeatMode == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                    contentDescription = repeatLabel,
                                    tint = if (audioState.repeatMode == RepeatMode.OFF)
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = when (audioState.repeatMode) {
                                        RepeatMode.THREE -> "3×"
                                        RepeatMode.ONE -> "1"
                                        RepeatMode.ALL -> "∞"
                                        RepeatMode.OFF -> "–"
                                    },
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        IconButton(
                            onClick = onPrevAyah,
                            modifier = Modifier.testTag("player_prev_button")
                        ) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = strings.prevStep)
                        }

                        // Primary Play/Pause Circle
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(52.dp)
                                .clickable {
                                    if (activeAyahInThisSurah == null && readerState.ayahs.isNotEmpty()) {
                                        onPlayAyah(1)
                                    } else {
                                        onTogglePlayPause()
                                    }
                                }
                                .testTag("player_play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (audioState.isLoading) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (audioState.isPlaying && activeAyahInThisSurah != null)
                                            Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = strings.listenStep,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onNextAyah,
                            modifier = Modifier.testTag("player_next_button")
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = strings.nextStep)
                        }

                        IconButton(
                            onClick = onCycleSpeed,
                            modifier = Modifier.testTag("player_speed_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.Speed,
                                    contentDescription = strings.speedLabel,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "${audioState.speed}×",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = showFontSlider) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.fontSize, style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.width(12.dp))
                        Slider(
                            value = fontSizeScale,
                            onValueChange = onFontSizeChange,
                            valueRange = 0.8f..1.55f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (readerState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(strings.loadingSurah, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (readerState.ayahs.isEmpty() && readerState.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = readerState.error,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = onRetry) {
                            Text(strings.retry)
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Ornate Surah Header Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFF0A5C48),
                                                Color(0xFF06372A)
                                            )
                                        )
                                    )
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = surah?.nameArabic ?: "",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp,
                                        color = GoldBright
                                    )
                                    if (surah != null && surah.number != 9 && surah.number != 1) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 24.sp,
                                            color = Color(0xFFFFF6E0)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (isAudioDownloaded) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color.White.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "✓ ${strings.audioDownloaded}",
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    color = GoldBright,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        if (readerState.fromOfflineCache) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color.White.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = strings.offlineReady,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    color = Color(0xFFD5EDE5),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Ayah Cards
                    items(readerState.ayahs, key = { it.numberInSurah }) { ayah ->
                        val isPlayingThis = activeAyahInThisSurah == ayah.numberInSurah
                        val isBookmarked = ayah.numberInSurah in bookmarkedAyahNums
                        val tafsirOpen = ayah.numberInSurah in expandedTafsirAyahs

                        AyahCard(
                            ayah = ayah,
                            isActive = isPlayingThis,
                            isBookmarked = isBookmarked,
                            isTafsirExpanded = tafsirOpen,
                            fontSizeScale = fontSizeScale,
                            showEnglish = lang == AppLanguage.EN,
                            onPlay = { onPlayAyah(ayah.numberInSurah) },
                            onToggleBookmark = {
                                if (surah != null) onToggleBookmark(surah, ayah, isBookmarked)
                            },
                            onToggleTafsir = {
                                expandedTafsirAyahs = if (tafsirOpen) {
                                    expandedTafsirAyahs - ayah.numberInSurah
                                } else {
                                    expandedTafsirAyahs + ayah.numberInSurah
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    ayah: AyahEntity,
    isActive: Boolean,
    isBookmarked: Boolean,
    isTafsirExpanded: Boolean,
    fontSizeScale: Float,
    showEnglish: Boolean,
    onPlay: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleTafsir: () -> Unit
) {
    val strings = LocalAppStrings.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive)
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top bar: Ayah rosette badge + play + bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IslamicStarBadge(
                    numberText = ayah.numberInSurah.toString(),
                    size = 38.dp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlay,
                        modifier = Modifier.testTag("ayah_play_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = strings.listenStep,
                            tint = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("ayah_bookmark_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = strings.bookmarkSaved,
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Uthmani Quranic Text
            Text(
                text = ayah.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = (26f * fontSizeScale).sp,
                lineHeight = (50f * fontSizeScale).sp,
                textAlign = TextAlign.Right,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPlay)
            )

            if (showEnglish && ayah.englishTranslation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.englishTranslation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (ayah.tafsirText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                OrnamentalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                )
                TextButton(
                    onClick = onToggleTafsir,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("ayah_tafsir_toggle_${ayah.numberInSurah}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTafsirExpanded) strings.hideTafsir else strings.showTafsir,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                AnimatedVisibility(visible = isTafsirExpanded) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.tafsirTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ayah.tafsirText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
