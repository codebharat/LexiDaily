package com.lexidaily.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lexidaily.app.ui.AppTab
import com.lexidaily.app.ui.LexiDailyViewModel
import com.lexidaily.app.ui.components.ManualLookupDialog
import com.lexidaily.app.ui.components.SettingsSheet
import com.lexidaily.app.ui.components.WordDetailSheet
import com.lexidaily.app.ui.components.requestPinLexiWidget
import com.lexidaily.app.ui.screens.FavoritesScreen
import com.lexidaily.app.ui.screens.HistoryScreen
import com.lexidaily.app.ui.screens.TodayScreen
import com.lexidaily.app.ui.theme.LexiDailyTheme
import com.lexidaily.app.widget.WordWidget

class MainActivity : ComponentActivity() {

    private val viewModel: LexiDailyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleWidgetIntent(intent)

        setContent {
            LexiDailyTheme {
                LexiDailyAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        val wordId = intent?.getLongExtra(WordWidget.EXTRA_WORD_ID, -1L) ?: -1L
        if (wordId > 0L) {
            viewModel.openWordFromWidget(wordId)
            intent?.removeExtra(WordWidget.EXTRA_WORD_ID)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LexiDailyAppRoot(viewModel: LexiDailyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeFeedback()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (state.selectedTab) {
                            AppTab.TODAY -> "LexiDaily"
                            AppTab.HISTORY -> "Word History"
                            AppTab.FAVORITES -> "Favorites"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.setShowLookupDialog(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Look up word"
                        )
                    }
                    IconButton(onClick = { viewModel.setShowSettings(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Settings and widget"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = state.selectedTab == tab
                    val icon = when (tab) {
                        AppTab.TODAY -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                        AppTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
                        AppTab.FAVORITES -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.selectedTab) {
                AppTab.TODAY -> TodayScreen(
                    word = state.currentWord,
                    isLoading = state.isLoading,
                    isRefreshing = state.isRefreshing,
                    widgetTheme = state.widgetTheme,
                    wordLevel = state.wordLevel,
                    activeUtteranceId = state.activeUtteranceId,
                    onRefresh = viewModel::refreshWord,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onLookupTerm = { viewModel.lookupWord(it, closeDialogOnSuccess = false) },
                    onOpenSettings = { viewModel.setShowSettings(true) },
                    onSpeakWord = { viewModel.speakWord(it, slow = false) },
                    onSpeakSlow = { viewModel.speakWord(it, slow = true) },
                    onSpellWord = viewModel::spellWord,
                    onSpeakExample = viewModel::speakExample
                )

                AppTab.HISTORY -> HistoryScreen(
                    words = state.filteredHistory,
                    totalCount = state.history.size,
                    query = state.historyQuery,
                    onQueryChange = viewModel::setHistoryQuery,
                    onWordClick = viewModel::openWordDetail,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onClearHistory = viewModel::clearNonFavoriteHistory
                )

                AppTab.FAVORITES -> FavoritesScreen(
                    words = state.filteredFavorites,
                    totalCount = state.favorites.size,
                    query = state.favoritesQuery,
                    onQueryChange = viewModel::setFavoritesQuery,
                    onWordClick = viewModel::openWordDetail,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onExploreToday = { viewModel.selectTab(AppTab.TODAY) }
                )
            }
        }
    }

    state.detailWord?.let { detail ->
        WordDetailSheet(
            word = detail,
            activeUtteranceId = state.activeUtteranceId,
            onDismiss = viewModel::closeWordDetail,
            onToggleFavorite = { viewModel.toggleFavorite(detail.id) },
            onDelete = { viewModel.deleteWord(detail.id) },
            onLookupTerm = { term ->
                viewModel.closeWordDetail()
                viewModel.lookupWord(term, closeDialogOnSuccess = false)
            },
            onSpeakWord = { viewModel.speakWord(it, slow = false) },
            onSpeakSlow = { viewModel.speakWord(it, slow = true) },
            onSpellWord = viewModel::spellWord,
            onSpeakExample = viewModel::speakExample
        )
    }

    if (state.showSettings) {
        SettingsSheet(
            dailyRefreshEnabled = state.dailyRefreshEnabled,
            widgetTheme = state.widgetTheme,
            wordLevel = state.wordLevel,
            speechAccent = state.speechAccent,
            lastWidgetError = state.lastWidgetError,
            onToggleDailyRefresh = viewModel::setDailyRefreshEnabled,
            onSelectWidgetTheme = viewModel::setWidgetTheme,
            onSelectWordLevel = viewModel::setWordLevel,
            onSelectSpeechAccent = viewModel::setSpeechAccent,
            onPinWidget = { requestPinLexiWidget(context) },
            onResetWidget = viewModel::resetAndRefreshWidget,
            onDismiss = { viewModel.setShowSettings(false) }
        )
    }

    if (state.showLookupDialog) {
        ManualLookupDialog(
            isLookingUp = state.isLookingUp,
            onDismiss = { viewModel.setShowLookupDialog(false) },
            onSearch = { viewModel.lookupWord(it, closeDialogOnSuccess = true) }
        )
    }
}
