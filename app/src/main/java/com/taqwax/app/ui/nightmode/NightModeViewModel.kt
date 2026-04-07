package com.taqwax.app.ui.nightmode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NightModeViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : ViewModel() {

    val enabled: StateFlow<Boolean> = dataStore.nightLockEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val startHour: StateFlow<Int> = dataStore.nightLockStartHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 22)

    val endHour: StateFlow<Int> = dataStore.nightLockEndHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 6)

    fun toggleEnabled(isEnabled: Boolean) {
        viewModelScope.launch {
            dataStore.setNightLockEnabled(isEnabled)
            // Schedule AlarmManager intent here
        }
    }
}
