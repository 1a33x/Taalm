package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdhkarAndFiqhData
import com.example.data.model.AdhkarAnimKind
import com.example.data.model.AdhkarSectionTab
import com.example.data.model.DhikrItem
import com.example.data.model.PillarItem
import com.example.data.model.WuduInvalidatorItem
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.AdhkarAmbientAnimation
import com.example.ui.components.GhuslStepAnimation
import com.example.ui.components.InvalidatorBadgeAnimation
import com.example.ui.components.PillarEmblemAnimation
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.components.TayammumStepAnimation
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WuduSkyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhkarAndFiqhScreen(
    initialTab: AdhkarSectionTab = AdhkarSectionTab.MORNING_EVENING,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onBack: () -> Unit,
    onListenText: (String, String) -> Unit,
    onStopVoice: () -> Unit,
    onPopChime: () -> Unit,
    onSuccessChime: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    var selectedTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var ghuslIndex by rememberSaveable { mutableIntStateOf(0) }
    var tayammumIndex by rememberSaveable { mutableIntStateOf(0) }
    var showFaithPillars by rememberSaveable { mutableStateOf(false) }
    var sparkleTrigger by remember { mutableIntStateOf(0) }

    val remainingCounts = remember { mutableStateMapOf<String, Int>() }

    fun tabLabel(tab: AdhkarSectionTab): String = when (tab) {
        AdhkarSectionTab.MORNING_EVENING -> strings.adhkarTabMorningEvening
        AdhkarSectionTab.ENTER_EXIT -> strings.adhkarTabEnterExit
        AdhkarSectionTab.WAKE_SLEEP -> strings.adhkarTabWakeSleep
        AdhkarSectionTab.GHUSL -> strings.adhkarTabGhusl
        AdhkarSectionTab.TAYAMMUM -> strings.adhkarTabTayammum
        AdhkarSectionTab.INVALIDATORS -> strings.adhkarTabInvalidators
        AdhkarSectionTab.PILLARS -> strings.adhkarTabPillars
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.sectionAdhkarTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "✦ ${strings.shiaMethodBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("adhkar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.prevStep
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Horizontal Category Tabs
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(AdhkarSectionTab.entries) { tab ->
                            val selected = selectedTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("adhkar_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // Dynamic Section Body
                when (selectedTab) {
                    AdhkarSectionTab.MORNING_EVENING,
                    AdhkarSectionTab.ENTER_EXIT,
                    AdhkarSectionTab.WAKE_SLEEP -> {
                        val (animKind, itemsList) = when (selectedTab) {
                            AdhkarSectionTab.MORNING_EVENING ->
                                AdhkarAnimKind.MORNING_EVENING to AdhkarAndFiqhData.morningEveningAdhkar
                            AdhkarSectionTab.ENTER_EXIT ->
                                AdhkarAnimKind.ENTER_EXIT to AdhkarAndFiqhData.enterExitAdhkar
                            else ->
                                AdhkarAnimKind.WAKE_SLEEP to AdhkarAndFiqhData.wakeSleepAdhkar
                        }
                        item {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                AdhkarAmbientAnimation(kind = animKind)
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = tabLabel(selectedTab),
                                        color = Color(0xFFFFF8E8),
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp
                                    )
                                    Text(
                                        text = "${itemsList.size} ${strings.adhkarBadgeNew}",
                                        color = GoldBright,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        items(itemsList, key = { it.id }) { dhikr ->
                            val rem = remainingCounts[dhikr.id] ?: dhikr.repeatCount
                            DhikrCard(
                                item = dhikr,
                                remaining = rem,
                                lang = lang,
                                isSpeaking = isSpeaking,
                                isLoadingVoice = isLoadingVoice,
                                onCountTap = {
                                    if (rem > 0) {
                                        val next = rem - 1
                                        remainingCounts[dhikr.id] = next
                                        if (next == 0) {
                                            sparkleTrigger++
                                            onSuccessChime()
                                        } else {
                                            onPopChime()
                                        }
                                    }
                                },
                                onReset = { remainingCounts[dhikr.id] = dhikr.repeatCount },
                                onListen = {
                                    if (isSpeaking || isLoadingVoice) {
                                        onStopVoice()
                                    } else {
                                        val cleanText = dhikr.textAr.replace(Regex("\\([^)]*\\)"), "")
                                        onListenText("${dhikr.titleAr}. $cleanText", "ar")
                                    }
                                }
                            )
                        }
                    }

                    AdhkarSectionTab.GHUSL -> {
                        val steps = AdhkarAndFiqhData.ghuslSteps
                        val step = steps[ghuslIndex.coerceIn(0, steps.lastIndex)]
                        item {
                            StepDotsRow(
                                total = steps.size,
                                activeIndex = ghuslIndex,
                                accent = WuduSkyBlue,
                                onSelect = { ghuslIndex = it }
                            )
                        }
                        item {
                            AnimatedContent(
                                targetState = step,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "ghusl_step_card"
                            ) { active ->
                                FiqhAnimatedStepCard(
                                    stepId = active.id,
                                    totalSteps = steps.size,
                                    title = active.title(lang),
                                    desc = active.desc(lang),
                                    tip = active.tip(lang),
                                    accent = WuduSkyBlue,
                                    isSpeaking = isSpeaking,
                                    isLoadingVoice = isLoadingVoice,
                                    animation = { GhuslStepAnimation(type = active.anim) },
                                    onListen = {
                                        if (isSpeaking || isLoadingVoice) onStopVoice()
                                        else onListenText("${active.title(lang)}. ${active.desc(lang)}", lang.ttsLocaleTag)
                                    },
                                    onPrev = { if (ghuslIndex > 0) ghuslIndex-- },
                                    onNext = { if (ghuslIndex < steps.lastIndex) ghuslIndex++ },
                                    hasPrev = ghuslIndex > 0,
                                    hasNext = ghuslIndex < steps.lastIndex
                                )
                            }
                        }
                    }

                    AdhkarSectionTab.TAYAMMUM -> {
                        val steps = AdhkarAndFiqhData.tayammumSteps
                        val step = steps[tayammumIndex.coerceIn(0, steps.lastIndex)]
                        val earthAccent = Color(0xFFA87B4A)
                        item {
                            StepDotsRow(
                                total = steps.size,
                                activeIndex = tayammumIndex,
                                accent = earthAccent,
                                onSelect = { tayammumIndex = it }
                            )
                        }
                        item {
                            AnimatedContent(
                                targetState = step,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tayammum_step_card"
                            ) { active ->
                                FiqhAnimatedStepCard(
                                    stepId = active.id,
                                    totalSteps = steps.size,
                                    title = active.title(lang),
                                    desc = active.desc(lang),
                                    tip = active.tip(lang),
                                    accent = earthAccent,
                                    isSpeaking = isSpeaking,
                                    isLoadingVoice = isLoadingVoice,
                                    animation = { TayammumStepAnimation(type = active.anim) },
                                    onListen = {
                                        if (isSpeaking || isLoadingVoice) onStopVoice()
                                        else onListenText("${active.title(lang)}. ${active.desc(lang)}", lang.ttsLocaleTag)
                                    },
                                    onPrev = { if (tayammumIndex > 0) tayammumIndex-- },
                                    onNext = { if (tayammumIndex < steps.lastIndex) tayammumIndex++ },
                                    hasPrev = tayammumIndex > 0,
                                    hasNext = tayammumIndex < steps.lastIndex
                                )
                            }
                        }
                    }

                    AdhkarSectionTab.INVALIDATORS -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = strings.adhkarInvalidatorsIntro,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        items(AdhkarAndFiqhData.wuduInvalidators, key = { it.id }) { item ->
                            InvalidatorCard(
                                item = item,
                                lang = lang,
                                onListen = {
                                    onListenText("${item.title(lang)}. ${item.desc(lang)}", lang.ttsLocaleTag)
                                }
                            )
                        }
                    }

                    AdhkarSectionTab.PILLARS -> {
                        item {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = !showFaithPillars,
                                    onClick = { showFaithPillars = false },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    modifier = Modifier.testTag("pillars_tab_islam")
                                ) {
                                    Text(strings.adhkarPillarsIslam, maxLines = 1, fontSize = 12.sp)
                                }
                                SegmentedButton(
                                    selected = showFaithPillars,
                                    onClick = { showFaithPillars = true },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    modifier = Modifier.testTag("pillars_tab_faith")
                                ) {
                                    Text(strings.adhkarPillarsFaith, maxLines = 1, fontSize = 12.sp)
                                }
                            }
                        }

                        val pillars = if (showFaithPillars) {
                            AdhkarAndFiqhData.shiaFaithPillars
                        } else {
                            AdhkarAndFiqhData.shiaIslamPillars
                        }
                        items(pillars, key = { "${if (showFaithPillars) "f" else "i"}_${it.id}" }) { pillar ->
                            PillarCard(
                                item = pillar,
                                lang = lang,
                                onListen = {
                                    onListenText("${pillar.title(lang)}. ${pillar.desc(lang)}", lang.ttsLocaleTag)
                                }
                            )
                        }

                        if (!showFaithPillars) {
                            item {
                                FuruAlDeenGridCard(lang = lang)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }

            SparkleBurstOverlay(
                triggerKey = sparkleTrigger,
                modifier = Modifier.fillMaxSize(),
                accentColor = GoldBright
            )
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    remaining: Int,
    lang: AppLanguage,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onCountTap: () -> Unit,
    onReset: () -> Unit,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isDone = remaining == 0

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) SuccessGreen.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (!item.periodTagAr.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = item.periodTagAr,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = item.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onListen,
                    modifier = Modifier.testTag("dhikr_listen_${item.id}")
                ) {
                    if (isLoadingVoice) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = strings.listenStep,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.textAr,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 35.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.meaning(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCountTap,
                    enabled = !isDone,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) SuccessGreen else MaterialTheme.colorScheme.primary,
                        disabledContainerColor = SuccessGreen.copy(alpha = 0.85f),
                        disabledContentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dhikr_count_${item.id}")
                ) {
                    if (isDone) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.adhkarCounterDone, fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = "${strings.adhkarCounterTap} • $remaining / ${item.repeatCount}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (remaining < item.repeatCount) {
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("dhikr_reset_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.adhkarReset,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDotsRow(
    total: Int,
    activeIndex: Int,
    accent: Color,
    onSelect: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        itemsIndexed((1..total).toList()) { idx, number ->
            val selected = idx == activeIndex
            Surface(
                shape = CircleShape,
                color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelect(idx) }
                    .testTag("fiqh_step_dot_$number")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$number",
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhAnimatedStepCard(
    stepId: Int,
    totalSteps: Int,
    title: String,
    desc: String,
    tip: String,
    accent: Color,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    animation: @Composable () -> Unit,
    onListen: () -> Unit,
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
                        text = "${strings.stepOf} $stepId / $totalSteps",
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
                    modifier = Modifier.height(48.dp)
                ) {
                    if (isLoadingVoice) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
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
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(10.dp))
            animation()
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = desc, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = hasPrev,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.prevStep)
                }
                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.nextStep)
                }
            }
        }
    }
}

@Composable
private fun InvalidatorCard(
    item: WuduInvalidatorItem,
    lang: AppLanguage,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InvalidatorBadgeAnimation(type = item.anim, size = 74.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.id}. ${item.title(lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.desc(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onListen) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = strings.listenStep,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PillarCard(
    item: PillarItem,
    lang: AppLanguage,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PillarEmblemAnimation(type = item.anim, size = 86.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${item.id}. ${item.title(lang)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = item.subtitleAr,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = item.desc(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onListen) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = strings.listenStep,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FuruAlDeenGridCard(lang: AppLanguage) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "✦ ${strings.adhkarFuruTitle}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            AdhkarAndFiqhData.furuAlDeen.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { furu ->
                        val label = when (lang) {
                            AppLanguage.AR -> furu.nameAr
                            AppLanguage.EN -> furu.nameEn
                            AppLanguage.FA -> furu.nameFa
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${furu.number}. $label",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
