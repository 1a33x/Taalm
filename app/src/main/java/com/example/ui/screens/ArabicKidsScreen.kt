package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.arabicLetterSpeechText
import com.example.data.model.ArabicKidsData
import com.example.data.model.ArabicLetter
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

private enum class ArabicTab { LETTERS, WORDS, QUIZ }

@Composable
fun ArabicKidsScreen(
    practicedLetters: Set<String>,
    voicePreloadProgress: Pair<Int, Int>?,
    voicePreloadDone: Boolean,
    onPreloadVoices: () -> Unit,
    onSpeak: (String, String) -> Unit,
    onPopChime: (Double) -> Unit,
    onSuccessChime: () -> Unit,
    onWrongChime: () -> Unit,
    onLetterPracticed: (String) -> Unit,
    onAwardStar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var tab by rememberSaveable { mutableStateOf(ArabicTab.LETTERS) }
    var selectedLetter by remember { mutableStateOf(ArabicKidsData.letters.first()) }
    var sparkleTrigger by remember { mutableIntStateOf(0) }
    var bouncedLetter by remember { mutableStateOf<String?>(null) }

    val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_arabic_kids) else null

    LaunchedEffect(bouncedLetter) {
        if (bouncedLetter != null) {
            delay(260)
            bouncedLetter = null
        }
    }

    fun triggerLetterEffect(item: ArabicLetter, index: Int) {
        selectedLetter = item
        bouncedLetter = item.letter
        sparkleTrigger++
        val pitch = 0.85 + ((index % 7) * 0.08)
        onPopChime(pitch)
        onSpeak(arabicLetterSpeechText(item), "ar")
        onLetterPracticed(item.letter)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Whimsical Storybook Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_arabic_kids,
                            contentDescription = strings.arabicTitle,
                            placeholder = bannerPreview,
                            error = bannerPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x33071925), Color(0xD9071925))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = strings.arabicTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldBright
                            )
                            Text(
                                text = strings.arabicSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Segmented Sub-tabs
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ArabicTab.entries.forEachIndexed { idx, t ->
                        val label = when (t) {
                            ArabicTab.LETTERS -> strings.tabLetters
                            ArabicTab.WORDS -> strings.tabWords
                            ArabicTab.QUIZ -> strings.tabLetterQuiz
                        }
                        SegmentedButton(
                            selected = tab == t,
                            onClick = { tab = t },
                            shape = SegmentedButtonDefaults.itemShape(idx, ArabicTab.entries.size),
                            modifier = Modifier.testTag("arabic_tab_${t.name.lowercase()}")
                        ) {
                            Text(label, maxLines = 1, fontSize = 12.sp)
                        }
                    }
                }
            }

            when (tab) {
                ArabicTab.LETTERS -> {
                    // Offline Natural Voice Pack Downloader Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (voicePreloadDone)
                                    SuccessGreen.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (voicePreloadDone) SuccessGreen.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (voicePreloadProgress != null) {
                                    val (done, total) = voicePreloadProgress
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = strings.preloadingVoices,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "$done / $total",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { if (total > 0) done.toFloat() / total else 0f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (voicePreloadDone) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.preloadVoicesDone,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SuccessGreen
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(onClick = onPreloadVoices)
                                            .testTag("arabic_preload_voices_btn"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Filled.CloudDownload,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.preloadVoicesBtn,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Featured Interactive Letter Showcase Card
                    item {
                        LetterShowcaseCard(
                            letter = selectedLetter,
                            lang = lang,
                            sparkleKey = sparkleTrigger,
                            onHearMain = {
                                sparkleTrigger++
                                onPopChime(1.08)
                                onSpeak(arabicLetterSpeechText(selectedLetter), "ar")
                            },
                            onHearVowel = { form ->
                                sparkleTrigger++
                                onPopChime(1.22)
                                onSpeak(form, "ar")
                            }
                        )
                    }

                    // 4-Column Colorful Letter Grid (28 letters = 7 clean rows)
                    val rows = ArabicKidsData.letters.chunked(4)
                    items(rows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                val idx = ArabicKidsData.letters.indexOf(item)
                                val isSelected = selectedLetter.letter == item.letter
                                val isBouncing = bouncedLetter == item.letter
                                val isLearned = item.letter in practicedLetters
                                val scale by animateFloatAsState(
                                    targetValue = if (isBouncing) 1.16f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "letter_bounce"
                                )
                                val swatch = Color(item.colorHex)

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.95f)
                                        .scale(scale)
                                        .clickable { triggerLetterEffect(item, idx) }
                                        .testTag("arabic_letter_${idx}"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) swatch else swatch.copy(alpha = 0.14f)
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.2.dp else 1.dp,
                                        color = swatch.copy(alpha = if (isSelected) 1f else 0.45f)
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (isLearned) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isSelected) GoldBright else SuccessGreen,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(14.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = item.letter,
                                                fontFamily = AmiriFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 32.sp,
                                                color = if (isSelected) Color.White else swatch
                                            )
                                            Text(
                                                text = item.nameAr,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) Color.White.copy(alpha = 0.9f)
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ArabicTab.WORDS -> {
                    item {
                        Text(
                            text = strings.wordsPracticeDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(ArabicKidsData.readingWords) { rw ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    sparkleTrigger++
                                    onPopChime(1.1)
                                    onSpeak(rw.word, "ar")
                                },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = rw.emoji, fontSize = 32.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = rw.word,
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 30.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (lang == AppLanguage.EN) rw.meaningEn else rw.meaningAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    rw.syllables.forEach { syl ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.clickable {
                                                onPopChime(1.25)
                                                onSpeak(syl, "ar")
                                            }
                                        ) {
                                            Text(
                                                text = syl,
                                                fontFamily = AmiriFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ArabicTab.QUIZ -> {
                    item {
                        FindTheLetterGame(
                            onSpeak = { onSpeak(it, "ar") },
                            onCorrect = {
                                sparkleTrigger++
                                onSuccessChime()
                                onAwardStar()
                            },
                            onWrong = onWrongChime
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        SparkleBurstOverlay(
            triggerKey = sparkleTrigger,
            modifier = Modifier.fillMaxSize(),
            accentColor = Color(selectedLetter.colorHex)
        )
    }
}

@Composable
private fun LetterShowcaseCard(
    letter: ArabicLetter,
    lang: AppLanguage,
    sparkleKey: Int,
    onHearMain: () -> Unit,
    onHearVowel: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val swatch = Color(letter.colorHex)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.8.dp, swatch.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Big tappable glowing letter medallion
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clickable(onClick = onHearMain),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = swatch,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter.letter,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 54.sp,
                                color = Color.White
                            )
                        }
                    }
                    SparkleBurstOverlay(triggerKey = sparkleKey, modifier = Modifier.fillMaxSize(), accentColor = GoldBright)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${letter.nameAr}  •  ${letter.transliteration}",
                        style = MaterialTheme.typography.titleLarge,
                        color = swatch
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = letter.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = letter.exampleAr,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (lang == AppLanguage.FA) letter.exampleMeaningFa else letter.exampleMeaningEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onHearMain,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = swatch),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.tapToHear, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4 Interactive Harakat Vowel Buttons
            Text(
                text = strings.harakatTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    letter.fatha to "فتحة",
                    letter.damma to "ضمة",
                    letter.kasra to "كسرة",
                    letter.sukun to "سكون"
                ).forEach { (glyph, label) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = swatch.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, swatch.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onHearVowel(glyph) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = glyph,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = swatch
                            )
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Letter Forms
            Text(
                text = strings.letterForms,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    letter.letter to strings.formIsolated,
                    letter.initial to strings.formInitial,
                    letter.medial to strings.formMedial,
                    letter.finalForm to strings.formFinal
                ).forEach { (form, label) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = form,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FindTheLetterGame(
    onSpeak: (String) -> Unit,
    onCorrect: () -> Unit,
    onWrong: () -> Unit
) {
    val strings = LocalAppStrings.current
    var round by remember { mutableIntStateOf(0) }
    val all = ArabicKidsData.letters
    val (target, options) = remember(round) {
        val shuffled = all.shuffled()
        val chosen = shuffled.take(4)
        chosen.random() to chosen
    }
    var pickedLetter by remember(round) { mutableStateOf<String?>(null) }
    var isCorrect by remember(round) { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(round) {
        onSpeak(target.nameAr)
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.findTheLetter,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onSpeak(target.nameAr) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("arabic_quiz_listen")
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("${strings.listenAgain} (${target.transliteration})")
            }

            Spacer(modifier = Modifier.height(18.dp))

            val rows = options.chunked(2)
            rows.forEach { r ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    r.forEach { opt ->
                        val picked = pickedLetter == opt.letter
                        val bg = when {
                            picked && opt.letter == target.letter -> SuccessGreen
                            picked && opt.letter != target.letter -> MaterialTheme.colorScheme.error
                            else -> Color(opt.colorHex).copy(alpha = 0.16f)
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp)
                                .clickable {
                                    pickedLetter = opt.letter
                                    if (opt.letter == target.letter) {
                                        isCorrect = true
                                        onCorrect()
                                    } else {
                                        isCorrect = false
                                        onWrong()
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = bg)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = opt.letter,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 48.sp,
                                    color = if (picked) Color.White else Color(opt.colorHex)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            if (isCorrect != null) {
                Text(
                    text = if (isCorrect == true) strings.wellDone else strings.tryAgain,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCorrect == true) SuccessGreen else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { round++ },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("arabic_quiz_next")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.nextRound)
                }
            }
        }
    }
}
