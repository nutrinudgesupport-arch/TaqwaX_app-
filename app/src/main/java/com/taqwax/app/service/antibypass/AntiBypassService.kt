package com.taqwax.app.service.antibypass

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.taqwax.app.MainActivity
import com.taqwax.app.TaqwaXApp
import com.taqwax.app.domain.repository.AccountabilityRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Service to ensure critical protection components are running.
 * If this service is killed unexpectedly, it will trigger accountability alerts
 * on next robust lifecycle launch (via BootReceiver or Activity).
 */
@AndroidEntryPoint
class AntiBypassService : Service() {

    @Inject
    lateinit var accountabilityRepo: AccountabilityRepository

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("Anti-Bypass Service started")
        startForeground(103, createNotification())
        
        monitorIntegrity()
        return START_STICKY
    }

    private fun monitorIntegrity() {
        scope.launch {
            val devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
            val componentName = android.content.ComponentName(this@AntiBypassService, com.taqwax.app.receiver.TaqwaDeviceAdminReceiver::class.java)
            val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager

            var wasCompromised = false

            while(true) {
                val isAdminActive = devicePolicyManager.isAdminActive(componentName)
                val isAccessibilityEnabled = accessibilityManager.isEnabled

                if (!isAdminActive || !isAccessibilityEnabled) {
                    if (!wasCompromised) {
                        wasCompromised = true
                        val reason = mutableListOf<String>()
                        if (!isAdminActive) reason.add("Device Admin Disabled")
                        if (!isAccessibilityEnabled) reason.add("Accessibility Disabled")
                        val violation = reason.joinToString(" and ")
                        
                        Timber.e("Integrity compromised: $violation")
                        accountabilityRepo.notifyPartnerOfBypass(violation)
                    }
                } else {
                    wasCompromised = false // Reset if they re-enable
                }
                
                delay(10000) // Check aggressively every 10 seconds
            }
        }
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, TaqwaXApp.CHANNEL_PROTECTION)
            .setContentTitle("TaqwaX Integrity Monitored")
            .setContentText("Core modules are active and secure.")
            .setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Timber.w("App was swiped away from recent tasks!")
        // Notify accountability partner if this happens during strict mode
        scope.launch {
            accountabilityRepo.notifyPartnerOfBypass("App Force Closed")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
        Timber.w("Anti-Bypass Service destroyed!")
        // We cannot reliably do network calls in onDestroy(), so we log it
        // and rely on WorkManager or next application launch to report.
    }
}
