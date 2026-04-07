package com.taqwax.app.ui.urgemode

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.components.TaqwaXSecondaryButton
import com.taqwax.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun UrgeModeScreen(
    onBack: () -> Unit,
    onNavigateToDistraction: () -> Unit
) {
    var phase by remember { mutableStateOf(UrgePhase.BREATHING) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when (phase) {
            UrgePhase.BREATHING -> BreathingPhase(onComplete = { phase = UrgePhase.REFLECTION })
            UrgePhase.REFLECTION -> ReflectionPhase(onBack = onBack, onNavigateToDistraction = onNavigateToDistraction)
        }
    }
}

enum class UrgePhase {
    BREATHING,
    REFLECTION
}

@Composable
private fun BreathingPhase(onComplete: () -> Unit) {
    var timeLeft by remember { mutableStateOf(10) }
    
    // Breathing animation
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    val textAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        onComplete()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Breathing circle
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Coral500.copy(alpha = 0.2f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Coral600.copy(alpha = 0.3f), Color.Transparent)
                    )
                )
        )
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Breathe",
                style = TaqwaXTheme.typography.displayMedium,
                color = Coral400.copy(alpha = textAlpha),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (scale > 1.2f) "Hold..." else if (scale > 1.1f) "Breathe in..." else "Breathe out...",
                style = TaqwaXTheme.typography.titleMedium,
                color = Neutral400
            )
            
            Spacer(Modifier.height(48.dp))
            
            Text(
                text = "$timeLeft",
                style = TaqwaXTheme.typography.countdownLarge,
                color = Neutral50
            )
        }
    }
}

@Composable
private fun ReflectionPhase(onBack: () -> Unit, onNavigateToDistraction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.SelfImprovement,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Emerald400
        )
        
        Spacer(Modifier.height(32.dp))
        
        Text(
            text = "You are in control.",
            style = TaqwaXTheme.typography.displaySmall,
            color = Neutral50,
            textAlign = TextAlign.Center
        )
        
        Spacer(Modifier.height(16.dp))
        
        Text(
            text = "The urge is a passing feeling, not a command. You have the strength to let it go.",
            style = TaqwaXTheme.typography.bodyLarge,
            color = Neutral400,
            textAlign = TextAlign.Center
        )
        
        Spacer(Modifier.height(64.dp))
        
        TaqwaXPrimaryButton(
            text = "Find a Distraction",
            onClick = onNavigateToDistraction,
            gradientColors = listOf(Gold600, Gold400),
            icon = Icons.Rounded.Favorite
        )
        
        Spacer(Modifier.height(16.dp))
        
        TaqwaXSecondaryButton(
            text = "I'm okay now, Return",
            onClick = onBack,
            borderColor = Neutral500
        )
    }
}
