package com.taqwax.app.domain.repository

import com.taqwax.app.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository for user protection state and settings
 */
interface ProtectionRepository {
    fun getProtectionState(): Flow<ProtectionState>
    fun getVpnState(): Flow<VpnState>
    fun getProtectionStats(): Flow<ProtectionStats>
    suspend fun setProtectionState(state: ProtectionState)
    suspend fun reportUrgeDefeated()
    suspend fun incrementSitesBlocked()
    suspend fun incrementAppsBlocked()
}

/**
 * Repository for blocked apps management
 */
interface AppBlockingRepository {
    fun getBlockedApps(): Flow<List<BlockedApp>>
    fun getInstalledApps(): Flow<List<BlockedApp>>
    suspend fun setAppBlocked(packageName: String, blocked: Boolean)
    suspend fun setAppsBlocked(packageNames: List<String>, blocked: Boolean)
    suspend fun isAppBlocked(packageName: String): Boolean
    fun getBlockedPackageNames(): Flow<Set<String>>
}

/**
 * Repository for night lock scheduling
 */
interface NightLockRepository {
    fun getNightLockSchedule(): Flow<NightLockSchedule>
    suspend fun updateSchedule(schedule: NightLockSchedule)
    suspend fun activateNightLock()
    suspend fun deactivateNightLock()
    fun isNightLockActive(): Flow<Boolean>
}

/**
 * Repository for premium/billing
 */
interface BillingRepository {
    fun getSubscriptionStatus(): Flow<SubscriptionStatus>
    fun isPremium(): Flow<Boolean>
    suspend fun purchaseSubscription(planType: PlanType): Result<Boolean>
    suspend fun restorePurchases(): Result<SubscriptionStatus>
    suspend fun startTrial(): Result<Boolean>
    suspend fun checkTrialExpiry(): SubscriptionStatus
}

/**
 * Repository for user profile & auth
 */
interface UserRepository {
    fun getUserProfile(): Flow<UserProfile?>
    suspend fun signInWithGoogle(idToken: String): Result<UserProfile>
    suspend fun signInAnonymously(): Result<UserProfile>
    suspend fun signOut()
    suspend fun updateProfile(profile: UserProfile): Result<Unit>
    fun isOnboardingComplete(): Flow<Boolean>
    suspend fun setOnboardingComplete()
}

/**
 * Repository for accountability partners
 */
interface AccountabilityRepository {
    fun getPartner(): Flow<AccountabilityPartner?>
    suspend fun invitePartner(email: String): Result<String>
    suspend fun acceptInvite(inviteCode: String): Result<AccountabilityPartner>
    suspend fun removePartner(): Result<Unit>
    suspend fun notifyPartner(event: String, details: String): Result<Unit>
}

/**
 * Repository for DNS blocklist management
 */
interface BlocklistRepository {
    suspend fun getBlockedDomains(): Set<String>
    suspend fun isDomainBlocked(domain: String): Boolean
    suspend fun addCustomDomain(domain: String)
    suspend fun removeCustomDomain(domain: String)
    fun getCustomDomains(): Flow<List<String>>
    suspend fun updateBlocklist()
    fun getBlocklistSize(): Flow<Int>
}

/**
 * Repository for uninstall delay management
 */
interface UninstallRepository {
    fun getUninstallRequest(): Flow<UninstallRequest?>
    suspend fun requestUninstall(): Result<UninstallRequest>
    suspend fun cancelUninstallRequest(): Result<Unit>
    fun getRemainingTime(): Flow<Long>
}

/**
 * Repository for app preferences
 */
interface PreferencesRepository {
    fun isVpnEnabled(): Flow<Boolean>
    suspend fun setVpnEnabled(enabled: Boolean)
    fun isAppBlockingEnabled(): Flow<Boolean>
    suspend fun setAppBlockingEnabled(enabled: Boolean)
    fun isImageBlurEnabled(): Flow<Boolean>
    suspend fun setImageBlurEnabled(enabled: Boolean)
    fun isSafeSearchEnabled(): Flow<Boolean>
    suspend fun setSafeSearchEnabled(enabled: Boolean)
    fun isAntiBypassEnabled(): Flow<Boolean>
    suspend fun setAntiBypassEnabled(enabled: Boolean)
    fun isFirstLaunch(): Flow<Boolean>
    suspend fun setFirstLaunch(isFirst: Boolean)
}
