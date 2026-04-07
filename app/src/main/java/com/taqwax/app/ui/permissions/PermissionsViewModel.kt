package com.taqwax.app.ui.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore,
) : ViewModel() {

    private val _grantedPermissions = MutableStateFlow<Set<String>>(emptySet())
    val grantedPermissions: StateFlow<Set<String>> = _grantedPermissions.asStateFlow()

    fun markPermissionGranted(permissionId: String) {
        _grantedPermissions.value = _grantedPermissions.value + permissionId
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            dataStore.setOnboardingComplete(true)
            dataStore.setFirstLaunch(false)
        }
    }
}
