package com.taqwax.app.service.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.taqwax.app.MainActivity
import com.taqwax.app.R
import com.taqwax.app.TaqwaXApp
import com.taqwax.app.domain.model.VpnState
import com.taqwax.app.domain.repository.BlocklistRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class TaqwaVpnService : VpnService() {

    @Inject
    lateinit var blocklistRepository: BlocklistRepository

    private var vpnInterface: ParcelFileDescriptor? = null
    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    companion object {
        const val ACTION_CONNECT = "com.taqwax.app.START_VPN"
        const val ACTION_DISCONNECT = "com.taqwax.app.STOP_VPN"
        
        // Cloudflare Family DNS (Blocks malware and adult content)
        private const val DNS_PRIMARY = "1.1.1.3"
        private const val DNS_SECONDARY = "1.0.0.3"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> startVpn()
            ACTION_DISCONNECT -> stopVpn()
        }
        return START_STICKY
    }

    private fun startVpn() {
        if (vpnInterface != null) return

        Timber.d("Starting TaqwaX VPN Service...")
        startForeground(101, createNotification())

        scope.launch {
            try {
                val builder = Builder()
                    .setSession("TaqwaX Protection")
                    .setMtu(1500)
                    .addAddress("10.10.10.10", 32)
                    // We only add a dummy route. This forces the OS to use our VPN
                    // interface but doesn't actually route internet traffic into it,
                    // except for our specific DNS requests if we wanted to intercept them.
                    // By NOT routing 0.0.0.0/0, normal traffic flows over Wi-Fi/Mobile.
                    .addRoute("10.10.10.10", 32)
                    // Set secure family-safe DNS
                    .addDnsServer(DNS_PRIMARY)
                    .addDnsServer(DNS_SECONDARY)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setMetered(false)
                }

                vpnInterface = builder.establish()
                Timber.d("VPN Interface established successfully")

            } catch (e: Exception) {
                Timber.e(e, "Failed to establish VPN")
                stopSelf()
            }
        }
    }

    private fun stopVpn() {
        Timber.d("Stopping TaqwaX VPN Service...")
        try {
            vpnInterface?.close()
            vpnInterface = null
        } catch (e: IOException) {
            Timber.e(e, "Error closing VPN interface")
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = TaqwaXApp.CHANNEL_PROTECTION
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.vpn_notification_title))
            .setContentText(getString(R.string.vpn_notification_text))
            .setSmallIcon(android.R.drawable.sym_def_app_icon) // Using standard secure icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVpn()
        job.cancel()
    }
}
