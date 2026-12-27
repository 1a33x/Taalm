package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahEntity
import com.example.data.local.QuizScoreEntity
import com.example.data.local.SurahEntity
import com.example.i18n.LocalAppStrings
import com.example.ui.components.SparkleBurstOverlay
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KidsMint
import com.example.ui.theme.PrayerWarmAmber
import com.example.ui.theme.SuccessGreen

enum class QuizMode { COMPLETE_VERSE, ORDER_VERSES, GUESS_SURAH }

private data class McqQuestion(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctOption: String
)

private data class OrderQuestion(
    val surahName: String,
    val correctVerses: List<AyahEntity>,
    val shuffledVerses: List<AyahEntity>
)

@Composable
fun QuizScreen(
    surahs: List<SurahEntity>,
    cachedAyahs: List<AyahEntity>,
    recentScores: List<QuizScoreEntity>,
    onSuccessChime: () -> Unit,
    onWrongChime: () -> Unit,
    onSaveScore: (mode: String, score: Int, total: Int, bestStreak: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var activeMode by remember { mutableStateOf<QuizMode?>(null) }
    var sparkleTrigger by remember { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        if (activeMode == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = strings.quizTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.quizSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    QuizModeCard(
                        title = strings.modeCompleteVerse,
                        desc = strings.modeCompleteVerseDesc,
                        icon = Icons.Filled.AutoAwesome,
                        accent = MaterialTheme.colorScheme.primary,
                        tag = "quiz_mode_complete",
                        onClick = { activeMode = QuizMode.COMPLETE_VERSE }
                    )
                }
                item {
                    QuizModeCard(
                        title = strings.modeOrderVerses,
                        desc = strings.modeOrderVersesDesc,
                        icon = Icons.Filled.FormatListNumbered,
                        accent = PrayerWarmAmber,
                        tag = "quiz_mode_order",
                        onClick = { activeMode = QuizMode.ORDER_VERSES }
                    )
                }
                item {
                    QuizModeCard(
                        title = strings.modeGuessSurah,
                        desc = strings.modeGuessSurahDesc,
                        icon = Icons.Filled.MenuBook,
                        accent = KidsMint,
                        tag = "quiz_mode_guess",
                        onClick = { activeMode = QuizMode.GUESS_SURAH }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.recentScores,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (recentScores.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.noScoresYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(recentScores.take(6)) { s ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = when (s.mode) {
                                            QuizMode.COMPLETE_VERSE.name -> strings.modeCompleteVerse
                                            QuizMode.ORDER_VERSES.name -> strings.modeOrderVerses
                                            else -> strings.modeGuessSurah
                                        },
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${s.score} / ${s.total}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+${s.starsEarned}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeMode == QuizMode.ORDER_VERSES) {
            OrderVersesSession(
                surahs = surahs,
                cachedAyahs = cachedAyahs,
                onExit = { activeMode = null },
                onCorrect = {
                    sparkleTrigger++
                    onSuccessChime()
                },
                onWrong = onWrongChime,
                onFinished = { score, total, streak ->
                    onSaveScore(QuizMode.ORDER_VERSES.name, score, total, streak)
                }
            )
        } else {
            val mode = activeMode!!
            McqQuizSession(
                mode = mode,
                surahs = surahs,
                cachedAyahs = cachedAyahs,
                onExit = { activeMode = null },
                onCorrect = {
                    sparkleTrigger++
                    onSuccessChime()
                },
                onWrong = onWrongChime,
                onFinished = { score, total, streak ->
                    onSaveScore(mode.name, score, total, streak)
                }
            )
        }

        SparkleBurstOverlay(
            triggerKey = sparkleTrigger,
            modifier = Modifier.fillMaxSize(),
            accentColor = GoldBright
        )
    }
}

@Composable
private fun QuizModeCard(
    title: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = accent
            ) {
                Text(
                    text = strings.startQuiz,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun McqQuizSession(
    mode: QuizMode,
    surahs: List<SurahEntity>,
    cachedAyahs: List<AyahEntity>,
    onExit: () -> Unit,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    onFinished: (score: Int, total: Int, bestStreak: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var sessionSeed by remember { mutableIntStateOf(0) }

    val questions = remember(mode, cachedAyahs, sessionSeed) {
        val surahMap = surahs.associateBy { it.number }
        if (mode == QuizMode.COMPLETE_VERSE) {
            val candidates = cachedAyahs.filter { it.arabicText.split(" ").size >= 3 }.shuffled()
            val allLastWords = candidates.mapNotNull { it.arabicText.trim().split(" ").lastOrNull() }.distinct()
            candidates.take(5).map { ayah ->
                val words = ayah.arabicText.trim().split(" ")
                val missing = words.last()
                val prompt = words.dropLast(1).joinToString(" ") + " ........"
                val distractors = allLastWords.filter { it != missing }.shuffled().take(3)
                val opts = (distractors + missing).shuffled()
                McqQuestion(
                    prompt = prompt,
                    subtitle = surahMap[ayah.surahNumber]?.nameArabic ?: "",
                    options = opts,
                    correctOption = missing
                )
            }
        } else {
            val availableSurahNums = cachedAyahs.map { it.surahNumber }.distinct()
            val pool = cachedAyahs.shuffled().take(5)
            pool.map { ayah ->
                val correctName = surahMap[ayah.surahNumber]?.nameArabic ?: ""
                val distractors = availableSurahNums
                    .filter { it != ayah.surahNumber }
                    .mapNotNull { surahMap[it]?.nameArabic }
                    .shuffled()
                    .take(3)
                McqQuestion(
                    prompt = ayah.arabicText,
                    subtitle = strings.modeGuessSurah,
                    options = (distractors + correctName).shuffled(),
                    correctOption = correctName
                )
            }
        }
    }

    var idx by remember(sessionSeed) { mutableIntStateOf(0) }
    var score by remember(sessionSeed) { mutableIntStateOf(0) }
    var streak by remember(sessionSeed) { mutableIntStateOf(0) }
    var bestStreak by remember(sessionSeed) { mutableIntStateOf(0) }
    var picked by remember(idx, sessionSeed) { mutableStateOf<String?>(null) }
    var finished by remember(sessionSeed) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (finished || questions.isEmpty()) {
            QuizSummaryCard(
                score = score,
                total = questions.size,
                onPlayAgain = { sessionSeed++ },
                onExit = onExit
            )
            return
        }

        val q = questions[idx]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${strings.questionOf} ${idx + 1} / ${questions.size}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${strings.scoreLabel}: $score",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (idx + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = q.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = q.prompt,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 46.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        q.options.forEach { opt ->
            val isSelected = picked == opt
            val isCorrect = opt == q.correctOption
            val bgColor = when {
                picked == null -> MaterialTheme.colorScheme.surface
                isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                isSelected && !isCorrect -> ErrorRose.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surface
            }
            val borderCol = when {
                picked == null -> MaterialTheme.colorScheme.outlineVariant
                isCorrect -> SuccessGreen
                isSelected && !isCorrect -> ErrorRose
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable(enabled = picked == null) {
                        picked = opt
                        if (isCorrect) {
                            score++
                            streak++
                            if (streak > bestStreak) bestStreak = streak
                            onCorrect()
                        } else {
                            streak = 0
                            onWrong()
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.5.dp, borderCol)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = opt,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (picked != null && isCorrect) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (picked != null) {
            Text(
                text = if (picked == q.correctOption) strings.correctAnswer else "${strings.wrongAnswer} ${q.correctOption}",
                color = if (picked == q.correctOption) SuccessGreen else ErrorRose,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (idx + 1 < questions.size) {
                        idx++
                    } else {
                        finished = true
                        onFinished(score, questions.size, bestStreak)
                    }
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (idx + 1 < questions.size) strings.nextStep else strings.quizFinished)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onExit, shape = RoundedCornerShape(50)) {
            Text(strings.chooseAnotherMode)
        }
    }
}

@Composable
private fun OrderVersesSession(
    surahs: List<SurahEntity>,
    cachedAyahs: List<AyahEntity>,
    onExit: () -> Unit,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    onFinished: (score: Int, total: Int, bestStreak: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var seed by remember { mutableIntStateOf(0) }

    val question = remember(cachedAyahs, seed) {
        val grouped = cachedAyahs.groupBy { it.surahNumber }.filterValues { it.size in 3..6 }
        val pickedEntry = grouped.entries.toList().shuffled().firstOrNull()
        if (pickedEntry != null) {
            val surahName = surahs.firstOrNull { it.number == pickedEntry.key }?.nameArabic ?: ""
            val ordered = pickedEntry.value.sortedBy { it.numberInSurah }.take(4)
            OrderQuestion(surahName, ordered, ordered.shuffled())
        } else null
    }

    val chosenOrder = remember(seed) { mutableStateListOf<AyahEntity>() }
    var resultCorrect by remember(seed) { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (question == null) {
            QuizSummaryCard(score = 0, total = 0, onPlayAgain = { seed++ }, onExit = onExit)
            return
        }

        Text(
            text = question.surahName,
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = strings.orderInstruction,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))

        question.shuffledVerses.forEach { ayah ->
            val orderNum = chosenOrder.indexOf(ayah) + 1
            val isPicked = orderNum > 0
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable(enabled = resultCorrect == null) {
                        if (isPicked) {
                            chosenOrder.remove(ayah)
                        } else {
                            chosenOrder.add(ayah)
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isPicked) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isPicked) 1.8.dp else 1.dp,
                    color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isPicked) "$orderNum" else "?",
                                color = if (isPicked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = ayah.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (resultCorrect == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { chosenOrder.clear() }) {
                    Text(strings.clearOrder)
                }
                Button(
                    enabled = chosenOrder.size == question.correctVerses.size,
                    onClick = {
                        val ok = chosenOrder.map { it.numberInSurah } == question.correctVerses.map { it.numberInSurah }
                        resultCorrect = ok
                        if (ok) {
                            onCorrect()
                            onFinished(1, 1, 1)
                        } else {
                            onWrong()
                            onFinished(0, 1, 0)
                        }
                    }
                ) {
                    Text(strings.checkOrder)
                }
            }
        } else {
            Text(
                text = if (resultCorrect == true) strings.correctAnswer else strings.tryAgain,
                color = if (resultCorrect == true) SuccessGreen else ErrorRose,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = { seed++ }) {
                Text(strings.playAgain)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onExit) {
            Text(strings.chooseAnotherMode)
        }
    }
}

@Composable
private fun QuizSummaryCard(
    score: Int,
    total: Int,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(strings.quizFinished, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$score / $total",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.playAgain)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.chooseAnotherMode)
            }
        }
    }
}
