package com.taqwax.app.ui.premium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

@Composable
fun PremiumScreen(onBack: () -> Unit, onNavigateToAuth: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) { 
                Icon(Icons.Rounded.ArrowBack, "Back", tint = Neutral300) 
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Header
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Gold500, modifier = Modifier.size(64.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Serene Shield",
                    style = TaqwaXTheme.typography.displayMedium,
                    color = Gold500,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Claim your peace of mind with military-grade digital shielding.",
                    style = TaqwaXTheme.typography.bodyLarge,
                    color = Neutral400,
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(48.dp))
                
                // Features
                PremiumFeature("Unlimited custom DNS blocklists", Gold500)
                PremiumFeature("Night Lock scheduling restrictions", Gold500)
                PremiumFeature("Priority Accountability Partner alerts", Gold500)
                PremiumFeature("Uninstall Delay (48-hr cooling period)", Gold500)
                
                Spacer(Modifier.weight(1f))
                
                // Pricing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Gold600.copy(alpha = 0.15f))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Annual Lifetime Shield", style = TaqwaXTheme.typography.titleMedium, color = Gold400, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("$29.99 / year after 7 days", style = TaqwaXTheme.typography.bodySmall, color = Neutral300)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("SAVE 50%", style = TaqwaXTheme.typography.labelLarge, color = Emerald400, fontWeight = FontWeight.ExtraBold)
                        Text("$2.49 / mo", style = TaqwaXTheme.typography.bodySmall, color = Neutral400)
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Text(
                    text = "Cancel anytime. No commitment.",
                    style = TaqwaXTheme.typography.labelMedium,
                    color = Neutral500,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(24.dp))
                
                TaqwaXPrimaryButton(
                    text = "START 7-DAY FREE TRIAL",
                    onClick = onNavigateToAuth,
                    gradientColors = listOf(Gold600, Gold400)
                )
            }
        }
    }
}

@Composable
fun PremiumAuthScreen(onBack: () -> Unit, onAuthSuccess: () -> Unit) {
    // Usually Google Billing bottom sheet, placeholder for authentication success
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1000)
        onAuthSuccess()
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Gold500)
    }
}

@Composable
private fun PremiumFeature(text: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(text, style = TaqwaXTheme.typography.bodyMedium, color = Neutral100)
    }
}
