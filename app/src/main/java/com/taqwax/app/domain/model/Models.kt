package com.taqwax.app.domain.model

/**
 * Represents the current protection state of the app.
 * Each state maps to a different Home screen visual.
 */
enum class ProtectionState {
    /** Full protection active — VPN + App blocking + All services running */
    PROTECTED,

    /** First time user — needs to complete setup */
    FIRST_TIME,

    /** User is experiencing temptation — elevated alert mode */
    TEMPTATION,

    /** User is in a weak moment — immersive support mode */
    WEAK_MOMENT
}

/**
 * Represents the VPN connection status
 */
enum class VpnState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    ERROR
}

/**
 * Represents subscription/premium status
 */
enum class SubscriptionStatus {
    /** No subscription, no trial */
    FREE,

    /** Currently in 1-day trial */
    TRIAL,

    /** Active premium subscriber */
    PREMIUM,

    /** Subscription expired */
    EXPIRED
}

/**
 * Subscription plan type
 */
enum class PlanType(val productId: String) {
    MONTHLY("taqwax_premium_monthly"),
    YEARLY("taqwax_premium_yearly")
}

/**
 * Night lock schedule
 */
data class NightLockSchedule(
    val isEnabled: Boolean = false,
    val startHour: Int = 22,
    val startMinute: Int = 0,
    val endHour: Int = 6,
    val endMinute: Int = 0,
    val activeDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Monday..7=Sunday
    val isCurrentlyActive: Boolean = false,
)

/**
 * Blocked app entry
 */
data class BlockedApp(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean = true,
    val category: AppCategory = AppCategory.OTHER,
)

enum class AppCategory {
    SOCIAL_MEDIA,
    BROWSER,
    ENTERTAINMENT,
    DATING,
    GAMBLING,
    OTHER
}

/**
 * Accountability partner
 */
data class AccountabilityPartner(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val isLinked: Boolean = false,
    val linkedAt: Long = 0,
    val notifyOnBypass: Boolean = true,
    val notifyOnDisable: Boolean = true,
)

/**
 * User profile
 */
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.FREE,
    val trialStartedAt: Long? = null,
    val premiumExpiresAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Uninstall delay state
 */
data class UninstallRequest(
    val isActive: Boolean = false,
    val requestedAt: Long = 0,
    val expiresAt: Long = 0,
    val isCancelled: Boolean = false,
)

/**
 * Protection statistics
 */
data class ProtectionStats(
    val daysProtected: Int = 0,
    val sitesBlocked: Long = 0,
    val appsBlocked: Long = 0,
    val urgesDefeated: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
)

/**
 * Distraction activity for the distraction hub
 */
data class DistractionActivity(
    val id: String,
    val title: String,
    val description: String,
    val iconResId: Int,
    val category: DistractionCategory,
    val durationMinutes: Int? = null,
)

enum class DistractionCategory {
    SPIRITUAL,
    PHYSICAL,
    CREATIVE,
    SOCIAL,
    LEARNING,
    MINDFULNESS,
}
