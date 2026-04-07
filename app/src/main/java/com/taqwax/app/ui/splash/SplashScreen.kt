package com.taqwax.app.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val isOnboardingComplete by viewModel.isOnboardingComplete.collectAsState()
    val isFirstLaunch by viewModel.isFirstLaunch.collectAsState()

    // Animation states
    var startAnimation by remember { mutableStateOf(false) }
    val shieldScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "shield_scale"
    )
    val shieldAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "shield_alpha"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(600, delayMillis = 400, easing = FastOutSlowInEasing),
        label = "text_alpha"
    )
    val taglineAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(600, delayMillis = 700, easing = FastOutSlowInEasing),
        label = "tagline_alpha"
    )

    // Pulsing glow
    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    val glowRadius by infiniteTransition.animateFloat(
        initialValue = 80f,
        targetValue = 160f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_radius"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2500L)
        when {
            isFirstLaunch -> onNavigateToOnboarding()
            !isOnboardingComplete -> onNavigateToPermissions()
            else -> onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        DarkBackground,
                        Emerald950.copy(alpha = 0.3f),
                        DarkBackground,
                    )
                )
            )
            .drawBehind {
                // Central emerald glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Emerald600.copy(alpha = 0.15f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width / 2f, size.height * 0.4f),
                        radius = glowRadius * 3f,
                    ),
                    center = Offset(size.width / 2f, size.height * 0.4f),
                    radius = glowRadius * 3f,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Shield with glow
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(shieldScale)
                    .alpha(shieldAlpha)
                    .drawBehind {
                        drawCircle(
                            color = Emerald500.copy(alpha = 0.2f),
                            radius = glowRadius * 1.5f,
                        )
                        drawCircle(
                            color = Emerald500.copy(alpha = 0.1f),
                            radius = glowRadius * 2f,
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "🛡️",
                    fontSize = 72.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(32.dp))

            // App Name
            Text(
                text = "TaqwaX",
                modifier = Modifier.alpha(textAlpha),
                style = TaqwaXTheme.typography.displayLarge,
                color = Emerald400,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
            )

            Spacer(Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Your Digital Shield",
                modifier = Modifier.alpha(taglineAlpha),
                style = TaqwaXTheme.typography.bodyLarge,
                color = Neutral400,
                textAlign = TextAlign.Center,
            )
        }

        // Bottom subtle gradient line
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Emerald600.copy(alpha = 0.5f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}
