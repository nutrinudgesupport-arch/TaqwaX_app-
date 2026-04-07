package com.taqwax.app.navigation

/**
 * All navigation routes for TaqwaX.
 * Using sealed class for type-safe navigation.
 */
sealed class Route(val route: String) {

    // ═══════════ ONBOARDING ═══════════
    data object Splash : Route("splash")
    data object Onboarding : Route("onboarding")
    data object Identity : Route("identity")

    // ═══════════ PERMISSIONS ═══════════
    data object PermissionsGateway : Route("permissions_gateway")
    data object AccessibilityGuide : Route("accessibility_guide")

    // ═══════════ HOME ═══════════
    data object Home : Route("home")

    // ═══════════ FEATURES ═══════════
    data object ProtectionSettings : Route("protection_settings")
    data object NightModeScheduler : Route("night_mode_scheduler")
    data object UrgeMode : Route("urge_mode")
    data object DistractionHub : Route("distraction_hub")

    // ═══════════ PREMIUM ═══════════
    data object Premium : Route("premium")
    data object PremiumAuth : Route("premium_auth")

    // ═══════════ SOCIAL ═══════════
    data object AccountabilityPartner : Route("accountability_partner")
    data object EthosGuardianship : Route("ethos_guardianship")

    // ═══════════ SETTINGS ═══════════
    data object Settings : Route("settings")
    data object Privacy : Route("privacy")

    // ═══════════ OVERLAYS (Separate Activities) ═══════════
    // AppBlocked — launched via AppBlockedActivity
    // UrgeMode — launched via UrgeModeActivity (instant load variant)
}
