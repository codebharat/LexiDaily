package com.lexidaily.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailSheet(
    word: DictionaryWord,
    activeUtteranceId: String?,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onLookupTerm: (String) -> Unit,
    onSpeakWord: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    onSpellWord: (String) -> Unit,
    onSpeakExample: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SourceBadge(source = word.source)
                    Text(
                        text = word.displayWord,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                }

                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (word.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Toggle bookmark",
                            tint = if (word.isFavorite) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { shareWord(context, word) }) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share word"
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete word",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            PronunciationBar(
                word = word.word,
                activeUtteranceId = activeUtteranceId,
                onSpeakWord = { onSpeakWord(word.word) },
                onSpeakSlow = { onSpeakSlow(word.word) },
                onSpellWord = { onSpellWord(word.word) }
            )

            WordMeaningsSection(
                meanings = word.meanings,
                fallbackPos = word.partOfSpeech,
                fallbackDefinition = word.primaryDefinition,
                fallbackExample = word.primaryExample,
                activeUtteranceId = activeUtteranceId,
                onSpeakExample = onSpeakExample
            )

            SynonymsAntonymsSection(
                synonyms = word.synonyms,
                antonyms = word.antonyms,
                onTermClick = onLookupTerm
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    dailyRefreshEnabled: Boolean,
    widgetTheme: WidgetTheme,
    wordLevel: com.lexidaily.app.domain.model.WordLevel,
    speechAccent: com.lexidaily.app.domain.model.SpeechAccent,
    lastWidgetError: String?,
    onToggleDailyRefresh: (Boolean) -> Unit,
    onSelectWidgetTheme: (WidgetTheme) -> Unit,
    onSelectWordLevel: (com.lexidaily.app.domain.model.WordLevel) -> Unit,
    onSelectSpeechAccent: (com.lexidaily.app.domain.model.SpeechAccent) -> Unit,
    onPinWidget: () -> Unit,
    onResetWidget: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Settings & Widget",
                style = MaterialTheme.typography.headlineSmall
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WORD LEVEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.lexidaily.app.domain.model.WordLevel.entries.forEach { level ->
                        FilterChip(
                            selected = wordLevel == level,
                            onClick = { onSelectWordLevel(level) },
                            label = {
                                Text(
                                    text = level.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
                Text(
                    text = wordLevel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRONUNCIATION ACCENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.lexidaily.app.domain.model.SpeechAccent.entries.forEach { accent ->
                        FilterChip(
                            selected = speechAccent == accent,
                            onClick = { onSelectSpeechAccent(accent) },
                            label = {
                                Text(
                                    text = accent.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
                Text(
                    text = "Uses your phone’s built-in offline Text-to-Speech voice. Tap an accent to preview it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Auto daily word refresh",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Updates the widget with a new word each morning around 8:00 AM.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = dailyRefreshEnabled,
                    onCheckedChange = onToggleDailyRefresh
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WIDGET THEME",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WidgetTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = widgetTheme == theme,
                            onClick = { onSelectWidgetTheme(theme) },
                            label = {
                                Text(
                                    text = theme.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onPinWidget()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Widget to Home Screen")
            }

            TextButton(
                onClick = {
                    onDismiss()
                    onResetWidget()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset & Refresh Widget Now")
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "FREE APIS & STATUS · v${com.lexidaily.app.BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "• Random Word API (random-word-api.herokuapp.com)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = "• Free Dictionary API (api.dictionaryapi.dev)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = "• Built-in 24-word offline fallback dictionary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (lastWidgetError.isNullOrBlank()) {
                            "Widget status: Ready"
                        } else {
                            "Last widget issue: $lastWidgetError"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (lastWidgetError.isNullOrBlank()) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ManualLookupDialog(
    isLookingUp: Boolean,
    onDismiss: () -> Unit,
    onSearch: (String) -> Unit
) {
    var word by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isLookingUp) onDismiss() },
        title = {
            Text(
                text = "Look up any word",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Search the Free Dictionary API directly for any English word.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    singleLine = true,
                    enabled = !isLookingUp,
                    placeholder = { Text("e.g. serendipity, lucid…") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isLookingUp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Searching dictionary…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSearch(word) },
                enabled = word.isNotBlank() && !isLookingUp
            ) {
                Text("Look Up")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLookingUp
            ) {
                Text("Cancel")
            }
        }
    )
}
