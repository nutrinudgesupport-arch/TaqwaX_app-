package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.model.UninstallRequest
import com.taqwax.app.domain.repository.UninstallRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UninstallRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : UninstallRepository {

    override fun getUninstallRequest(): Flow<UninstallRequest?> {
        return combine(
            dataStore.uninstallRequested,
            dataStore.uninstallRequestedAt,
            dataStore.uninstallExpiresAt
        ) { requested, requestedAt, expiresAt ->
            if (requested) {
                UninstallRequest(isActive = true, requestedAt = requestedAt, expiresAt = expiresAt)
            } else null
        }
    }

    override suspend fun requestUninstall(): Result<UninstallRequest> {
        val now = System.currentTimeMillis()
        val delayMillis = 48 * 60 * 60 * 1000L // 48 hours
        val expiresAt = now + delayMillis

        dataStore.setUninstallRequested(true)
        dataStore.setUninstallRequestedAt(now)
        dataStore.setUninstallExpiresAt(expiresAt)

        return Result.success(UninstallRequest(isActive = true, requestedAt = now, expiresAt = expiresAt))
    }

    override suspend fun cancelUninstallRequest(): Result<Unit> {
        dataStore.setUninstallRequested(false)
        dataStore.setUninstallRequestedAt(0L)
        dataStore.setUninstallExpiresAt(0L)
        return Result.success(Unit)
    }

    override fun getRemainingTime(): Flow<Long> {
        val now = System.currentTimeMillis()
        return dataStore.uninstallExpiresAt.map { expiresAt ->
            val diff = expiresAt - now
            if (diff > 0) diff else 0L
        }
    }
}
