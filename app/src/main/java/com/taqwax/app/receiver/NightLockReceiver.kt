package com.taqwax.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class NightLockReceiver : BroadcastReceiver() {
    
    @Inject
    lateinit var dataStore: TaqwaXDataStore

    companion object {
        const val ACTION_NIGHT_LOCK_START = "com.taqwax.app.NIGHT_LOCK_START"
        const val ACTION_NIGHT_LOCK_END = "com.taqwax.app.NIGHT_LOCK_END"
    }

    override fun onReceive(context: Context, intent: Intent) {
        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                ACTION_NIGHT_LOCK_START -> {
                    Timber.d("Night Lock active! Engaging full lockdown.")
                    // Activate strict blocking rules
                    dataStore.setAppBlockingEnabled(true)
                }
                ACTION_NIGHT_LOCK_END -> {
                    Timber.d("Night Lock ended. Restoring standard rules.")
                    // Can conditionally release if needed
                }
            }
        }
    }
}
