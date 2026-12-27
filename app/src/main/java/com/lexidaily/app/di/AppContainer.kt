package com.lexidaily.app.di

import android.content.Context
import com.lexidaily.app.data.local.DataStoreWordPreferences
import com.lexidaily.app.data.local.LexiDailyDatabase
import com.lexidaily.app.data.local.WordPreferences
import com.lexidaily.app.data.remote.FreeDictionaryRemoteDataSource
import com.lexidaily.app.data.repository.DefaultWordRepository
import com.lexidaily.app.data.repository.WordRepository
import com.lexidaily.app.widget.WordWidget

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: LexiDailyDatabase by lazy {
        LexiDailyDatabase.create(appContext)
    }

    val wordPreferences: WordPreferences by lazy {
        DataStoreWordPreferences(appContext)
    }

    private val remoteDataSource: FreeDictionaryRemoteDataSource by lazy {
        FreeDictionaryRemoteDataSource()
    }

    val wordRepository: WordRepository by lazy {
        DefaultWordRepository(
            wordDao = database.wordDao(),
            preferencesStore = wordPreferences,
            remoteDataSource = remoteDataSource,
            onWidgetSyncRequested = {
                WordWidget().updateAllSafe(appContext)
            }
        )
    }
}
