package com.taqwax.app.ui.splash

import androidx.lifecycle.ViewModel
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore,
) : ViewModel() {

    val isFirstLaunch: StateFlow<Boolean> = dataStore.isFirstLaunch
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val isOnboardingComplete: StateFlow<Boolean> = dataStore.isOnboardingComplete
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
}
