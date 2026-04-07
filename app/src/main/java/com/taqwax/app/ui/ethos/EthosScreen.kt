package com.taqwax.app.ui.ethos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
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
fun EthosScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text("Ethos", style = TaqwaXTheme.typography.titleLarge) },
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
                        .background(Gold500.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Gold500, modifier = Modifier.size(48.dp))
                }
                
                Spacer(Modifier.height(32.dp))
                
                Text(
                    text = "Guard Your Gaze",
                    style = TaqwaXTheme.typography.headlineMedium,
                    color = Gold500
                )
                
                Spacer(Modifier.height(16.dp))
                
                Text(
                    text = "Your digital environment shapes your heart. Protect your inner peace by maintaining strict boundaries. Every scroll away from temptation is a victory for your soul.",
                    style = TaqwaXTheme.typography.bodyLarge,
                    color = Neutral400,
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(48.dp))
                
                TaqwaXPrimaryButton(
                    text = "Acknowledge",
                    onClick = onBack,
                    gradientColors = listOf(Gold600, Gold400)
                )
            }
        }
    }
}
