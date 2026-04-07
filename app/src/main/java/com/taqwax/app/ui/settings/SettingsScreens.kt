package com.taqwax.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onNavigateToPrivacy: () -> Unit, onNavigateToPremium: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text("Settings", style = TaqwaXTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent, titleContentColor = Neutral50, navigationIconContentColor = Neutral300
                )
            )

            Column(modifier = Modifier.padding(16.dp)) {
                SettingsItem("Account & Subscription", Icons.Rounded.Star, Gold500, onClick = onNavigateToPremium)
                Spacer(Modifier.height(12.dp))
                SettingsItem("Privacy & Security", null, Neutral100, onClick = onNavigateToPrivacy)
            }
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Privacy Policy",
                    style = TaqwaXTheme.typography.displayMedium,
                    color = Neutral50,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                
                PrivacySection("1. Data Collection", "TaqwaX operates primarily on-device. Your VPN and app blocking rules are executed locally. We do not transmit your browsing history, screen content, or app usage statistics to our remote servers.")
                PrivacySection("2. Accessibility Service", "TaqwaX requires the Accessibility Service to detect when restricted apps are launched so the App Guard screen can be shown. We strictly monitor active package names only. We do not read screen contents, capture text, or log passwords.")
                PrivacySection("3. On-Device AI Blur", "If you enable Screen Monitoring, screenshots are processed instantly in real-time by an on-device machine learning model (TFLite). No screen captures leave your device.")
                PrivacySection("4. Accountability Partner", "If you choose to link an accountability partner, TaqwaX will sync bypass attempts and usage violation events to our secure Supabase database to alert your partner. Your specific browsing history remains completely private.")
            }
        }
    }
}

@Composable
private fun PrivacySection(title: String, body: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(title, style = TaqwaXTheme.typography.titleMedium, color = Emerald500)
        Spacer(Modifier.height(4.dp))
        Text(body, style = TaqwaXTheme.typography.bodyMedium, color = Neutral300, lineHeight = 22.sp)
    }
}

@Composable
private fun SettingsItem(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector?, iconTint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
        }
        Text(title, style = TaqwaXTheme.typography.bodyLarge, color = Neutral100, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Neutral500)
    }
}
