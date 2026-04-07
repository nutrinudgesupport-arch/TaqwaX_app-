package com.taqwax.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.taqwax.app.domain.repository.NightLockRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.util.Calendar

@HiltWorker
class NightLockWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val nightLockRepository: NightLockRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Timber.d("NightLockWorker executing scheduled evaluation...")
        
        try {
            val schedule = nightLockRepository.getNightLockSchedule().first()
            if (!schedule.isEnabled) {
                nightLockRepository.deactivateNightLock()
                return Result.success()
            }

            val calendar = Calendar.getInstance()
            val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
            val currentMinute = calendar.get(Calendar.MINUTE)

            // Convert to total minutes for smooth midnight-crossing comparison
            val currentTime = currentHour * 60 + currentMinute
            val startTime = schedule.startHour * 60 + schedule.startMinute
            val endTime = schedule.endHour * 60 + schedule.endMinute

            val isActive = if (startTime < endTime) {
                currentTime in startTime..endTime
            } else {
                currentTime >= startTime || currentTime <= endTime
            }

            if (isActive) {
                Timber.w("NightLock is ACTIVE. Triggering strict lockdown protocols.")
                nightLockRepository.activateNightLock()
            } else {
                Timber.d("NightLock is INACTIVE.")
                nightLockRepository.deactivateNightLock()
            }

            return Result.success()
        } catch (e: Exception) {
            Timber.e(e, "NightLockWorker evaluation failed")
            return Result.retry()
        }
    }
    
    companion object {
        const val WORK_NAME = "NightLockEnforcementWorker"
    }
}
