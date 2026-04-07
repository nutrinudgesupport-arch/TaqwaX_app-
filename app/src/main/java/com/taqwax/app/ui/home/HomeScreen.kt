package com.taqwax.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.domain.model.ProtectionState
import com.taqwax.app.ui.components.FeatureRow
import com.taqwax.app.ui.components.ShieldIcon
import com.taqwax.app.ui.components.StatItem
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToProtection: () -> Unit,
    onNavigateToNightMode: () -> Unit,
    onNavigateToUrgeMode: () -> Unit,
    onNavigateToDistraction: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAccountability: () -> Unit,
    onNavigateToEthos: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.protectionState.collectAsState()
    val streak by viewModel.currentStreak.collectAsState()
    val sitesBlocked by viewModel.sitesBlocked.collectAsState()
    val urgesDefeated by viewModel.urgesDefeated.collectAsState()

    // Determine background gradient based on state
    val gradientColors = when (state) {
        ProtectionState.PROTECTED -> listOf(ProtectedGradientStart.copy(alpha = 0.2f), DarkBackground, DarkBackground)
        ProtectionState.FIRST_TIME -> listOf(Emerald950, DarkBackground, DarkBackground)
        ProtectionState.TEMPTATION -> listOf(CoralGradientStart.copy(alpha = 0.2f), DarkBackground, DarkBackground)
        ProtectionState.WEAK_MOMENT -> listOf(WeakGradientStart, DarkBackground, DarkBackground)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimensions.screenPaddingHorizontal,
                end = Dimensions.screenPaddingHorizontal,
                top = 56.dp, // Space for top bar
                bottom = 100.dp // Space for scrolling
            )
        ) {
            item {
                HomeHeader(state = state, onToggleDemoState = {
                    // Demo toggle logic to cycle states (for testing UI)
                    val nextState = when(state) {
                        ProtectionState.FIRST_TIME -> ProtectionState.PROTECTED
                        ProtectionState.PROTECTED -> ProtectionState.TEMPTATION
                        ProtectionState.TEMPTATION -> ProtectionState.WEAK_MOMENT
                        ProtectionState.WEAK_MOMENT -> ProtectionState.FIRST_TIME
                    }
                    viewModel.changeProtectionState(nextState)
                })
                Spacer(Modifier.height(32.dp))
            }

            item {
                // Main hero section
                HomeHeroSection(
                    state = state,
                    onNavigateToUrgeMode = onNavigateToUrgeMode
                )
                Spacer(Modifier.height(32.dp))
            }

            // Stats section (Only if protected/temptation/weak)
            if (state != ProtectionState.FIRST_TIME) {
                item {
                    HomeStatsSection(
                        streak = streak,
                        sitesBlocked = sitesBlocked,
                        urgesDefeated = urgesDefeated,
                        state = state
                    )
                    Spacer(Modifier.height(40.dp))
                }
            }

            item {
                Text(
                    text = "Core Features",
                    style = TaqwaXTheme.typography.titleMedium,
                    color = Neutral400,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                FeatureRow(
                    icon = Icons.Rounded.Shield,
                    title = "App & Site Protection",
                    subtitle = "Manage blocked apps and domains",
                    onClick = onNavigateToProtection,
                    iconTint = if (state == ProtectionState.TEMPTATION) Coral500 else Emerald500
                )
                Spacer(Modifier.height(12.dp))
                
                FeatureRow(
                    icon = Icons.Rounded.NightsStay,
                    title = "Night Lock",
                    subtitle = "Schedule automatic protection",
                    onClick = onNavigateToNightMode,
                    iconTint = SemanticInfo
                )
                Spacer(Modifier.height(12.dp))

                FeatureRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Urge Mode",
                    subtitle = "Instant panic button & breathing",
                    onClick = onNavigateToUrgeMode,
                    iconTint = Coral500
                )
                Spacer(Modifier.height(12.dp))

                FeatureRow(
                    icon = Icons.Rounded.Explore,
                    title = "Distraction Hub",
                    subtitle = "Healthy alternatives to scrolling",
                    onClick = onNavigateToDistraction,
                    iconTint = Gold500
                )
                Spacer(Modifier.height(32.dp))
                
                Text(
                    text = "Social & Ethics",
                    style = TaqwaXTheme.typography.titleMedium,
                    color = Neutral400,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            item {
                FeatureRow(
                    icon = Icons.Rounded.People,
                    title = "Accountability Partner",
                    subtitle = "Stay strong together",
                    onClick = onNavigateToAccountability,
                    iconTint = Emerald500
                )
                Spacer(Modifier.height(12.dp))

                FeatureRow(
                    icon = Icons.Rounded.AutoStories,
                    title = "Ethos & Guardianship",
                    subtitle = "Your core principles",
                    onClick = onNavigateToEthos,
                    iconTint = Gold500
                )
            }
        }
        
        // Custom Top Bar overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Premium badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Gold500.copy(alpha = 0.15f))
                    .clickable { onNavigateToPremium() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Gold500, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("FREE", style = TaqwaXTheme.typography.labelMedium, color = Gold500, fontWeight = FontWeight.Bold)
            }
            
            // Settings button
            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceElevated)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Neutral100)
            }
        }
    }
}

@Composable
private fun HomeHeader(state: ProtectionState, onToggleDemoState: () -> Unit) {
    // Hidden debug toggle on the title
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp)
            .clickable { onToggleDemoState() }
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                fadeIn(tween(400)) togetherWith fadeOut(tween(400))
            },
            label = "home_title"
        ) { targetState ->
            val titleStr = when (targetState) {
                ProtectionState.PROTECTED -> "You are Protected"
                ProtectionState.FIRST_TIME -> "Setup TaqwaX"
                ProtectionState.TEMPTATION -> "Stay Strong"
                ProtectionState.WEAK_MOMENT -> "You are not alone"
            }
            Text(
                text = titleStr,
                style = TaqwaXTheme.typography.displayMedium,
                color = Neutral50,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = "Your digital environment is monitored.",
            style = TaqwaXTheme.typography.bodyMedium,
            color = Neutral400,
        )
    }
}

@Composable
private fun HomeHeroSection(
    state: ProtectionState,
    onNavigateToUrgeMode: () -> Unit,
) {
    val isProtected = state == ProtectionState.PROTECTED
    val isTemptation = state == ProtectionState.TEMPTATION || state == ProtectionState.WEAK_MOMENT

    val glowColor = when (state) {
        ProtectionState.PROTECTED -> Emerald500
        ProtectionState.FIRST_TIME -> Neutral500
        ProtectionState.TEMPTATION -> Coral500
        ProtectionState.WEAK_MOMENT -> SemanticInfo
    }
    
    val shieldColor = when (state) {
        ProtectionState.PROTECTED -> Emerald600
        ProtectionState.FIRST_TIME -> Neutral700
        ProtectionState.TEMPTATION -> Coral600
        ProtectionState.WEAK_MOMENT -> Teal800
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            ShieldIcon(
                size = 180.dp,
                glowColor = glowColor,
                shieldColor = shieldColor,
                isAnimating = isProtected || isTemptation
            )
        }
        
        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = state,
            transitionSpec = { scaleIn() togetherWith scaleOut() },
            label = "hero_action"
        ) { targetState ->
            when (targetState) {
                ProtectionState.FIRST_TIME -> {
                    TaqwaXPrimaryButton(
                        text = "Enable Protection",
                        onClick = { /* Setup flow or direct enable */ },
                        icon = Icons.Rounded.VerifiedUser,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
                ProtectionState.PROTECTED -> {
                    // Just show status, maybe a small urge mode button
                    OutlinedButton(
                        onClick = onNavigateToUrgeMode,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Coral500),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Coral500.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("I'M HAVING AN URGE", style = TaqwaXTheme.typography.labelLarge)
                    }
                }
                ProtectionState.TEMPTATION, ProtectionState.WEAK_MOMENT -> {
                    TaqwaXPrimaryButton(
                        text = "EMERGENCY: URGE MODE",
                        onClick = onNavigateToUrgeMode,
                        icon = Icons.Rounded.Bolt,
                        gradientColors = listOf(Coral600, Coral400),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeStatsSection(
    streak: Int,
    sitesBlocked: Long,
    urgesDefeated: Int,
    state: ProtectionState
) {
    val highlightColor = if (state == ProtectionState.TEMPTATION) Coral500 else Emerald400

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DarkSurfaceElevated.copy(alpha = 0.5f))
            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(24.dp))
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatItem(
            value = streak.toString(),
            label = "Day Streak",
            valueColor = highlightColor
        )
        Box(modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(DarkSurfaceBorder))
        StatItem(
            value = sitesBlocked.toString(),
            label = "Blocked"
        )
        Box(modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(DarkSurfaceBorder))
        StatItem(
            value = urgesDefeated.toString(),
            label = "Defeated"
        )
    }
}
