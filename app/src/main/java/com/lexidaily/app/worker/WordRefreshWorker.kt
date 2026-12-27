package com.lexidaily.app.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.lexidaily.app.LexiDailyApp
import com.lexidaily.app.widget.WordWidget
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class WordRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? LexiDailyApp ?: return Result.failure()
        val repository = app.container.wordRepository
        val isDailyCheck = inputData.getBoolean(KEY_IS_DAILY_CHECK, false)
        val forceNewWord = inputData.getBoolean(KEY_FORCE_NEW_WORD, false)

        return try {
            if (forceNewWord) {
                repository.setWidgetRefreshing(true)
                repository.fetchNewWord(isDailyRollover = false)
            } else if (isDailyCheck) {
                val prefs = app.container.wordPreferences.getSnapshot()
                if (!prefs.dailyRefreshEnabled) {
                    return Result.success()
                }
                repository.ensureDailyWord()
            } else {
                repository.setWidgetRefreshing(true)
                repository.fetchNewWord(isDailyRollover = false)
            }
            WordWidget().updateAllSafe(applicationContext)
            Result.success()
        } catch (_: Exception) {
            repository.setWidgetRefreshing(false)
            WordWidget().updateAllSafe(applicationContext)
            Result.retry()
        }
    }

    companion object {
        const val KEY_IS_DAILY_CHECK = "is_daily_check"
        const val KEY_FORCE_NEW_WORD = "force_new_word"
    }
}

object DailyWordScheduler {
    private const val DAILY_WORK_NAME = "lexidaily_daily_word_sync"
    private const val INSTANT_REFRESH_WORK_NAME = "lexidaily_instant_refresh"

    /**
     * Schedules a 24-hour periodic sync targeting 08:00 local time.
     * Note: Android WorkManager runs even without network constraints so
     * offline fallback works seamlessly if a user wakes up offline.
     */
    fun scheduleDailySync(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(DAILY_WORK_NAME)
            return
        }

        val initialDelayMillis = computeDelayUntilNextMorningMillis()
        val request = PeriodicWorkRequestBuilder<WordRefreshWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(WordRefreshWorker.KEY_IS_DAILY_CHECK to true))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun enqueueInstantRefresh(context: Context) {
        val request = OneTimeWorkRequestBuilder<WordRefreshWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setInputData(workDataOf(WordRefreshWorker.KEY_FORCE_NEW_WORD to true))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            INSTANT_REFRESH_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun computeDelayUntilNextMorningMillis(): Long {
        val now = LocalDateTime.now()
        var target = now.toLocalDate().atTime(8, 0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return Duration.between(now, target).toMillis().coerceAtLeast(TimeUnit.MINUTES.toMillis(15))
    }
}
