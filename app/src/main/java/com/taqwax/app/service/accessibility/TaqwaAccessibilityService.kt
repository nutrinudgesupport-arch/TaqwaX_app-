package com.taqwax.app.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.taqwax.app.domain.repository.AppBlockingRepository
import com.taqwax.app.ui.blocked.AppBlockedActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class TaqwaAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var appBlockingRepository: AppBlockingRepository

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private var activeBlockedPackages = setOf<String>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        Timber.d("TaqwaAccessibilityService Connected")

        appBlockingRepository.getBlockedPackageNames()
            .onEach { packages ->
                activeBlockedPackages = packages
                Timber.d("Updated blocked packages: ${packages.size}")
            }
            .launchIn(scope)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            val packageName = event.packageName?.toString() ?: return

            if (packageName == this.packageName) return // Don't block ourselves

            if (activeBlockedPackages.contains(packageName)) {
                Timber.w("Blocked app detected: $packageName")
                blockApp(packageName)
            }
        }
    }

    private fun blockApp(packageName: String) {
        // Launch overlay activity
        val intent = Intent(this, AppBlockedActivity::class.java).apply {
            putExtra("PACKAGE_NAME", packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)

        // Simulate HOME button press to really push it to background safely
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onInterrupt() {
        Timber.w("TaqwaAccessibilityService Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
