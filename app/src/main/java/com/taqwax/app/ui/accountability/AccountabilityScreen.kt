package com.taqwax.app.ui.accountability

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountabilityScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text("Accountability", style = TaqwaXTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent, titleContentColor = Neutral50, navigationIconContentColor = Neutral300
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Emerald600.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Emerald500, modifier = Modifier.size(48.dp))
                }
                
                Spacer(Modifier.height(32.dp))
                
                Text(
                    text = "Stronger Together",
                    style = TaqwaXTheme.typography.headlineMedium,
                    color = Neutral50
                )
                
                Spacer(Modifier.height(16.dp))
                
                Text(
                    text = "Invite a trusted friend, spouse, or mentor. They will be notified if you disable protection or bypass the system.",
                    style = TaqwaXTheme.typography.bodyLarge,
                    color = Neutral400,
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(48.dp))
                
                TaqwaXPrimaryButton(
                    text = "Generate Invite Link",
                    onClick = { /* Phase 6 Integration */ },
                    gradientColors = listOf(Emerald600, Emerald500)
                )
            }
        }
    }
}
