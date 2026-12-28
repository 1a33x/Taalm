package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AhlulbaytAndProphetsData
import com.example.data.model.AhlulbaytSectionTab
import com.example.data.model.InfallibleBiography
import com.example.data.model.InfallibleRole
import com.example.data.model.ProphetListItem
import com.example.data.model.UlulAzmProphet
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhlulbaytAndProphetsScreen(
    initialTab: AhlulbaytSectionTab = AhlulbaytSectionTab.AHLULBAYT,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onBack: () -> Unit,
    onListenText: (String, String) -> Unit,
    onStopVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    var selectedTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var selectedInfallible by remember { mutableStateOf<InfallibleBiography?>(null) }
    var selectedProphet by remember { mutableStateOf<UlulAzmProphet?>(null) }
    var selectedAnyProphet by remember { mutableStateOf<ProphetListItem?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.ahlulbaytScreenTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "✦ ${strings.ahlulbaytSubtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ahlulbayt_back_button")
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Segmented Tabs: أهل البيت (14) | أولو العزم (5) | الأنبياء (25)
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == AhlulbaytSectionTab.AHLULBAYT,
                        onClick = { selectedTab = AhlulbaytSectionTab.AHLULBAYT },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("ahlulbayt_tab_imams")
                    ) {
                        Text(strings.ahlulbaytTabImams, maxLines = 1, fontSize = 11.sp)
                    }
                    SegmentedButton(
                        selected = selectedTab == AhlulbaytSectionTab.ULUL_AZM,
                        onClick = { selectedTab = AhlulbaytSectionTab.ULUL_AZM },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("ahlulbayt_tab_ulul_azm")
                    ) {
                        Text(strings.ahlulbaytTabUlulAzm, maxLines = 1, fontSize = 11.sp)
                    }
                    SegmentedButton(
                        selected = selectedTab == AhlulbaytSectionTab.ALL_PROPHETS,
                        onClick = { selectedTab = AhlulbaytSectionTab.ALL_PROPHETS },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("ahlulbayt_tab_all_prophets")
                    ) {
                        Text(strings.allProphetsTab, maxLines = 1, fontSize = 11.sp)
                    }
                }
            }

            // Hero Animated Intro Card
            item {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ahlulbayt_hero"
                ) { tab ->
                    SacredHeroBanner(
                        title = when (tab) {
                            AhlulbaytSectionTab.AHLULBAYT -> strings.ahlulbaytIntroTitle
                            AhlulbaytSectionTab.ULUL_AZM -> strings.ululAzmIntroTitle
                            AhlulbaytSectionTab.ALL_PROPHETS -> strings.allProphetsIntroTitle
                        },
                        body = when (tab) {
                            AhlulbaytSectionTab.AHLULBAYT -> AhlulbaytAndProphetsData.ahlulbaytIntroAr
                            AhlulbaytSectionTab.ULUL_AZM -> AhlulbaytAndProphetsData.ululAzmIntroAr
                            AhlulbaytSectionTab.ALL_PROPHETS -> AhlulbaytAndProphetsData.allProphetsIntroAr
                        },
                        nodeCount = when (tab) {
                            AhlulbaytSectionTab.AHLULBAYT -> 14
                            AhlulbaytSectionTab.ULUL_AZM -> 5
                            AhlulbaytSectionTab.ALL_PROPHETS -> 25
                        }
                    )
                }
            }

            when (selectedTab) {
                AhlulbaytSectionTab.AHLULBAYT -> {
                    items(AhlulbaytAndProphetsData.infallibles, key = { "inf_${it.id}" }) { person ->
                        InfallibleListCard(
                            person = person,
                            lang = lang,
                            onClick = { selectedInfallible = person }
                        )
                    }
                }
                AhlulbaytSectionTab.ULUL_AZM -> {
                    items(AhlulbaytAndProphetsData.ululAzmProphets, key = { "ua_${it.id}" }) { prophet ->
                        UlulAzmListCard(
                            prophet = prophet,
                            lang = lang,
                            onClick = { selectedProphet = prophet }
                        )
                    }
                }
                AhlulbaytSectionTab.ALL_PROPHETS -> {
                    items(AhlulbaytAndProphetsData.allProphets, key = { "ap_${it.id}" }) { prophet ->
                        AllProphetListCard(
                            prophet = prophet,
                            lang = lang,
                            onClick = { selectedAnyProphet = prophet }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    // Biography Bottom Sheet for Infallibles
    selectedInfallible?.let { person ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedInfallible = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            InfallibleBioSheetContent(
                person = person,
                lang = lang,
                isSpeaking = isSpeaking,
                isLoadingVoice = isLoadingVoice,
                onClose = { selectedInfallible = null },
                onListen = {
                    if (isSpeaking || isLoadingVoice) {
                        onStopVoice()
                    } else {
                        val speech = buildString {
                            append(person.nameAr)
                            append(". اسم الأب: ${person.fatherAr}.")
                            append(" اسم الأم: ${person.motherAr}.")
                            append(" وُلد في ${person.birthPlaceAr}، ${person.birthYearAr}.")
                            append(" ${person.bioAr}")
                        }
                        onListenText(speech, "ar")
                    }
                }
            )
        }
    }

    // Biography Bottom Sheet for Ulul Azm Prophets
    selectedProphet?.let { prophet ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedProphet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            UlulAzmBioSheetContent(
                prophet = prophet,
                lang = lang,
                isSpeaking = isSpeaking,
                isLoadingVoice = isLoadingVoice,
                onClose = { selectedProphet = null },
                onListen = {
                    if (isSpeaking || isLoadingVoice) {
                        onStopVoice()
                    } else {
                        val speech = "${prophet.nameAr}. ${prophet.epithetAr}. ${prophet.bioAr}"
                        onListenText(speech, "ar")
                    }
                }
            )
        }
    }

    // Detail Bottom Sheet for any of the 25 Prophets
    selectedAnyProphet?.let { prophet ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedAnyProphet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            AllProphetBioSheetContent(
                prophet = prophet,
                lang = lang,
                isSpeaking = isSpeaking,
                isLoadingVoice = isLoadingVoice,
                onClose = { selectedAnyProphet = null },
                onListen = {
                    if (isSpeaking || isLoadingVoice) {
                        onStopVoice()
                    } else {
                        val speech = "${prophet.nameAr}. ${prophet.peopleOrRoleAr}. مكان الولادة: ${prophet.birthPlaceAr}. ${prophet.bioAr}"
                        onListenText(speech, "ar")
                    }
                }
            )
        }
    }
}

@Composable
private fun SacredHeroBanner(
    title: String,
    body: String,
    nodeCount: Int
) {
    val infinite = rememberInfiniteTransition(label = "sacred_hero")
    val rot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
        label = "sacred_rot"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sacred_pulse"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, GoldBright.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF06372C),
                            Color(0xFF0E5A49),
                            Color(0xFF194B43)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f
                        drawCircle(GoldBright.copy(alpha = 0.16f * pulse), r * 0.96f, Offset(cx, cy))
                        drawCircle(GoldBright.copy(alpha = 0.45f), r * 0.72f, Offset(cx, cy), style = Stroke(2f))
                        rotate(rot, Offset(cx, cy)) {
                            for (i in 0 until nodeCount) {
                                val a = i * (2.0 * PI / nodeCount)
                                val px = cx + (cos(a) * r * 0.78f).toFloat()
                                val py = cy + (sin(a) * r * 0.78f).toFloat()
                                drawCircle(GoldBright, if (nodeCount <= 5) 5f else 3.2f, Offset(px, py))
                            }
                        }
                        drawCircle(GoldBright, r * 0.24f * pulse, Offset(cx, cy))
                    }
                    Text(
                        text = "$nodeCount",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0A2E25)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = Color(0xFFEAF5F0)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfallibleListCard(
    person: InfallibleBiography,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val accent = when (person.role) {
        InfallibleRole.PROPHET -> GoldBright
        InfallibleRole.SAYYIDA_FATIMA -> Color(0xFF28967B)
        InfallibleRole.IMAM_MAHDI -> SuccessGreen
        InfallibleRole.IMAM -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("infallible_card_${person.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (person.role == InfallibleRole.PROPHET || person.role == InfallibleRole.IMAM_MAHDI) 1.5.dp else 1.dp,
            color = accent.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = person.badgeNumber,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = if (person.role == InfallibleRole.PROPHET) Color(0xFFB5861D) else accent
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.displayName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = person.titleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = strings.tapToReadBio,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun UlulAzmListCard(
    prophet: UlulAzmProphet,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("ulul_azm_card_${prophet.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProphetStarEmblem(number = prophet.id, size = 54.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prophet.displayName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = prophet.epithetAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${strings.scriptureLabel}: ${prophet.scriptureAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProphetStarEmblem(number: Int, size: Dp) {
    val infinite = rememberInfiniteTransition(label = "prophet_star")
    val rot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Restart),
        label = "p_rot"
    )
    val emerald = MaterialTheme.colorScheme.primary
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f
            drawCircle(GoldBright.copy(alpha = 0.16f), r * 0.95f, Offset(cx, cy))
            rotate(rot, Offset(cx, cy)) {
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    drawLine(
                        GoldBright.copy(alpha = 0.8f),
                        Offset(cx + (cos(a) * r * 0.62f).toFloat(), cy + (sin(a) * r * 0.62f).toFloat()),
                        Offset(cx + (cos(a) * r * 0.88f).toFloat(), cy + (sin(a) * r * 0.88f).toFloat()),
                        3f,
                        StrokeCap.Round
                    )
                }
            }
            drawCircle(emerald, r * 0.56f, Offset(cx, cy))
        }
        Text(text = "$number", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
    }
}

@Composable
private fun InfallibleBioSheetContent(
    person: InfallibleBiography,
    lang: AppLanguage,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onClose: () -> Unit,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = person.badgeNumber,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Column {
                    Text(
                        text = person.displayName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = person.kunyahAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = strings.close)
            }
        }

        // Title Badge
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = person.titleAr,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
        }

        // Listen Button
        Button(
            onClick = onListen,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("bio_listen_button")
        ) {
            if (isLoadingVoice) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isLoadingVoice -> strings.loadingVoice
                    isSpeaking -> strings.stopVoice
                    else -> strings.listenBio
                },
                fontWeight = FontWeight.Bold
            )
        }

        // Structured Biography Fields Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BioInfoRow(Icons.Filled.Person, strings.bioFatherLabel, person.fatherAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.Person, strings.bioMotherLabel, person.motherAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.LocationOn, strings.bioBirthPlaceLabel, person.birthPlaceAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.CalendarMonth, strings.bioBirthYearLabel, person.birthYearAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.Verified, strings.bioDeathLabel, person.deathDateAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.LocationOn, strings.bioBurialLabel, person.burialPlaceAr)
            }
        }

        // Narrative Biography
        Text(
            text = strings.bioOverviewLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = person.displayBio(lang),
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Memorable Quote
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = person.quoteAr,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun UlulAzmBioSheetContent(
    prophet: UlulAzmProphet,
    lang: AppLanguage,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onClose: () -> Unit,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                ProphetStarEmblem(number = prophet.id, size = 48.dp)
                Column {
                    Text(
                        text = prophet.displayName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = prophet.epithetAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = strings.close)
            }
        }

        Button(
            onClick = onListen,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("prophet_bio_listen_button")
        ) {
            if (isLoadingVoice) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isLoadingVoice -> strings.loadingVoice
                    isSpeaking -> strings.stopVoice
                    else -> strings.listenBio
                },
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BioInfoRow(Icons.AutoMirrored.Filled.MenuBook, strings.scriptureLabel, prophet.scriptureAr)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.CalendarMonth, strings.eraLabel, prophet.eraAr)
            }
        }

        Text(
            text = strings.bioOverviewLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = prophet.displayBio(lang),
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "✦ ${strings.lessonLabel}: ${prophet.lessonAr}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun BioInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp).padding(top = 2.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AllProphetListCard(
    prophet: ProphetListItem,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("all_prophet_card_${prophet.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${prophet.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prophet.displayName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = strings.birthPlaceShortLabel,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = prophet.displayBirthPlace(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AllProphetBioSheetContent(
    prophet: ProphetListItem,
    lang: AppLanguage,
    isSpeaking: Boolean,
    isLoadingVoice: Boolean,
    onClose: () -> Unit,
    onListen: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                ProphetStarEmblem(number = prophet.id, size = 48.dp)
                Column {
                    Text(
                        text = prophet.displayName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = prophet.peopleOrRoleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = strings.close)
            }
        }

        Button(
            onClick = onListen,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("all_prophet_listen_button")
        ) {
            if (isLoadingVoice) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isLoadingVoice -> strings.loadingVoice
                    isSpeaking -> strings.stopVoice
                    else -> strings.listenBio
                },
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BioInfoRow(Icons.Filled.LocationOn, strings.bioBirthPlaceLabel, prophet.displayBirthPlace(lang))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                BioInfoRow(Icons.Filled.Verified, strings.eraLabel, prophet.peopleOrRoleAr)
            }
        }

        Text(
            text = strings.bioOverviewLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = prophet.bioAr,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
