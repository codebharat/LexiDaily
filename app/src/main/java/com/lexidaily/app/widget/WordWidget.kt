package com.lexidaily.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.CircularProgressIndicator
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lexidaily.app.LexiDailyApp
import com.lexidaily.app.MainActivity
import com.lexidaily.app.R
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.worker.DailyWordScheduler
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate

class WordWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WordWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        DailyWordScheduler.scheduleDailySync(context, enabled = true)
        DailyWordScheduler.enqueueInstantRefresh(context)
    }
}

/**
 * Fetches a new word directly inside the Glance ActionCallback coroutine (no expedited
 * WorkManager delay or missing getForegroundInfo crash), with a hard timeout and
 * NonCancellable cleanup so the spinner can never stay stuck.
 */
class RefreshWordAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? LexiDailyApp ?: return
        val repo = app.container.wordRepository
        val prefs = app.container.wordPreferences

        // Ignore duplicate taps only while an active (non-stale) refresh is in flight
        if (prefs.getSnapshot().isActivelyRefreshing()) {
            return
        }

        prefs.setWidgetRefreshing(true)
        prefs.setLastWidgetError(null)
        WordWidget().updateAllSafe(context)

        try {
            val fetched = withTimeoutOrNull(18_000L) {
                repo.fetchNewWord(isDailyRollover = false)
            }
            if (fetched == null) {
                prefs.setLastWidgetError("Refresh timed out after 18s.")
            }
        } catch (t: Throwable) {
            prefs.setLastWidgetError("${t.javaClass.simpleName}: ${t.message ?: "unknown error"}")
        } finally {
            withContext(NonCancellable) {
                prefs.setWidgetRefreshing(false)
                WordWidget().updateAllSafe(context)
            }
        }
    }
}

class ToggleFavoriteAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val wordId = parameters[WORD_ID_KEY] ?: return
        if (wordId <= 0L) return
        val app = context.applicationContext as? LexiDailyApp ?: return
        runCatching {
            app.container.wordRepository.toggleFavorite(wordId)
        }.onFailure { t ->
            app.container.wordPreferences.setLastWidgetError("Bookmark error: ${t.message}")
        }
        WordWidget().updateAllSafe(context)
    }

    companion object {
        val WORD_ID_KEY = ActionParameters.Key<Long>("extra_word_id")
    }
}

class WordWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, MEDIUM_SIZE, LARGE_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as LexiDailyApp
        val repository = app.container.wordRepository
        val prefsStore = app.container.wordPreferences

        val initialPrefs = prefsStore.getSnapshot()
        // Auto-heal any stale refreshing flag left behind if the OS killed a previous refresh
        if (initialPrefs.isWidgetRefreshing && !initialPrefs.isActivelyRefreshing()) {
            prefsStore.setWidgetRefreshing(false)
        }

        val initialWord = repository.getCurrentWordSnapshot() ?: repository.ensureDailyWord()

        val today = LocalDate.now().toString()
        if (initialPrefs.dailyRefreshEnabled && initialPrefs.lastDailyDate != today) {
            DailyWordScheduler.enqueueDailyCheck(context)
        }

        val refreshedPrefs = prefsStore.getSnapshot()

        provideContent {
            // Collect live Room & DataStore flows inside provideContent so updates
            // immediately recompose even while a Glance session is already warm.
            val liveWord by repository.currentWord.collectAsState(initial = initialWord)
            val livePrefs by repository.preferences.collectAsState(initial = refreshedPrefs)
            val wordToShow = liveWord ?: initialWord

            GlanceTheme {
                WordWidgetContent(
                    context = context,
                    word = wordToShow,
                    theme = livePrefs.widgetTheme,
                    isRefreshing = livePrefs.isActivelyRefreshing()
                )
            }
        }
    }

    suspend fun updateAllSafe(context: Context) {
        runCatching { updateAll(context) }
    }

    companion object {
        val COMPACT_SIZE = DpSize(140.dp, 110.dp)
        val MEDIUM_SIZE = DpSize(250.dp, 110.dp)
        val LARGE_SIZE = DpSize(250.dp, 190.dp)
        const val EXTRA_WORD_ID = "extra_word_id"
    }
}

private data class WidgetPalette(
    val background: ColorProvider,
    val title: ColorProvider,
    val accent: ColorProvider,
    val body: ColorProvider,
    val subtle: ColorProvider,
    val chipBg: ColorProvider,
    val chipText: ColorProvider,
    val iconTint: ColorProvider,
    val divider: ColorProvider
)

@Composable
private fun resolvePalette(theme: WidgetTheme): WidgetPalette = when (theme) {
    WidgetTheme.PARCHMENT -> WidgetPalette(
        background = ColorProvider(day = Color(0xFFFBF6EE), night = Color(0xFF1F1C18)),
        title = ColorProvider(day = Color(0xFF1F1A17), night = Color(0xFFF5EDE2)),
        accent = ColorProvider(day = Color(0xFFB84A32), night = Color(0xFFE58A70)),
        body = ColorProvider(day = Color(0xFF3E352F), night = Color(0xFFDCD2C5)),
        subtle = ColorProvider(day = Color(0xFF74685E), night = Color(0xFFA79A8D)),
        chipBg = ColorProvider(day = Color(0xFFF1E5D5), night = Color(0xFF322B24)),
        chipText = ColorProvider(day = Color(0xFF5A483C), night = Color(0xFFE7D7C5)),
        iconTint = ColorProvider(day = Color(0xFF3D6B59), night = Color(0xFF7CC0A4)),
        divider = ColorProvider(day = Color(0xFFE4D8C7), night = Color(0xFF3A322A))
    )

    WidgetTheme.MIDNIGHT -> WidgetPalette(
        background = ColorProvider(Color(0xFF181C20)),
        title = ColorProvider(Color(0xFFF7F2EA)),
        accent = ColorProvider(Color(0xFFE58A70)),
        body = ColorProvider(Color(0xFFD5DADF)),
        subtle = ColorProvider(Color(0xFF93A0AA)),
        chipBg = ColorProvider(Color(0xFF262D34)),
        chipText = ColorProvider(Color(0xFFCFE4DA)),
        iconTint = ColorProvider(Color(0xFF7CC0A4)),
        divider = ColorProvider(Color(0xFF2C343C))
    )

    WidgetTheme.DYNAMIC -> WidgetPalette(
        background = GlanceTheme.colors.widgetBackground,
        title = GlanceTheme.colors.onSurface,
        accent = GlanceTheme.colors.primary,
        body = GlanceTheme.colors.onSurfaceVariant,
        subtle = GlanceTheme.colors.onSurfaceVariant,
        chipBg = GlanceTheme.colors.secondaryContainer,
        chipText = GlanceTheme.colors.onSecondaryContainer,
        iconTint = GlanceTheme.colors.primary,
        divider = GlanceTheme.colors.outline
    )
}

@Composable
private fun WordWidgetContent(
    context: Context,
    word: DictionaryWord,
    theme: WidgetTheme,
    isRefreshing: Boolean
) {
    val size = LocalSize.current
    val palette = resolvePalette(theme)
    val isCompact = size.width < 220.dp
    val isLarge = size.height >= 175.dp && size.width >= 220.dp

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(WordWidget.EXTRA_WORD_ID, word.id)
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(palette.background)
            .padding(if (isCompact) 12.dp else 16.dp)
            .clickable(actionStartActivity(openAppIntent))
    ) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Header row: badge + quick actions
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRefreshing) {
                        "FETCHING..."
                    } else if (isCompact) {
                        "DAILY"
                    } else if (word.isDailyWord) {
                        "WORD OF THE DAY"
                    } else {
                        "LEXIDAILY"
                    },
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )

                if (!isCompact) {
                    Image(
                        provider = ImageProvider(
                            if (word.isFavorite) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
                        ),
                        contentDescription = if (word.isFavorite) "Remove favorite" else "Save favorite",
                        colorFilter = androidx.glance.ColorFilter.tint(
                            if (word.isFavorite) palette.accent else palette.subtle
                        ),
                        modifier = GlanceModifier
                            .size(28.dp)
                            .cornerRadius(14.dp)
                            .padding(5.dp)
                            .clickable(
                                actionRunCallback<ToggleFavoriteAction>(
                                    actionParametersOf(ToggleFavoriteAction.WORD_ID_KEY to word.id)
                                )
                            )
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                }

                if (isRefreshing) {
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .clickable(actionRunCallback<RefreshWordAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = GlanceModifier.size(16.dp),
                            color = palette.accent
                        )
                    }
                } else {
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .cornerRadius(14.dp)
                            .background(palette.chipBg)
                            .clickable(actionRunCallback<RefreshWordAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_refresh),
                            contentDescription = "New word",
                            colorFilter = androidx.glance.ColorFilter.tint(palette.iconTint),
                            modifier = GlanceModifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(if (isCompact) 6.dp else 4.dp))

            // Headword
            Text(
                text = word.displayWord,
                style = TextStyle(
                    color = palette.title,
                    fontSize = when {
                        isCompact -> 19.sp
                        isLarge -> 26.sp
                        else -> 22.sp
                    },
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )

            // Part of speech + phonetic row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = GlanceModifier.padding(top = 2.dp, bottom = 6.dp)
            ) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(6.dp)
                        .background(palette.chipBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = word.partOfSpeech,
                        style = TextStyle(
                            color = palette.chipText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }

                if (!isCompact && !word.phonetic.isNullOrBlank()) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = word.phonetic,
                        style = TextStyle(
                            color = palette.subtle,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            // Primary definition
            Text(
                text = word.primaryDefinition,
                style = TextStyle(
                    color = palette.body,
                    fontSize = if (isCompact) 11.sp else 12.5.sp
                ),
                maxLines = when {
                    isCompact -> 3
                    isLarge -> 4
                    else -> 2
                }
            )

            // Extended content on large widgets (example sentence + synonyms)
            if (isLarge) {
                if (!word.primaryExample.isNullOrBlank()) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.divider)
                    ) {}
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = "“${word.primaryExample}”",
                        style = TextStyle(
                            color = palette.subtle,
                            fontSize = 11.5.sp,
                            fontStyle = FontStyle.Italic
                        ),
                        maxLines = 2
                    )
                }

                if (word.synonyms.isNotEmpty()) {
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = "Syn: ${word.synonyms.take(4).joinToString(" · ")}",
                        style = TextStyle(
                            color = palette.iconTint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
