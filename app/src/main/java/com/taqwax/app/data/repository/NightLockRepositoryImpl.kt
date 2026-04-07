package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.model.NightLockSchedule
import com.taqwax.app.domain.repository.NightLockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NightLockRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : NightLockRepository {

    override fun getNightLockSchedule(): Flow<NightLockSchedule> {
        return combine(
            dataStore.nightLockEnabled,
            dataStore.nightLockStartHour,
            dataStore.nightLockStartMinute,
            dataStore.nightLockEndHour,
            dataStore.nightLockEndMinute,
            dataStore.nightLockDays
        ) { args ->
            val enabled = args[0] as Boolean
            val sh = args[1] as Int
            val sm = args[2] as Int
            val eh = args[3] as Int
            val em = args[4] as Int
            val daysStr = args[5] as String
            val days = daysStr.split(",").mapNotNull { it.toIntOrNull() }.toSet()
            NightLockSchedule(isEnabled = enabled, startHour = sh, startMinute = sm, endHour = eh, endMinute = em, activeDays = days)
        }
    }

    override suspend fun updateSchedule(schedule: NightLockSchedule) {
        dataStore.setNightLockEnabled(schedule.isEnabled)
        dataStore.setNightLockStartHour(schedule.startHour)
        dataStore.setNightLockStartMinute(schedule.startMinute)
        dataStore.setNightLockEndHour(schedule.endHour)
        dataStore.setNightLockEndMinute(schedule.endMinute)
        dataStore.setNightLockDays(schedule.activeDays.joinToString(","))
        
        // Ensure NightLock is activated right away if time matches
        // In a real app we would use WorkManager and AlarmManager here to enforce it aggressively.
    }

    override suspend fun activateNightLock() {
        dataStore.setNightLockActive(true)
    }

    override suspend fun deactivateNightLock() {
        dataStore.setNightLockActive(false)
    }

    override fun isNightLockActive(): Flow<Boolean> {
        return dataStore.nightLockActive
    }
}
