package com.taqwax.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.taqwax.app.ui.theme.Dimensions
import com.taqwax.app.ui.splash.SplashScreen
import com.taqwax.app.ui.onboarding.OnboardingScreen
import com.taqwax.app.ui.onboarding.IdentityScreen
import com.taqwax.app.ui.permissions.PermissionsGatewayScreen
import com.taqwax.app.ui.permissions.AccessibilityGuideScreen
import com.taqwax.app.ui.home.HomeScreen
import com.taqwax.app.ui.protection.ProtectionSettingsScreen
import com.taqwax.app.ui.nightmode.NightModeScreen
import com.taqwax.app.ui.urgemode.UrgeModeScreen
import com.taqwax.app.ui.distraction.DistractionHubScreen
import com.taqwax.app.ui.premium.PremiumScreen
import com.taqwax.app.ui.premium.PremiumAuthScreen
import com.taqwax.app.ui.accountability.AccountabilityScreen
import com.taqwax.app.ui.ethos.EthosScreen
import com.taqwax.app.ui.settings.SettingsScreen
import com.taqwax.app.ui.settings.PrivacyScreen

private const val ANIM_DURATION = 300

@Composable
fun TaqwaXNavHost(
    navController: NavHostController = rememberNavController(),
    onSplashFinished: () -> Unit = {},
) {
    NavHost(
        navController = navController,
        startDestination = Route.Splash.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIM_DURATION)
            ) + fadeIn(animationSpec = tween(ANIM_DURATION))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(ANIM_DURATION)
            ) + fadeOut(animationSpec = tween(ANIM_DURATION))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIM_DURATION)
            ) + fadeIn(animationSpec = tween(ANIM_DURATION))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(ANIM_DURATION)
            ) + fadeOut(animationSpec = tween(ANIM_DURATION))
        },
    ) {
        // ═══════════ SPLASH ═══════════
        composable(Route.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    onSplashFinished()
                    navController.navigate(Route.Onboarding.route) {
                        popUpTo(Route.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    onSplashFinished()
                    navController.navigate(Route.Home.route) {
                        popUpTo(Route.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    onSplashFinished()
                    navController.navigate(Route.PermissionsGateway.route) {
                        popUpTo(Route.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ═══════════ ONBOARDING ═══════════
        composable(Route.Onboarding.route) {
            OnboardingScreen(
                onNavigateToIdentity = {
                    navController.navigate(Route.Identity.route)
                }
            )
        }

        composable(Route.Identity.route) {
            IdentityScreen(
                onNavigateToPermissions = {
                    navController.navigate(Route.PermissionsGateway.route) {
                        popUpTo(Route.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // ═══════════ PERMISSIONS ═══════════
        composable(Route.PermissionsGateway.route) {
            PermissionsGatewayScreen(
                onNavigateToAccessibilityGuide = {
                    navController.navigate(Route.AccessibilityGuide.route)
                },
                onAllPermissionsGranted = {
                    navController.navigate(Route.Home.route) {
                        popUpTo(Route.PermissionsGateway.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.AccessibilityGuide.route) {
            AccessibilityGuideScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ═══════════ HOME ═══════════
        composable(Route.Home.route) {
            HomeScreen(
                onNavigateToProtection = {
                    navController.navigate(Route.ProtectionSettings.route)
                },
                onNavigateToNightMode = {
                    navController.navigate(Route.NightModeScheduler.route)
                },
                onNavigateToUrgeMode = {
                    navController.navigate(Route.UrgeMode.route)
                },
                onNavigateToDistraction = {
                    navController.navigate(Route.DistractionHub.route)
                },
                onNavigateToPremium = {
                    navController.navigate(Route.Premium.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Route.Settings.route)
                },
                onNavigateToAccountability = {
                    navController.navigate(Route.AccountabilityPartner.route)
                },
                onNavigateToEthos = {
                    navController.navigate(Route.EthosGuardianship.route)
                },
            )
        }

        // ═══════════ FEATURES ═══════════
        composable(Route.ProtectionSettings.route) {
            ProtectionSettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.NightModeScheduler.route) {
            NightModeScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.UrgeMode.route) {
            UrgeModeScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDistraction = {
                    navController.navigate(Route.DistractionHub.route)
                }
            )
        }

        composable(Route.DistractionHub.route) {
            DistractionHubScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ═══════════ PREMIUM ═══════════
        composable(Route.Premium.route) {
            PremiumScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAuth = {
                    navController.navigate(Route.PremiumAuth.route)
                }
            )
        }

        composable(Route.PremiumAuth.route) {
            PremiumAuthScreen(
                onBack = { navController.popBackStack() },
                onAuthSuccess = {
                    navController.navigate(Route.Home.route) {
                        popUpTo(Route.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // ═══════════ SOCIAL ═══════════
        composable(Route.AccountabilityPartner.route) {
            AccountabilityScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.EthosGuardianship.route) {
            EthosScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ═══════════ SETTINGS ═══════════
        composable(Route.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToPrivacy = {
                    navController.navigate(Route.Privacy.route)
                },
                onNavigateToPremium = {
                    navController.navigate(Route.Premium.route)
                }
            )
        }

        composable(Route.Privacy.route) {
            PrivacyScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
