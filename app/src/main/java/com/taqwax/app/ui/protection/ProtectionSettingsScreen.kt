package com.taqwax.app.ui.protection

import android.content.pm.PackageManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.domain.model.BlockedApp
import com.taqwax.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProtectionSettingsScreen(
    onBack: () -> Unit,
    viewModel: ProtectionSettingsViewModel = hiltViewModel()
) {
    val apps by viewModel.apps.collectAsState()
    val isAppBlockingEnabled by viewModel.isAppBlockingEnabled.collectAsState()
    val isVpnEnabled by viewModel.isVpnEnabled.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isEmpty()) apps
        else apps.filter { it.appName.contains(searchQuery, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Enhanced Top Bar
            CenterAlignedTopAppBar(
                title = {
                    Text("Protection Configuration", style = TaqwaXTheme.typography.titleLarge)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Neutral50,
                    navigationIconContentColor = Neutral300
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    // Global toggles
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Global Security Settings",
                            style = TaqwaXTheme.typography.titleMedium,
                            color = Neutral400,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        GlobalSettingCard(
                            icon = Icons.Rounded.Shield,
                            iconTint = Emerald500,
                            title = "VPN Safe Search & Web Filter",
                            subtitle = "Blocks inappropriate domains globally.",
                            isChecked = isVpnEnabled,
                            onCheckedChange = { viewModel.toggleVpn(it) }
                        )

                        Spacer(Modifier.height(12.dp))

                        GlobalSettingCard(
                            icon = Icons.Rounded.Block,
                            iconTint = Coral500,
                            title = "App Guard Blocking",
                            subtitle = "Prevents launching restricted apps.",
                            isChecked = isAppBlockingEnabled,
                            onCheckedChange = { viewModel.toggleAppBlocking(it) }
                        )
                    }
                }

                item {
                    Divider(color = DarkSurfaceBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "App Guard Rules",
                            style = TaqwaXTheme.typography.titleMedium,
                            color = Neutral400,
                            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search apps...", color = Neutral600) },
                            leadingIcon = { Icon(Icons.Rounded.Search, tint = Neutral500, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkSurfaceElevated,
                                unfocusedContainerColor = DarkSurfaceElevated,
                                focusedBorderColor = Emerald500,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = Neutral50,
                                unfocusedTextColor = Neutral50
                            )
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }

                items(filteredApps, key = { it.packageName }) { app ->
                    AppBlockItem(
                        app = app,
                        onToggle = { isBlocked -> viewModel.setAppBlocked(app.packageName, isBlocked) }
                    )
                }

                if (filteredApps.isEmpty()) {
                    item {
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No apps found" else "Loading apps...",
                            style = TaqwaXTheme.typography.bodyMedium,
                            color = Neutral500,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSettingCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceElevated)
            .clickable { onCheckedChange(!isChecked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = TaqwaXTheme.typography.titleMedium, color = Neutral50)
            Text(subtitle, style = TaqwaXTheme.typography.bodySmall, color = Neutral400)
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = iconTint,
                uncheckedThumbColor = Neutral400,
                uncheckedTrackColor = DarkSurfaceBorder,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun AppBlockItem(
    app: BlockedApp,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!app.isBlocked) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App icon placeholder (since actual icon needs Context/Coil + PM)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Neutral800),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = app.appName.take(1).uppercase(),
                color = Neutral400,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = TaqwaXTheme.typography.bodyLarge,
                color = if (app.isBlocked) Neutral400 else Neutral50,
            )
        }
        
        Switch(
            checked = app.isBlocked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Coral500,
                uncheckedThumbColor = Neutral400,
                uncheckedTrackColor = DarkSurfaceBorder,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
