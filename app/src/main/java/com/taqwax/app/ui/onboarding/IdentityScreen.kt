package com.taqwax.app.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

data class IdentityChoice(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
)

private val identityChoices = listOf(
    IdentityChoice(
        id = "self_improvement",
        emoji = "🌱",
        title = "Self-Improvement",
        description = "I want to grow and become a better person",
    ),
    IdentityChoice(
        id = "faith_journey",
        emoji = "🕌",
        title = "Faith & Taqwa",
        description = "Strengthening my relationship with Allah",
    ),
    IdentityChoice(
        id = "family_protection",
        emoji = "👨‍👩‍👧‍👦",
        title = "Family Protection",
        description = "Keeping my family safe online",
    ),
    IdentityChoice(
        id = "focus_productivity",
        emoji = "🎯",
        title = "Focus & Productivity",
        description = "Eliminating digital distractions",
    ),
    IdentityChoice(
        id = "mental_health",
        emoji = "🧠",
        title = "Mental Wellness",
        description = "Protecting my mental health from harmful content",
    ),
)

@Composable
fun IdentityScreen(
    onNavigateToPermissions: () -> Unit,
    viewModel: IdentityViewModel = hiltViewModel(),
) {
    var selectedId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        DarkBackground,
                        Emerald950.copy(alpha = 0.15f),
                        DarkBackground,
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimensions.screenPaddingHorizontal),
        ) {
            Spacer(Modifier.height(48.dp))

            // Header
            Text(
                text = "What brings you\nto TaqwaX?",
                style = TaqwaXTheme.typography.displayMedium,
                color = Neutral50,
                fontWeight = FontWeight.Bold,
                lineHeight = 40.sp,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "This helps us personalize your experience",
                style = TaqwaXTheme.typography.bodyMedium,
                color = Neutral400,
            )

            Spacer(Modifier.height(32.dp))

            // Choices
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                identityChoices.forEach { choice ->
                    IdentityChoiceCard(
                        choice = choice,
                        isSelected = selectedId == choice.id,
                        onClick = { selectedId = choice.id },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Continue button
            TaqwaXPrimaryButton(
                text = "Continue",
                onClick = {
                    viewModel.setIdentityChoice(selectedId ?: "self_improvement")
                    onNavigateToPermissions()
                },
                enabled = selectedId != null,
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun IdentityChoiceCard(
    choice: IdentityChoice,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Emerald500 else DarkSurfaceBorder,
        animationSpec = tween(200),
        label = "border_color"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) Emerald600.copy(alpha = 0.1f) else DarkSurfaceElevated,
        animationSpec = tween(200),
        label = "bg_color"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = choice.emoji,
            fontSize = 28.sp,
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = choice.title,
                style = TaqwaXTheme.typography.titleSmall,
                color = if (isSelected) Emerald400 else Neutral100,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = choice.description,
                style = TaqwaXTheme.typography.bodySmall,
                color = Neutral400,
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Emerald600),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    modifier = Modifier.size(16.dp),
                    tint = Color.White,
                )
            }
        }
    }
}
