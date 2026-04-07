package com.taqwax.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.taqwax.app.domain.repository.AppBlockingRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class PackageChangeReceiver : BroadcastReceiver() {

    @Inject
    lateinit var appBlockingRepository: AppBlockingRepository

    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.data?.schemeSpecificPart ?: return

        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                Intent.ACTION_PACKAGE_ADDED -> {
                    Timber.d("New package installed: $packageName")
                    // Default logic for new apps: Could be automatically blocked if strict mode
                }
                Intent.ACTION_PACKAGE_REMOVED -> {
                    val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                    if (!replacing) {
                        Timber.d("Package completely removed: $packageName")
                        // Clean up database rules for removed apps
                        appBlockingRepository.setAppBlocked(packageName, false)
                    }
                }
            }
        }
    }
}
