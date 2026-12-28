package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.AdhkarSectionTab
import com.example.data.model.ShiaWorshipContent
import com.example.data.model.WorshipStep
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.PrayerStepAnimation
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.components.WuduStepAnimation
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.PrayerWarmAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WuduSkyBlue

private enum class WorshipTab { WUDU, PRAYER, ADHAN }

@Composable
fun WorshipKidsScreen(
    wuduStepsDone: Set<Int>,
    prayerStepsDone: Set<Int>,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onListenText: (String, String) -> Unit,
    onPlayRealClip: (url: String, fallbackText: String) -> Unit,
    onStopVoice: () -> Unit,
    onMarkWuduStep: (Int) -> Unit,
    onResetWudu: () -> Unit,
    onMarkPrayerStep: (Int) -> Unit,
    onResetPrayer: () -> Unit,
    onOpenAdhkarTab: (AdhkarSectionTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    var selectedTab by rememberSaveable { mutableStateOf(WorshipTab.WUDU) }
    var wuduIndex by rememberSaveable { mutableIntStateOf(0) }
    var prayerIndex by rememberSaveable { mutableIntStateOf(0) }
    var sparkleTrigger by remember { mutableIntStateOf(0) }

    val wuduPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_wudu_guide) else null
    val prayerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_prayer_guide) else null

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.worshipTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "✦ ${strings.shiaMethodBadge}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.worshipSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Tabs: Wudu / Prayer / Adhan & Iqamah
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    WorshipTab.entries.forEachIndexed { index, tab ->
                        val label = when (tab) {
                            WorshipTab.WUDU -> strings.tabWudu
                            WorshipTab.PRAYER -> strings.tabPrayer
                            WorshipTab.ADHAN -> strings.tabAdhan
                        }
                        SegmentedButton(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            shape = SegmentedButtonDefaults.itemShape(index, WorshipTab.entries.size),
                            modifier = Modifier.testTag("worship_tab_${tab.name.lowercase()}")
                        ) {
                            Text(label, maxLines = 1, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Quick shortcuts to Ghusl, Tayammum & Wudu Invalidators (animated guides)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenAdhkarTab(AdhkarSectionTab.GHUSL) },
                            label = { Text(strings.adhkarTabGhusl, fontSize = 12.sp) },
                            modifier = Modifier.height(48.dp).testTag("worship_shortcut_ghusl")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenAdhkarTab(AdhkarSectionTab.TAYAMMUM) },
                            label = { Text(strings.adhkarTabTayammum, fontSize = 12.sp) },
                            modifier = Modifier.height(48.dp).testTag("worship_shortcut_tayammum")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenAdhkarTab(AdhkarSectionTab.INVALIDATORS) },
                            label = { Text(strings.adhkarTabInvalidators, fontSize = 12.sp) },
                            modifier = Modifier.height(48.dp).testTag("worship_shortcut_invalidators")
                        )
                    }
                }
            }

            if (selectedTab == WorshipTab.ADHAN) {
                item {
                    AdhanIqamahSection(
                        onListen = { text -> onListenText(text, "ar") }
                    )
                }
            } else {
                val isWudu = selectedTab == WorshipTab.WUDU
                val steps = if (isWudu) ShiaWorshipContent.wuduSteps else ShiaWorshipContent.prayerSteps
                val doneSet = if (isWudu) wuduStepsDone else prayerStepsDone
                val currentIndex = if (isWudu) wuduIndex else prayerIndex
                val step = steps[currentIndex.coerceIn(0, steps.lastIndex)]
                val accent = if (isWudu) WuduSkyBlue else PrayerWarmAmber

                // Hero Storybook Artwork Banner
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                        ) {
                            AsyncImage(
                                model = if (isWudu) R.drawable.img_wudu_guide else R.drawable.img_prayer_guide,
                                contentDescription = if (isWudu) strings.tabWudu else strings.tabPrayer,
                                placeholder = if (isWudu) wuduPreview else prayerPreview,
                                error = if (isWudu) wuduPreview else prayerPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xCC062019))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isWudu) strings.tabWudu else strings.tabPrayer,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                    Text(
                                        text = "${doneSet.size} / ${steps.size} ⭐",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { doneSet.size.toFloat() / steps.size },
                                    color = GoldBright,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }

                // Completion Celebration Card if all steps learned
                if (doneSet.size >= steps.size) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                            border = BorderStroke(1.5.dp, SuccessGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isWudu) strings.wuduCompleteTitle else strings.prayerCompleteTitle,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (isWudu) {
                                            onResetWudu()
                                            wuduIndex = 0
                                        } else {
                                            onResetPrayer()
                                            prayerIndex = 0
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.resetProgress, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Interactive Step Dots Strip
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(steps) { idx, item ->
                            val isSelected = idx == currentIndex
                            val isDone = item.id in doneSet
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isSelected -> accent
                                    isDone -> SuccessGreen.copy(alpha = 0.18f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = if (isDone && !isSelected) BorderStroke(1.5.dp, SuccessGreen) else null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable {
                                        if (isWudu) wuduIndex = idx else prayerIndex = idx
                                    }
                                    .testTag("worship_step_dot_${item.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isDone) "✓" else "${item.id}",
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isSelected -> Color.White
                                            isDone -> SuccessGreen
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Animated Step Card
                item {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "worship_step_transition"
                    ) { activeStep ->
                        StepDetailCard(
                            step = activeStep,
                            totalSteps = steps.size,
                            isLearned = activeStep.id in doneSet,
                            isSpeaking = isSpeaking,
                            isLoadingVoice = isLoadingVoice,
                            lang = lang,
                            accent = accent,
                            onListen = {
                                if (isSpeaking || isLoadingVoice) {
                                    onStopVoice()
                                } else {
                                    val speech = "${activeStep.title(lang)}. ${activeStep.desc(lang)}"
                                    onListenText(speech, lang.ttsLocaleTag)
                                }
                            },
                            onListenDhikr = {
                                if (activeStep.realAudioUrl != null) {
                                    onPlayRealClip(activeStep.realAudioUrl, activeStep.dhikrText)
                                } else {
                                    onListenText(activeStep.dhikrText, "ar")
                                }
                            },
                            onMarkLearned = {
                                sparkleTrigger++
                                if (isWudu) onMarkWuduStep(activeStep.id) else onMarkPrayerStep(activeStep.id)
                            },
                            onPrev = {
                                if (currentIndex > 0) {
                                    if (isWudu) wuduIndex-- else prayerIndex--
                                }
                            },
                            onNext = {
                                if (currentIndex < steps.lastIndex) {
                                    if (isWudu) wuduIndex++ else prayerIndex++
                                }
                            },
                            hasPrev = currentIndex > 0,
                            hasNext = currentIndex < steps.lastIndex
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        // Sparkle burst overlay on mastery
        SparkleBurstOverlay(
            triggerKey = sparkleTrigger,
            modifier = Modifier.fillMaxSize(),
            accentColor = GoldBright
        )
    }
}

@Composable
private fun StepDetailCard(
    step: WorshipStep,
    totalSteps: Int,
    isLearned: Boolean,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    lang: AppLanguage,
    accent: Color,
    onListen: () -> Unit,
    onListenDhikr: () -> Unit,
    onMarkLearned: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    hasPrev: Boolean,
    hasNext: Boolean
) {
    val strings = LocalAppStrings.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${strings.stepOf} ${step.id} / $totalSteps",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Button(
                    onClick = onListen,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("worship_listen_button")
                ) {
                    if (isLoadingVoice) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isLoadingVoice -> strings.loadingVoice
                            isSpeaking -> strings.stopVoice
                            else -> strings.listenStep
                        },
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = step.title(lang),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dedicated Live Animation for THIS specific step
            when {
                step.wuduAnim != null -> WuduStepAnimation(type = step.wuduAnim)
                step.prayerAnim != null -> PrayerStepAnimation(type = step.prayerAnim)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = step.desc(lang),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dhikr / Recitation Box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onListenDhikr)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = step.dhikrText,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (lang == AppLanguage.EN) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.dhikrTranslationEn,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Kid-Friendly Tip Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.tipForKids,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = step.tip(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mark Learned Button
            Button(
                onClick = onMarkLearned,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLearned) SuccessGreen else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("worship_mark_learned_button")
            ) {
                Icon(
                    imageVector = if (isLearned) Icons.Filled.CheckCircle else Icons.Filled.Star,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLearned) strings.stepLearned else strings.markLearned,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = hasPrev,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_prev_button")
                ) {
                    Text(strings.prevStep)
                }
                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_next_button")
                ) {
                    Text(strings.nextStep)
                }
            }
        }
    }
}

@Composable
private fun AdhanIqamahSection(onListen: (String) -> Unit) {
    val strings = LocalAppStrings.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = strings.adhanNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(12.dp)
            )
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.adhanTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                ShiaWorshipContent.adhanLines.forEach { (line, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onListen(line.replace("(مستحب)", "")) }
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = line,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = count,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.iqamahTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = PrayerWarmAmber
                )
                ShiaWorshipContent.iqamahLines.forEach { (line, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onListen(line.replace("(مستحب)", "")) }
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = line,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = count,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
