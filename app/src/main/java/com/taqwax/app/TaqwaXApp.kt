package com.taqwax.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class TaqwaXApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var blocklistRepo: com.taqwax.app.domain.repository.BlocklistRepository

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // Create notification channels
        createNotificationChannels()

        // Init strict offline protection baselines
        CoroutineScope(Dispatchers.IO).launch {
            blocklistRepo.updateBlocklist()
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(
                if (BuildConfig.DEBUG) android.util.Log.DEBUG
                else android.util.Log.ERROR
            )
            .build()

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        val channels = listOf(
            NotificationChannel(
                CHANNEL_PROTECTION,
                getString(R.string.channel_protection),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows the current protection status"
                setShowBadge(false)
            },
            NotificationChannel(
                CHANNEL_ALERTS,
                getString(R.string.channel_alerts),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important security alerts and bypass attempts"
                enableVibration(true)
            },
            NotificationChannel(
                CHANNEL_NIGHT_LOCK,
                getString(R.string.channel_night_lock),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Night lock activation and deactivation"
            },
            NotificationChannel(
                CHANNEL_ACCOUNTABILITY,
                getString(R.string.channel_accountability),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Accountability partner notifications"
            }
        )

        notificationManager.createNotificationChannels(channels)
    }

    companion object {
        const val CHANNEL_PROTECTION = "taqwax_protection"
        const val CHANNEL_ALERTS = "taqwax_alerts"
        const val CHANNEL_NIGHT_LOCK = "taqwax_night_lock"
        const val CHANNEL_ACCOUNTABILITY = "taqwax_accountability"
    }
}
