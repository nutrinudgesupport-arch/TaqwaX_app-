package com.taqwax.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdentityViewModel @Inject constructor(
    private val dataStore: TaqwaXDataStore,
) : ViewModel() {

    fun setIdentityChoice(choiceId: String) {
        viewModelScope.launch {
            dataStore.setFirstLaunch(false)
        }
    }
}
