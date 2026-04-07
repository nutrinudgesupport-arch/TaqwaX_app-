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

    @Inject
    lateinit var blocklistRepo: com.taqwax.app.domain.repository.BlocklistRepository

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private var activeBlockedPackages = setOf<String>()
    private var lastUrlScanTime = 0L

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

            // 3. Scan Universal Browsers for URLs (Heuristic DOM Crawler)
            val browsablePackages = setOf(
                "com.android.chrome", "com.sec.android.app.sbrowser", "org.mozilla.firefox",
                "com.opera.browser", "com.brave.browser", "com.duckduckgo.mobile.android",
                "com.microsoft.emmx", "com.UCMobile.intl"
            )
            
            if (browsablePackages.contains(packageName) || packageName.contains("browser") || packageName.contains("search")) {
                val now = System.currentTimeMillis()
                if (now - lastUrlScanTime < 1000L) return // Throttle DOM parsing to 1x per second to save battery
                lastUrlScanTime = now
                
                val nodeInfo = rootInActiveWindow ?: event.source ?: return
                
                // Recursively extract text from the DOM to confidently find the active URL
                val extractedUrls = extractUrlsFromNode(nodeInfo)
                
                if (extractedUrls.isNotEmpty()) {
                    // Offload intense SQL query to background IO thread
                    scope.launch {
                        for (url in extractedUrls) {
                            val normalized = url.lowercase()
                            
                            // 1. Basic Heuristics
                            val heuristicBlocked = normalized.contains("porn") || normalized.contains("adult") || normalized.contains("xxx") || normalized.contains("sex")
                            
                            // 2. Strict Offline Database O(1) Interceptor (Supabase Synced)
                            val sqlBlocked = blocklistRepo.isDomainBlocked(normalized)
                            
                            if (heuristicBlocked || sqlBlocked) {
                                Timber.w("Blocked website intercepted recursively. Heuristic: \$heuristicBlocked, SQL: \$sqlBlocked. URL: \$url")
                                blockApp(packageName)
                                break
                            }
                        }
                    }
                }
            }
        }
    }

    private fun extractUrlsFromNode(node: android.view.accessibility.AccessibilityNodeInfo?): List<String> {
        if (node == null) return emptyList()
        val urls = mutableListOf<String>()
        
        // Check if node is heavily likely to be an address bar or contains a loaded URL
        val text = node.text?.toString()
        val contentDesc = node.contentDescription?.toString()
        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        
        if (text != null && text.contains(".")) {
            if (node.isEditable || viewId.contains("url") || viewId.contains("address") || viewId.contains("browser")) {
                urls.add(text)
            }
        }
        
        // Recurse children
        for (i in 0 until node.childCount) {
            urls.addAll(extractUrlsFromNode(node.getChild(i)))
        }
        return urls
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
