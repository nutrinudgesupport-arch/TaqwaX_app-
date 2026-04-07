package com.taqwax.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.taqwax.app.data.local.db.dao.ProtectionLogDao
import com.taqwax.app.domain.repository.AccountabilityRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import timber.log.Timber

/**
 * Periodically syncs protection logs and bypass attempts with the backend
 * to ensure Accountability Partners receive accurate reports.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val logDao: ProtectionLogDao,
    private val accountabilityRepo: AccountabilityRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            Timber.d("SyncWorker starting background sync...")

            // 1. Fetch unsynced logs (bypass attempts, blocks)
            val recentLogs = logDao.getRecentLogs(50).first()
            if (recentLogs.isEmpty()) {
                Timber.d("No new logs to sync.")
                return Result.success()
            }

            // 2. Identify bypass attempts specifically for instant alert
            val bypassAttempts = recentLogs.filter { it.type == "BYPASS_ATTEMPT" }
            if (bypassAttempts.isNotEmpty()) {
                accountabilityRepo.notifyPartnerOfBypass("Multiple bypass attempts detected on device.")
            }

            // 3. Clear logs older than 7 days to preserve device space
            val sevenDaysAgo = System.currentTimeMillis() - (7L * 24L * 60L * 60L * 1000L)
            logDao.deleteLogsBefore(sevenDaysAgo)

            Timber.d("SyncWorker completed successfully.")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncWorker failed.")
            Result.retry()
        }
    }
}
