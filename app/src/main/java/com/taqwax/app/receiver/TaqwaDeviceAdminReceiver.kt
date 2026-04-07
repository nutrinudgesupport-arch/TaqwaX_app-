package com.taqwax.app.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import timber.log.Timber

/**
 * Handles Device Administration state.
 * Prevents easy uninstallation or force-stopping by users when in Weak Moments.
 */
class TaqwaDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Timber.d("Device Admin Enabled - Anti-Bypass Active")
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        // This message is shown to the user when they try to deactivate Device Admin
        return "Disabling Device Admin will compromise your digital protection and notify your accountability partner."
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Timber.w("Device Admin Disabled - Protection Compromised")
        // Trigger accountability partner notification logic here using a Worker or Service
    }
}
