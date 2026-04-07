package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : PreferencesRepository {

    override fun isVpnEnabled(): Flow<Boolean> = dataStore.vpnEnabled
    override suspend fun setVpnEnabled(enabled: Boolean) = dataStore.setVpnEnabled(enabled)

    override fun isAppBlockingEnabled(): Flow<Boolean> = dataStore.appBlockingEnabled
    override suspend fun setAppBlockingEnabled(enabled: Boolean) = dataStore.setAppBlockingEnabled(enabled)

    override fun isImageBlurEnabled(): Flow<Boolean> = dataStore.imageBlurEnabled
    override suspend fun setImageBlurEnabled(enabled: Boolean) = dataStore.setImageBlurEnabled(enabled)

    override fun isSafeSearchEnabled(): Flow<Boolean> = dataStore.safeSearchEnabled
    override suspend fun setSafeSearchEnabled(enabled: Boolean) = dataStore.setSafeSearchEnabled(enabled)

    override fun isAntiBypassEnabled(): Flow<Boolean> = dataStore.antiBypassEnabled
    override suspend fun setAntiBypassEnabled(enabled: Boolean) = dataStore.setAntiBypassEnabled(enabled)

    override fun isFirstLaunch(): Flow<Boolean> = dataStore.isFirstLaunch
    override suspend fun setFirstLaunch(isFirst: Boolean) = dataStore.setFirstLaunch(isFirst)
}
