package com.taqwax.app.ui.protection

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.data.local.db.entity.BlockedAppEntity
import com.taqwax.app.domain.model.AppCategory
import com.taqwax.app.domain.model.BlockedApp
import com.taqwax.app.domain.repository.AppBlockingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtectionSettingsViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore,
    private val appBlockingRepository: AppBlockingRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    val isVpnEnabled: StateFlow<Boolean> = dataStore.vpnEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isAppBlockingEnabled: StateFlow<Boolean> = dataStore.appBlockingEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _apps = MutableStateFlow<List<BlockedApp>>(emptyList())
    val apps: StateFlow<List<BlockedApp>> = _apps.asStateFlow()

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val appList = pm.queryIntentActivities(intent, 0)
            
            // Get currently blocked package names from repo to merge state
            val blockedDbPkgs = appBlockingRepository.getBlockedPackageNames().first()

            val blockedApps = appList.map { resolveInfo ->
                val pkgName = resolveInfo.activityInfo.packageName
                BlockedApp(
                    packageName = pkgName,
                    appName = resolveInfo.loadLabel(pm).toString(),
                    isBlocked = blockedDbPkgs.contains(pkgName),
                    category = AppCategory.OTHER
                )
            }.sortedBy { it.appName.lowercase() }

            _apps.value = blockedApps
        }
    }

    fun toggleVpn(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.setVpnEnabled(enabled)
            // Need Intent to properly start VpnService... In production handled by Activity, but flag is good.
        }
    }

    fun toggleAppBlocking(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.setAppBlockingEnabled(enabled)
        }
    }

    fun setAppBlocked(packageName: String, blocked: Boolean) {
        viewModelScope.launch {
            appBlockingRepository.setAppBlocked(packageName, blocked)
            // Optimistic UI update
            _apps.value = _apps.value.map {
                if (it.packageName == packageName) it.copy(isBlocked = blocked) else it
            }
        }
    }
}
