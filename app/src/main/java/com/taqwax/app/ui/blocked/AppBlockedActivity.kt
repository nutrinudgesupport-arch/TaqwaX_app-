package com.taqwax.app.ui.blocked

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taqwax.app.ui.components.ShieldIcon
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.theme.*

class AppBlockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val packageName = intent.getStringExtra("PACKAGE_NAME") ?: "Unknown App"
        
        setContent {
            TaqwaXTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(DarkBackground, Coral500.copy(alpha = 0.2f), DarkBackground)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        ShieldIcon(
                            size = 120.dp,
                            glowColor = Coral500,
                            shieldColor = Coral600,
                            isAnimating = true
                        )
                        
                        Spacer(Modifier.height(32.dp))
                        
                        Text(
                            text = "App Blocked",
                            style = TaqwaXTheme.typography.displayMedium,
                            color = Neutral50,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(Modifier.height(16.dp))
                        
                        Text(
                            text = "TaqwaX protected you from accessing a restricted app.",
                            style = TaqwaXTheme.typography.bodyLarge,
                            color = Neutral400,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(Modifier.height(48.dp))
                        
                        TaqwaXPrimaryButton(
                            text = "Go Back",
                            onClick = { finish() },
                            icon = Icons.Rounded.Block,
                            gradientColors = listOf(Coral600, Coral400)
                        )
                    }
                }
            }
        }
    }
    
    @Deprecated("Deprecated in Java", ReplaceWith("finish()"))
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
