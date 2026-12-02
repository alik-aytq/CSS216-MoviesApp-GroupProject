package com.example.moviesapp.data.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object MovieSyncScheduler {

    private const val PERIODIC_SYNC =
        "periodic_movie_sync"

    private const val MANUAL_SYNC =
        "manual_movie_sync"

    private fun networkConstraints(): Constraints {
        return Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    }

    fun schedule(context: Context) {
        val request =
            PeriodicWorkRequestBuilder<MovieSyncWorker>(
                24,
                TimeUnit.HOURS
            )
                .setConstraints(networkConstraints())
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                PERIODIC_SYNC,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }

    fun syncNow(context: Context) {
        val request =
            OneTimeWorkRequestBuilder<MovieSyncWorker>()
                .setConstraints(networkConstraints())
                .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                MANUAL_SYNC,
                ExistingWorkPolicy.KEEP,
                request
            )
    }
}
