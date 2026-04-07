package com.taqwax.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taqwax_prefs")

@Singleton
class TaqwaXDataStore @Inject constructor(
    private val context: Context,
) {
    private val dataStore = context.dataStore

    // ═══════════════════════════════════════
    // KEYS
    // ═══════════════════════════════════════
    private object Keys {
        // Onboarding
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        val IS_ONBOARDING_COMPLETE = booleanPreferencesKey("is_onboarding_complete")

        // Protection
        val VPN_ENABLED = booleanPreferencesKey("vpn_enabled")
        val APP_BLOCKING_ENABLED = booleanPreferencesKey("app_blocking_enabled")
        val IMAGE_BLUR_ENABLED = booleanPreferencesKey("image_blur_enabled")
        val SAFE_SEARCH_ENABLED = booleanPreferencesKey("safe_search_enabled")
        val ANTI_BYPASS_ENABLED = booleanPreferencesKey("anti_bypass_enabled")

        // Night Lock
        val NIGHT_LOCK_ENABLED = booleanPreferencesKey("night_lock_enabled")
        val NIGHT_LOCK_START_HOUR = intPreferencesKey("night_lock_start_hour")
        val NIGHT_LOCK_START_MINUTE = intPreferencesKey("night_lock_start_minute")
        val NIGHT_LOCK_END_HOUR = intPreferencesKey("night_lock_end_hour")
        val NIGHT_LOCK_END_MINUTE = intPreferencesKey("night_lock_end_minute")
        val NIGHT_LOCK_DAYS = stringPreferencesKey("night_lock_days")
        val NIGHT_LOCK_ACTIVE = booleanPreferencesKey("night_lock_currently_active")

        // Stats
        val DAYS_PROTECTED = intPreferencesKey("days_protected")
        val SITES_BLOCKED = longPreferencesKey("sites_blocked")
        val APPS_BLOCKED = longPreferencesKey("apps_blocked")
        val URGES_DEFEATED = intPreferencesKey("urges_defeated")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")

        // Subscription
        val SUBSCRIPTION_STATUS = stringPreferencesKey("subscription_status")
        val TRIAL_STARTED_AT = longPreferencesKey("trial_started_at")
        val PREMIUM_EXPIRES_AT = longPreferencesKey("premium_expires_at")

        // User
        val USER_UID = stringPreferencesKey("user_uid")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        
        // Accountability
        val PARTNER_PHONE = stringPreferencesKey("partner_phone")

        // Uninstall
        val UNINSTALL_REQUESTED = booleanPreferencesKey("uninstall_requested")
        val UNINSTALL_REQUESTED_AT = longPreferencesKey("uninstall_requested_at")
        val UNINSTALL_EXPIRES_AT = longPreferencesKey("uninstall_expires_at")

        // Protection State
        val PROTECTION_STATE = stringPreferencesKey("protection_state")
    }

    // ═══════════════════════════════════════
    // GENERIC HELPERS
    // ═══════════════════════════════════════
    private fun <T> getFlow(key: Preferences.Key<T>, defaultValue: T): Flow<T> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { it[key] ?: defaultValue }

    private suspend fun <T> setValue(key: Preferences.Key<T>, value: T) {
        dataStore.edit { it[key] = value }
    }

    // ═══════════════════════════════════════
    // ONBOARDING
    // ═══════════════════════════════════════
    val isFirstLaunch: Flow<Boolean> = getFlow(Keys.IS_FIRST_LAUNCH, true)
    suspend fun setFirstLaunch(value: Boolean) = setValue(Keys.IS_FIRST_LAUNCH, value)

    val isOnboardingComplete: Flow<Boolean> = getFlow(Keys.IS_ONBOARDING_COMPLETE, false)
    suspend fun setOnboardingComplete(value: Boolean) = setValue(Keys.IS_ONBOARDING_COMPLETE, value)

    // ═══════════════════════════════════════
    // PROTECTION TOGGLES
    // ═══════════════════════════════════════
    val vpnEnabled: Flow<Boolean> = getFlow(Keys.VPN_ENABLED, false)
    suspend fun setVpnEnabled(value: Boolean) = setValue(Keys.VPN_ENABLED, value)

    val appBlockingEnabled: Flow<Boolean> = getFlow(Keys.APP_BLOCKING_ENABLED, false)
    suspend fun setAppBlockingEnabled(value: Boolean) = setValue(Keys.APP_BLOCKING_ENABLED, value)

    val imageBlurEnabled: Flow<Boolean> = getFlow(Keys.IMAGE_BLUR_ENABLED, true)
    suspend fun setImageBlurEnabled(value: Boolean) = setValue(Keys.IMAGE_BLUR_ENABLED, value)

    val safeSearchEnabled: Flow<Boolean> = getFlow(Keys.SAFE_SEARCH_ENABLED, true)
    suspend fun setSafeSearchEnabled(value: Boolean) = setValue(Keys.SAFE_SEARCH_ENABLED, value)

    val antiBypassEnabled: Flow<Boolean> = getFlow(Keys.ANTI_BYPASS_ENABLED, true)
    suspend fun setAntiBypassEnabled(value: Boolean) = setValue(Keys.ANTI_BYPASS_ENABLED, value)

    // ═══════════════════════════════════════
    // NIGHT LOCK
    // ═══════════════════════════════════════
    val nightLockEnabled: Flow<Boolean> = getFlow(Keys.NIGHT_LOCK_ENABLED, false)
    suspend fun setNightLockEnabled(value: Boolean) = setValue(Keys.NIGHT_LOCK_ENABLED, value)

    val nightLockStartHour: Flow<Int> = getFlow(Keys.NIGHT_LOCK_START_HOUR, 22)
    suspend fun setNightLockStartHour(value: Int) = setValue(Keys.NIGHT_LOCK_START_HOUR, value)

    val nightLockStartMinute: Flow<Int> = getFlow(Keys.NIGHT_LOCK_START_MINUTE, 0)
    suspend fun setNightLockStartMinute(value: Int) = setValue(Keys.NIGHT_LOCK_START_MINUTE, value)

    val nightLockEndHour: Flow<Int> = getFlow(Keys.NIGHT_LOCK_END_HOUR, 6)
    suspend fun setNightLockEndHour(value: Int) = setValue(Keys.NIGHT_LOCK_END_HOUR, value)

    val nightLockEndMinute: Flow<Int> = getFlow(Keys.NIGHT_LOCK_END_MINUTE, 0)
    suspend fun setNightLockEndMinute(value: Int) = setValue(Keys.NIGHT_LOCK_END_MINUTE, value)

    val nightLockDays: Flow<String> = getFlow(Keys.NIGHT_LOCK_DAYS, "1,2,3,4,5,6,7")
    suspend fun setNightLockDays(value: String) = setValue(Keys.NIGHT_LOCK_DAYS, value)

    val nightLockActive: Flow<Boolean> = getFlow(Keys.NIGHT_LOCK_ACTIVE, false)
    suspend fun setNightLockActive(value: Boolean) = setValue(Keys.NIGHT_LOCK_ACTIVE, value)

    // ═══════════════════════════════════════
    // STATS
    // ═══════════════════════════════════════
    val daysProtected: Flow<Int> = getFlow(Keys.DAYS_PROTECTED, 0)
    suspend fun setDaysProtected(value: Int) = setValue(Keys.DAYS_PROTECTED, value)

    val sitesBlocked: Flow<Long> = getFlow(Keys.SITES_BLOCKED, 0L)
    suspend fun setSitesBlocked(value: Long) = setValue(Keys.SITES_BLOCKED, value)
    suspend fun incrementSitesBlocked() {
        dataStore.edit { prefs ->
            val current = prefs[Keys.SITES_BLOCKED] ?: 0L
            prefs[Keys.SITES_BLOCKED] = current + 1
        }
    }

    val appsBlocked: Flow<Long> = getFlow(Keys.APPS_BLOCKED, 0L)
    suspend fun setAppsBlocked(value: Long) = setValue(Keys.APPS_BLOCKED, value)
    suspend fun incrementAppsBlocked() {
        dataStore.edit { prefs ->
            val current = prefs[Keys.APPS_BLOCKED] ?: 0L
            prefs[Keys.APPS_BLOCKED] = current + 1
        }
    }

    val urgesDefeated: Flow<Int> = getFlow(Keys.URGES_DEFEATED, 0)
    suspend fun incrementUrgesDefeated() {
        dataStore.edit { prefs ->
            val current = prefs[Keys.URGES_DEFEATED] ?: 0
            prefs[Keys.URGES_DEFEATED] = current + 1
        }
    }

    val currentStreak: Flow<Int> = getFlow(Keys.CURRENT_STREAK, 0)
    suspend fun setCurrentStreak(value: Int) = setValue(Keys.CURRENT_STREAK, value)

    val longestStreak: Flow<Int> = getFlow(Keys.LONGEST_STREAK, 0)
    suspend fun setLongestStreak(value: Int) = setValue(Keys.LONGEST_STREAK, value)

    val lastActiveDate: Flow<String> = getFlow(Keys.LAST_ACTIVE_DATE, "")
    suspend fun setLastActiveDate(value: String) = setValue(Keys.LAST_ACTIVE_DATE, value)

    // ═══════════════════════════════════════
    // SUBSCRIPTION
    // ═══════════════════════════════════════
    val subscriptionStatus: Flow<String> = getFlow(Keys.SUBSCRIPTION_STATUS, "FREE")
    suspend fun setSubscriptionStatus(value: String) = setValue(Keys.SUBSCRIPTION_STATUS, value)

    val trialStartedAt: Flow<Long> = getFlow(Keys.TRIAL_STARTED_AT, 0L)
    suspend fun setTrialStartedAt(value: Long) = setValue(Keys.TRIAL_STARTED_AT, value)

    val premiumExpiresAt: Flow<Long> = getFlow(Keys.PREMIUM_EXPIRES_AT, 0L)
    suspend fun setPremiumExpiresAt(value: Long) = setValue(Keys.PREMIUM_EXPIRES_AT, value)

    // ═══════════════════════════════════════
    // PROTECTION STATE
    // ═══════════════════════════════════════
    val protectionState: Flow<String> = getFlow(Keys.PROTECTION_STATE, "FIRST_TIME")
    suspend fun setProtectionState(value: String) = setValue(Keys.PROTECTION_STATE, value)

    // ═══════════════════════════════════════
    // UNINSTALL
    // ═══════════════════════════════════════
    val uninstallRequested: Flow<Boolean> = getFlow(Keys.UNINSTALL_REQUESTED, false)
    suspend fun setUninstallRequested(value: Boolean) = setValue(Keys.UNINSTALL_REQUESTED, value)

    val uninstallRequestedAt: Flow<Long> = getFlow(Keys.UNINSTALL_REQUESTED_AT, 0L)
    suspend fun setUninstallRequestedAt(value: Long) = setValue(Keys.UNINSTALL_REQUESTED_AT, value)

    val uninstallExpiresAt: Flow<Long> = getFlow(Keys.UNINSTALL_EXPIRES_AT, 0L)
    suspend fun setUninstallExpiresAt(value: Long) = setValue(Keys.UNINSTALL_EXPIRES_AT, value)

    // ═══════════════════════════════════════
    // ACCOUNTABILITY
    // ═══════════════════════════════════════
    val partnerPhoneFlow: Flow<String> = getFlow(Keys.PARTNER_PHONE, "")
    suspend fun setPartnerPhone(value: String) = setValue(Keys.PARTNER_PHONE, value)
    
    fun getPartnerPhone(): Flow<String?> = partnerPhoneFlow.map { if (it.isEmpty()) null else it }

    // ═══════════════════════════════════════
    // CLEAR ALL
    // ═══════════════════════════════════════
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
