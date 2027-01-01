package com.lexidaily.app.ui.components

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.domain.model.WordMeaning
import com.lexidaily.app.domain.model.WordSource
import com.lexidaily.app.ui.theme.ExampleSentenceStyle
import com.lexidaily.app.widget.WordWidgetReceiver

fun shareWord(context: Context, word: DictionaryWord) {
    val lines = buildString {
        append(word.displayWord)
        if (!word.phonetic.isNullOrBlank()) append(" (${word.phonetic})")
        append(" — ${word.partOfSpeech}\n")
        append(word.primaryDefinition)
        if (!word.primaryExample.isNullOrBlank()) {
            append("\n\n“${word.primaryExample}”")
        }
        if (word.synonyms.isNotEmpty()) {
            append("\n\nSynonyms: ${word.synonyms.take(6).joinToString(", ")}")
        }
        if (word.antonyms.isNotEmpty()) {
            append("\nAntonyms: ${word.antonyms.take(6).joinToString(", ")}")
        }
        append("\n\n— Shared from LexiDaily")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Word of the Day: ${word.displayWord}")
        putExtra(Intent.EXTRA_TEXT, lines)
    }
    context.startActivity(Intent.createChooser(intent, "Share word"))
}

fun requestPinLexiWidget(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val provider = ComponentName(context, WordWidgetReceiver::class.java)
    if (manager.isRequestPinAppWidgetSupported) {
        val requested = manager.requestPinAppWidget(provider, null, null)
        if (!requested) {
            Toast.makeText(
                context,
                "Long-press your home screen → Widgets → LexiDaily to add it.",
                Toast.LENGTH_LONG
            ).show()
        }
    } else {
        Toast.makeText(
            context,
            "Long-press your home screen → Widgets → LexiDaily to add it.",
            Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
fun PartOfSpeechChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SourceBadge(source: WordSource, modifier: Modifier = Modifier) {
    val isLive = source == WordSource.LIVE_API
    val isLookup = source == WordSource.MANUAL_LOOKUP
    val bgColor = when {
        isLive -> MaterialTheme.colorScheme.secondaryContainer
        isLookup -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        isLive -> MaterialTheme.colorScheme.onSecondaryContainer
        isLookup -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when {
        isLive -> Icons.Rounded.CloudDone
        isLookup -> Icons.Rounded.Search
        else -> Icons.Rounded.CloudOff
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = source.label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                color = contentColor
            )
        }
    }
}

@Composable
fun PronunciationBar(
    word: String,
    activeUtteranceId: String?,
    onSpeakWord: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpellWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanKey = word.trim().lowercase()
    val wordActive = activeUtteranceId == "word:$cleanKey"
    val slowActive = activeUtteranceId == "slow:$cleanKey"
    val spellActive = activeUtteranceId == "spell:$cleanKey"

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AudioActionChip(
            label = "Listen",
            active = wordActive,
            icon = Icons.Rounded.VolumeUp,
            onClick = onSpeakWord
        )
        AudioActionChip(
            label = "0.7× Slow",
            active = slowActive,
            icon = Icons.Rounded.SlowMotionVideo,
            onClick = onSpeakSlow
        )
        AudioActionChip(
            label = "Spell",
            active = spellActive,
            icon = Icons.Rounded.Spellcheck,
            onClick = onSpellWord
        )
    }
}

@Composable
private fun AudioActionChip(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val bg = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) fg else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}

@Composable
fun WordMeaningsSection(
    meanings: List<WordMeaning>,
    fallbackPos: String,
    fallbackDefinition: String,
    fallbackExample: String?,
    activeUtteranceId: String? = null,
    onSpeakExample: ((String) -> Unit)? = null
) {
    val items = meanings.ifEmpty {
        listOf(
            WordMeaning(
                partOfSpeech = fallbackPos,
                definitions = listOf(
                    com.lexidaily.app.domain.model.WordDefinition(
                        definition = fallbackDefinition,
                        example = fallbackExample
                    )
                )
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "MEANINGS & EXAMPLES",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )

        items.forEach { meaning ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PartOfSpeechChip(text = meaning.partOfSpeech)

                    meaning.definitions.forEachIndexed { index, def ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = def.definition,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val exampleText = def.example
                                    if (!exampleText.isNullOrBlank()) {
                                        val isExampleSpeaking = activeUtteranceId ==
                                            "example:${exampleText.trim().trim('“', '”', '"').hashCode()}"
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "“$exampleText”",
                                                style = ExampleSentenceStyle,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (onSpeakExample != null) {
                                                IconButton(
                                                    onClick = { onSpeakExample(exampleText) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.VolumeUp,
                                                        contentDescription = "Listen to example sentence",
                                                        tint = if (isExampleSpeaking) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.secondary
                                                        },
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (index < meaning.definitions.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(top = 6.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SynonymsAntonymsSection(
    synonyms: List<String>,
    antonyms: List<String>,
    onTermClick: (String) -> Unit
) {
    if (synonyms.isEmpty() && antonyms.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (synonyms.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SYNONYMS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    synonyms.forEach { term ->
                        TermPill(
                            text = term,
                            bgColor = MaterialTheme.colorScheme.secondaryContainer,
                            textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = { onTermClick(term) }
                        )
                    }
                }
            }
        }

        if (antonyms.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ANTONYMS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    antonyms.forEach { term ->
                        TermPill(
                            text = term,
                            bgColor = MaterialTheme.colorScheme.primaryContainer,
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = { onTermClick(term) }
                        )
                    }
                }
            }
        }

        Text(
            text = "Tap any synonym or antonym to look it up.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TermPill(
    text: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun WidgetPreviewCard(
    word: DictionaryWord,
    theme: WidgetTheme,
    onPinClick: () -> Unit,
    onRefreshPreview: () -> Unit
) {
    val isDarkPreview = theme == WidgetTheme.MIDNIGHT
    val previewBg = when (theme) {
        WidgetTheme.PARCHMENT -> Color(0xFFFBF6EE)
        WidgetTheme.MIDNIGHT -> Color(0xFF181C20)
        WidgetTheme.DYNAMIC -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val previewTitle = when (theme) {
        WidgetTheme.PARCHMENT -> Color(0xFF1F1A17)
        WidgetTheme.MIDNIGHT -> Color(0xFFF7F2EA)
        WidgetTheme.DYNAMIC -> MaterialTheme.colorScheme.onSurface
    }
    val previewBody = when (theme) {
        WidgetTheme.PARCHMENT -> Color(0xFF3E352F)
        WidgetTheme.MIDNIGHT -> Color(0xFFD5DADF)
        WidgetTheme.DYNAMIC -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val previewAccent = if (isDarkPreview) Color(0xFFE58A70) else MaterialTheme.colorScheme.primary
    val previewChip = if (isDarkPreview) Color(0xFF262D34) else MaterialTheme.colorScheme.surfaceVariant
    val previewSage = if (isDarkPreview) Color(0xFF7CC0A4) else MaterialTheme.colorScheme.secondary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HOME SCREEN WIDGET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Miniature live preview matching the Glance layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(previewBg)
                    .border(
                        width = 1.dp,
                        color = if (isDarkPreview) Color(0xFF2C343C) else Color(0xFFE4D8C7),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (word.isDailyWord) "WORD OF THE DAY" else "LEXIDAILY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = previewAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(previewChip)
                                .clickable(onClick = onRefreshPreview),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh widget preview",
                                tint = previewSage,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Text(
                        text = word.displayWord,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = previewTitle
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(color = previewChip, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = word.partOfSpeech,
                                fontSize = 10.sp,
                                color = previewBody,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (!word.phonetic.isNullOrBlank()) {
                            Text(
                                text = word.phonetic,
                                fontSize = 11.sp,
                                color = previewBody.copy(alpha = 0.72f)
                            )
                        }
                    }

                    Text(
                        text = word.primaryDefinition,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = previewBody,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Button(
                onClick = onPinClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pin Widget to Home Screen",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun WordListCard(
    word: DictionaryWord,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word.displayWord,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (word.isDailyWord) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "DAILY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word.partOfSpeech,
                        style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "· ${word.shownDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = word.primaryDefinition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (word.isFavorite) {
                        Icons.Filled.Bookmark
                    } else {
                        Icons.Outlined.BookmarkBorder
                    },
                    contentDescription = if (word.isFavorite) "Remove bookmark" else "Save word",
                    tint = if (word.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
