package com.lexidaily.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.ui.components.PartOfSpeechChip
import com.lexidaily.app.ui.components.SourceBadge
import com.lexidaily.app.ui.components.SynonymsAntonymsSection
import com.lexidaily.app.ui.components.WidgetPreviewCard
import com.lexidaily.app.ui.components.WordMeaningsSection
import com.lexidaily.app.ui.components.requestPinLexiWidget
import com.lexidaily.app.ui.components.shareWord
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    word: DictionaryWord?,
    isLoading: Boolean,
    isRefreshing: Boolean,
    widgetTheme: WidgetTheme,
    wordLevel: com.lexidaily.app.domain.model.WordLevel,
    activeUtteranceId: String?,
    onRefresh: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onLookupTerm: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onSpellWord: (String) -> Unit,
    onSpeakExample: (String) -> Unit
) {
    val context = LocalContext.current

    if (isLoading && word == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Fetching today’s word…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    if (word == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ready for your first word",
                    style = MaterialTheme.typography.headlineSmall
                )
                Button(onClick = onRefresh) {
                    Text("Fetch Word")
                }
            }
        }
        return
    }

    val spinTransition = rememberInfiniteTransition(label = "refreshSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinAngle"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HeroWordCard(
                word = word,
                wordLevel = wordLevel,
                activeUtteranceId = activeUtteranceId,
                isRefreshing = isRefreshing,
                spinAngle = if (isRefreshing) spinAngle else 0f,
                onRefresh = onRefresh,
                onToggleFavorite = { onToggleFavorite(word.id) },
                onShare = { shareWord(context, word) },
                onOpenSettings = onOpenSettings,
                onSpeakWord = { onSpeakWord(word.word) },
                onSpeakSlow = { onSpeakSlow(word.word) },
                onSpellWord = { onSpellWord(word.word) }
            )
        }

        item {
            WordMeaningsSection(
                meanings = word.meanings,
                fallbackPos = word.partOfSpeech,
                fallbackDefinition = word.primaryDefinition,
                fallbackExample = word.primaryExample,
                activeUtteranceId = activeUtteranceId,
                onSpeakExample = onSpeakExample
            )
        }

        if (word.synonyms.isNotEmpty() || word.antonyms.isNotEmpty()) {
            item {
                SynonymsAntonymsSection(
                    synonyms = word.synonyms,
                    antonyms = word.antonyms,
                    onTermClick = onLookupTerm
                )
            }
        }

        item {
            WidgetPreviewCard(
                word = word,
                theme = widgetTheme,
                onPinClick = { requestPinLexiWidget(context) },
                onRefreshPreview = onRefresh
            )
        }
    }
}

@Composable
private fun HeroWordCard(
    word: DictionaryWord,
    wordLevel: com.lexidaily.app.domain.model.WordLevel,
    activeUtteranceId: String?,
    isRefreshing: Boolean,
    spinAngle: Float,
    onRefresh: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onOpenSettings: () -> Unit,
    onSpeakWord: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpellWord: () -> Unit
) {
    val prettyDate = runCatching {
        LocalDate.parse(word.shownDate)
            .format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault()))
    }.getOrDefault(word.shownDate)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (word.isDailyWord) "WORD OF THE DAY" else "DISCOVERED WORD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$prettyDate · ${wordLevel.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Surface(
                    onClick = onOpenSettings,
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    SourceBadge(source = word.source)
                }
            }

            Text(
                text = word.displayWord,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PartOfSpeechChip(text = word.partOfSpeech)
                if (!word.phonetic.isNullOrBlank()) {
                    Text(
                        text = word.phonetic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            com.lexidaily.app.ui.components.PronunciationBar(
                word = word.word,
                activeUtteranceId = activeUtteranceId,
                onSpeakWord = onSpeakWord,
                onSpeakSlow = onSpeakSlow,
                onSpellWord = onSpellWord
            )

            Text(
                text = word.primaryDefinition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(spinAngle)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRefreshing) "Fetching…" else "New Word",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (word.isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = if (word.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (word.isFavorite) "Remove favorite" else "Save word",
                        tint = if (word.isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share word",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
