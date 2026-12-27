package com.lexidaily.app

import android.app.Application
import com.lexidaily.app.di.AppContainer
import com.lexidaily.app.worker.DailyWordScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LexiDailyApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        appScope.launch {
            val prefs = container.wordPreferences.getSnapshot()
            DailyWordScheduler.scheduleDailySync(this@LexiDailyApp, prefs.dailyRefreshEnabled)
        }
    }
}
