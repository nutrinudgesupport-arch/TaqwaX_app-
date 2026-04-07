package com.taqwax.app.ui.nightmode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightModeScreen(
    onBack: () -> Unit,
    viewModel: NightModeViewModel = hiltViewModel()
) {
    val enabled by viewModel.enabled.collectAsState()
    val startHour by viewModel.startHour.collectAsState()
    val endHour by viewModel.endHour.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text("Night Lock", style = TaqwaXTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent, titleContentColor = Neutral50, navigationIconContentColor = Neutral300
                )
            )

            Column(modifier = Modifier.padding(24.dp)) {
                // Hero
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(80.dp), tint = SemanticInfo)
                }
                
                Spacer(Modifier.height(32.dp))
                
                Text(
                    text = "Automated Protection",
                    style = TaqwaXTheme.typography.headlineMedium,
                    color = Neutral50
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Ensure strict enforcement during vulnerable hours. While active, protection cannot be paused or bypassed.",
                    style = TaqwaXTheme.typography.bodyMedium,
                    color = Neutral400,
                    lineHeight = 22.sp
                )
                
                Spacer(Modifier.height(40.dp))
                
                // Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceElevated)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Night Lock", style = TaqwaXTheme.typography.titleMedium, color = Neutral50)
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { viewModel.toggleEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White, checkedTrackColor = SemanticInfo,
                            uncheckedThumbColor = Neutral400, uncheckedTrackColor = DarkSurfaceBorder, uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                if (enabled) {
                    Spacer(Modifier.height(24.dp))
                    Text("Schedule", style = TaqwaXTheme.typography.titleSmall, color = Neutral400)
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TimeCard(
                            label = "Start",
                            timeString = formatTime(startHour, 0),
                            modifier = Modifier.weight(1f)
                        )
                        TimeCard(
                            label = "End",
                            timeString = formatTime(endHour, 0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeCard(label: String, timeString: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceElevated)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = TaqwaXTheme.typography.labelMedium, color = Neutral400)
        Spacer(Modifier.height(8.dp))
        Text(timeString, style = TaqwaXTheme.typography.headlineLarge, color = Neutral50)
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val isPm = hour >= 12
    val h = if (hour % 12 == 0) 12 else hour % 12
    val m = minute.toString().padStart(2, '0')
    val ampm = if (isPm) "PM" else "AM"
    return "$h:$m $ampm"
}
