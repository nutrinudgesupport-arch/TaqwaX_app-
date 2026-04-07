package com.taqwax.app.ui.permissions

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

data class AccessibilityStep(
    val number: Int,
    val emoji: String,
    val instruction: String,
)

private val steps = listOf(
    AccessibilityStep(1, "⚙️", "Open Settings → Accessibility"),
    AccessibilityStep(2, "📱", "Find \"TaqwaX App Guard\" in the list"),
    AccessibilityStep(3, "🔘", "Toggle the switch to enable it"),
    AccessibilityStep(4, "✅", "Confirm by tapping \"Allow\""),
)

@Composable
fun AccessibilityGuideScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimensions.screenPaddingHorizontal),
        ) {
            Spacer(Modifier.height(16.dp))

            // Back button
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Neutral300,
                )
            }

            Spacer(Modifier.height(16.dp))

            // Hero icon
            Text(
                text = "♿",
                fontSize = 56.sp,
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Enable\nAccessibility Service",
                style = TaqwaXTheme.typography.displaySmall,
                color = Neutral50,
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "This is required for TaqwaX to detect and block restricted apps. Your privacy is fully protected — no data leaves your device.",
                style = TaqwaXTheme.typography.bodyMedium,
                color = Neutral400,
                lineHeight = 22.sp,
            )

            Spacer(Modifier.height(32.dp))

            // Steps
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                steps.forEach { step ->
                    StepCard(step = step)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Warning card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SemanticWarning.copy(alpha = 0.08f))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(text = "⚠️", fontSize = 20.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "TaqwaX only monitors which app is in the foreground. It does NOT read any screen content, passwords, or personal data.",
                    style = TaqwaXTheme.typography.bodySmall,
                    color = SemanticWarning,
                    lineHeight = 18.sp,
                )
            }

            Spacer(Modifier.weight(1f))

            TaqwaXPrimaryButton(
                text = "Open Accessibility Settings",
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                },
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StepCard(step: AccessibilityStep) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceElevated)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Emerald600.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${step.number}",
                style = TaqwaXTheme.typography.labelLarge,
                color = Emerald400,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.width(14.dp))

        Text(
            text = step.emoji,
            fontSize = 20.sp,
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = step.instruction,
            style = TaqwaXTheme.typography.bodyMedium,
            color = Neutral200,
            modifier = Modifier.weight(1f),
        )
    }
}
