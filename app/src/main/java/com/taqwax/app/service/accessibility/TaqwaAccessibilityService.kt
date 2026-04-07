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

            // 1. Check for basic app blocking
            if (activeBlockedPackages.contains(packageName)) {
                Timber.w("Blocked app detected: $packageName")
                blockApp(packageName)
                return
            }

            // 2. Anti-Bypass: Prevent accessing TaqwaX settings to uninstall or disable Accessibility
            if (packageName == "com.android.settings") {
                val textNodes = event.text.joinToString(" ").lowercase()
                if (textNodes.contains("taqwax") || textNodes.contains("taqwax app guard") || textNodes.contains("accessibility")) {
                    Timber.w("Tampering detected: Attempted to disable components")
                    blockApp(packageName)
                    return
                }
                
                // Also scan node tree strictly
                val rootNode = rootInActiveWindow
                if (rootNode != null) {
                    val taqwaNodes = rootNode.findAccessibilityNodeInfosByText("TaqwaX")
                    if (taqwaNodes.isNotEmpty()) {
                        blockApp(packageName)
                        return
                    }
                }
            }

            // 3. Scan Browsers for URLs
            if (packageName == "com.android.chrome" || packageName == "com.sec.android.app.sbrowser") {
                val nodeInfo = event.source ?: return
                // Find address bar
                val urlNodes = nodeInfo.findAccessibilityNodeInfosByViewId("com.android.chrome:id/url_bar")
                if (urlNodes.isNotEmpty()) {
                    val url = urlNodes[0].text?.toString() ?: ""
                    // Very basic URL checking - in production we match against Local Blocklist DB
                    if (url.contains("porn") || url.contains("adult") || url.contains("xxx")) {
                        Timber.w("Blocked website detected via URL bar: $url")
                        blockApp(packageName)
                    }
                }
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
