package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.data.local.db.dao.ProtectionLogDao
import com.taqwax.app.domain.model.ProtectionState
import com.taqwax.app.domain.model.ProtectionStats
import com.taqwax.app.domain.model.VpnState
import com.taqwax.app.domain.repository.ProtectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProtectionRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore,
    private val logDao: ProtectionLogDao,
) : ProtectionRepository {

    override fun getProtectionState(): Flow<ProtectionState> =
        dataStore.protectionState.map { stateStr ->
            try {
                ProtectionState.valueOf(stateStr)
            } catch (e: Exception) {
                ProtectionState.FIRST_TIME
            }
        }

    override fun getVpnState(): Flow<VpnState> =
        // For simplicity, we derive VPN state based on the enabled toggle
        // In a real app, this would be backed by a VpnService callback
        dataStore.vpnEnabled.map { enabled ->
            if (enabled) VpnState.CONNECTED else VpnState.DISCONNECTED
        }

    override fun getProtectionStats(): Flow<ProtectionStats> =
        combine(
            combine(
                dataStore.daysProtected,
                dataStore.sitesBlocked,
                dataStore.appsBlocked
            ) { d, s, a -> Triple(d, s, a) },
            combine(
                dataStore.urgesDefeated,
                dataStore.currentStreak,
                dataStore.longestStreak
            ) { u, c, l -> Triple(u, c, l) }
        ) { (days, sites, apps), (urges, current, longest) ->
            ProtectionStats(days, sites, apps, urges, current, longest)
        }

    override suspend fun setProtectionState(state: ProtectionState) {
        dataStore.setProtectionState(state.name)
    }

    override suspend fun reportUrgeDefeated() {
        dataStore.incrementUrgesDefeated()
    }

    override suspend fun incrementSitesBlocked() {
        dataStore.incrementSitesBlocked()
    }

    override suspend fun incrementAppsBlocked() {
        dataStore.incrementAppsBlocked()
    }
}
