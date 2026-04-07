package com.taqwax.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.model.ProtectionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore,
) : ViewModel() {

    // Stats
    val currentStreak: StateFlow<Int> = dataStore.currentStreak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val urgesDefeated: StateFlow<Int> = dataStore.urgesDefeated
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
        
    val sitesBlocked: StateFlow<Long> = dataStore.sitesBlocked
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    // Parse the state string to enum
    val protectionState: StateFlow<ProtectionState> = dataStore.protectionState
        .map { stateStr ->
            try {
                ProtectionState.valueOf(stateStr)
            } catch (e: Exception) {
                ProtectionState.FIRST_TIME
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProtectionState.FIRST_TIME)

    fun changeProtectionState(state: ProtectionState) {
        viewModelScope.launch {
            dataStore.setProtectionState(state.name)
        }
    }
}
