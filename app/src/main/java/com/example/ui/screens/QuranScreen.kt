package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.SurahEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.IslamicStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SuccessGreen

private enum class SurahFilter { ALL, MECCAN, MEDINAN, DOWNLOADED, BOOKMARKS }

@Composable
fun QuranScreen(
    surahs: List<SurahEntity>,
    bookmarks: List<BookmarkEntity>,
    downloadedAudio: List<DownloadedAudioEntity>,
    onSelectSurah: (SurahEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SurahFilter.ALL) }

    val downloadedSurahNums = remember(downloadedAudio) {
        downloadedAudio.map { it.surahNumber }.toSet()
    }

    val filteredSurahs by remember(surahs, query, filter, downloadedSurahNums) {
        derivedStateOf {
            surahs.filter { s ->
                val matchesQuery = query.isBlank() ||
                    s.nameArabic.contains(query, ignoreCase = true) ||
                    s.englishName.contains(query, ignoreCase = true) ||
                    s.englishTranslation.contains(query, ignoreCase = true) ||
                    s.number.toString() == query.trim()

                val matchesFilter = when (filter) {
                    SurahFilter.ALL -> true
                    SurahFilter.MECCAN -> s.revelationType.equals("Meccan", ignoreCase = true)
                    SurahFilter.MEDINAN -> s.revelationType.equals("Medinan", ignoreCase = true)
                    SurahFilter.DOWNLOADED -> s.number in downloadedSurahNums
                    SurahFilter.BOOKMARKS -> true
                }
                matchesQuery && matchesFilter
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.surahsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Search bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchSurahHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter chips row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                val chips = listOf(
                    SurahFilter.ALL to strings.filterAll,
                    SurahFilter.MECCAN to strings.filterMeccan,
                    SurahFilter.MEDINAN to strings.filterMedinan,
                    SurahFilter.DOWNLOADED to strings.filterDownloaded,
                    SurahFilter.BOOKMARKS to strings.filterBookmarks
                )
                items(chips) { (mode, label) ->
                    FilterChip(
                        selected = filter == mode,
                        onClick = { filter = mode },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("quran_filter_${mode.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filter == SurahFilter.BOOKMARKS) {
                if (bookmarks.isEmpty()) {
                    EmptyStateBox(text = strings.noResults)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(bookmarks, key = { "${it.surahNumber}:${it.ayahNumber}" }) { bm ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        surahs.firstOrNull { it.number == bm.surahNumber }?.let(onSelectSurah)
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Bookmark,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${bm.surahNameArabic} • ${strings.ayahLabel} ${bm.ayahNumber}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = bm.snippet,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 18.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (filteredSurahs.isEmpty()) {
                    EmptyStateBox(text = strings.noResults)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            val hasAudio = surah.number in downloadedSurahNums
                            SurahRowCard(
                                surah = surah,
                                hasOfflineAudio = hasAudio,
                                lang = lang,
                                onClick = { onSelectSurah(surah) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahEntity,
    hasOfflineAudio: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.number}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IslamicStarBadge(
                numberText = surah.number.toString(),
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.EN) surah.englishName else surah.nameArabic,
                    fontFamily = if (lang == AppLanguage.EN) MaterialTheme.typography.titleMedium.fontFamily else AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (lang == AppLanguage.EN) 16.sp else 21.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val revLabel = if (surah.revelationType.equals("Meccan", true)) strings.meccan else strings.medinan
                    Text(
                        text = "$revLabel • ${strings.versesCount} ${surah.numberOfAyahs}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (surah.isTextCached) {
                        Icon(
                            imageVector = Icons.Filled.OfflinePin,
                            contentDescription = strings.offlineReady,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    if (hasOfflineAudio) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SuccessGreen.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = strings.audioDownloaded,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = strings.offlineReady,
                                    fontSize = 10.sp,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (lang == AppLanguage.EN) surah.nameArabic else surah.englishName,
                fontFamily = if (lang == AppLanguage.EN) AmiriFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                fontSize = if (lang == AppLanguage.EN) 18.sp else 12.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyStateBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
