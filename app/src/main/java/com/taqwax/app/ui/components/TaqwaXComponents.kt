package com.taqwax.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.taqwax.app.ui.theme.*

/**
 * Primary gradient button — used for main CTAs.
 */
@Composable
fun TaqwaXPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    gradientColors: List<Color> = listOf(Emerald600, Emerald500),
) {
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.96f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "button_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensions.buttonHeight)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = if (enabled) Brush.horizontalGradient(gradientColors)
                else Brush.horizontalGradient(
                    listOf(Neutral700, Neutral600)
                )
            )
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(color = Color.White.copy(alpha = 0.2f)),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(Dimensions.buttonIconSize),
                        tint = Color.White,
                    )
                    Spacer(Modifier.width(Dimensions.spaceSM))
                }
                Text(
                    text = text,
                    style = TaqwaXTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/**
 * Secondary outlined button
 */
@Composable
fun TaqwaXSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    borderColor: Color = Emerald600,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensions.buttonHeight)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.5.dp,
                color = if (enabled) borderColor else Neutral600,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(color = borderColor.copy(alpha = 0.15f)),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(Dimensions.buttonIconSize),
                    tint = if (enabled) borderColor else Neutral600,
                )
                Spacer(Modifier.width(Dimensions.spaceSM))
            }
            Text(
                text = text,
                style = TaqwaXTheme.typography.labelLarge,
                color = if (enabled) borderColor else Neutral600,
            )
        }
    }
}

/**
 * Glowing shield icon composable — the hero visual element.
 */
@Composable
fun ShieldIcon(
    modifier: Modifier = Modifier,
    glowColor: Color = Emerald500,
    shieldColor: Color = Emerald600,
    size: Dp = Dimensions.shieldSize,
    isAnimating: Boolean = true,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shield_glow")

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_alpha"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(if (isAnimating) pulseScale else 1f)
            .drawBehind {
                // Outer glow
                drawCircle(
                    color = glowColor.copy(alpha = if (isAnimating) glowAlpha * 0.3f else 0.2f),
                    radius = this.size.maxDimension * 0.7f,
                )
                // Inner glow
                drawCircle(
                    color = glowColor.copy(alpha = if (isAnimating) glowAlpha * 0.5f else 0.3f),
                    radius = this.size.maxDimension * 0.5f,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Shield body
        Box(
            modifier = Modifier
                .size(size * 0.7f)
                .clip(RoundedCornerShape(
                    topStart = size * 0.15f,
                    topEnd = size * 0.15f,
                    bottomStart = size * 0.05f,
                    bottomEnd = size * 0.05f,
                ))
                .background(
                    Brush.verticalGradient(
                        listOf(shieldColor, shieldColor.copy(alpha = 0.7f))
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Checkmark or shield icon drawn with simple shapes
            Text(
                text = "🛡️",
                style = TaqwaXTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Glassmorphic card — premium look
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = DarkSurfaceElevated.copy(alpha = 0.7f),
    borderColor: Color = DarkSurfaceBorder,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = Dimensions.cardBorderWidth,
                color = borderColor,
                shape = TaqwaXTheme.shapes.card,
            ),
        shape = TaqwaXTheme.shapes.card,
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.cardPadding),
            content = content,
        )
    }
}

/**
 * Stat display card for the home screen
 */
@Composable
fun StatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TaqwaXTheme.colors.textPrimary,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = TaqwaXTheme.typography.statValue,
            color = valueColor,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = TaqwaXTheme.typography.statLabel,
            color = TaqwaXTheme.colors.textSecondary,
        )
    }
}

/**
 * Feature action row (e.g., toggleable features on home)
 */
@Composable
fun FeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
    iconTint: Color = Emerald500,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = iconTint,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TaqwaXTheme.typography.titleSmall,
                color = TaqwaXTheme.colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = TaqwaXTheme.typography.bodySmall,
                color = TaqwaXTheme.colors.textSecondary,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/**
 * Page indicator dots for onboarding
 */
@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = Emerald500,
    inactiveColor: Color = Neutral700,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isActive = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isActive) 24.dp else 8.dp,
                animationSpec = spring(Spring.DampingRatioMediumBouncy),
                label = "indicator_width"
            )
            val color by animateColorAsState(
                targetValue = if (isActive) activeColor else inactiveColor,
                animationSpec = tween(300),
                label = "indicator_color"
            )

            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
