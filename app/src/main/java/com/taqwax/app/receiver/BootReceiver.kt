package com.taqwax.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.service.vpn.TaqwaVpnService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var dataStore: TaqwaXDataStore

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Timber.d("Received boot/update event. Restoring protection services...")
            
            CoroutineScope(Dispatchers.IO).launch {
                val vpnEnabled = dataStore.vpnEnabled.first()
                if (vpnEnabled) {
                    val vpnIntent = VpnService.prepare(context)
                    if (vpnIntent == null) {
                        val serviceIntent = Intent(context, TaqwaVpnService::class.java).apply {
                            action = TaqwaVpnService.ACTION_CONNECT
                        }
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent)
                        } else {
                            context.startService(serviceIntent)
                        }
                    } else {
                        Timber.w("Cannot start VPN automatically, user permission required.")
                    }
                }
                
                // Note: AccessibilityService automatically restarts on boot if enabled in System Settings.
                // We just need to handle VPN and periodic workers here.
            }
        }
    }
}
