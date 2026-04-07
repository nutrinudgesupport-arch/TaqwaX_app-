package com.taqwax.app.ui.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taqwax.app.ui.components.TaqwaXPrimaryButton
import com.taqwax.app.ui.components.TaqwaXSecondaryButton
import com.taqwax.app.ui.theme.*

data class PermissionItem(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
    val isRequired: Boolean = true,
)

@Composable
fun PermissionsGatewayScreen(
    onNavigateToAccessibilityGuide: () -> Unit,
    onAllPermissionsGranted: () -> Unit,
    viewModel: PermissionsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val grantedPermissions by viewModel.grantedPermissions.collectAsState()

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) viewModel.markPermissionGranted("notifications")
    }

    val vpnPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        viewModel.markPermissionGranted("vpn")
    }

    val permissions = remember {
        listOf(
            PermissionItem(
                id = "vpn",
                icon = Icons.Rounded.Shield,
                title = "VPN Permission",
                description = "Required to filter harmful content at the network level",
            ),
            PermissionItem(
                id = "notifications",
                icon = Icons.Rounded.Notifications,
                title = "Notifications",
                description = "Stay informed about your protection status and alerts",
            ),
            PermissionItem(
                id = "accessibility",
                icon = Icons.Rounded.Accessibility,
                title = "Accessibility Service",
                description = "Required to detect and block restricted applications",
            ),
            PermissionItem(
                id = "overlay",
                icon = Icons.Rounded.Layers,
                title = "Display Over Apps",
                description = "Shows blocking screen when a restricted app is opened",
            ),
            PermissionItem(
                id = "device_admin",
                icon = Icons.Rounded.Security,
                title = "Device Administrator",
                description = "Prevents circumventing protection during moments of weakness",
            ),
            PermissionItem(
                id = "battery",
                icon = Icons.Rounded.BatteryStd,
                title = "Ignore Battery Optimizations",
                description = "Critical for Xiaomi/Samsung devices to prevent the system from killing the blocker",
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DarkBackground, Emerald950.copy(alpha = 0.1f), DarkBackground)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimensions.screenPaddingHorizontal),
        ) {
            Spacer(Modifier.height(48.dp))

            // Header
            Text(
                text = "🔐",
                fontSize = 48.sp,
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Permissions",
                style = TaqwaXTheme.typography.displaySmall,
                color = Neutral50,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "TaqwaX needs these permissions to protect you effectively",
                style = TaqwaXTheme.typography.bodyMedium,
                color = Neutral400,
            )

            Spacer(Modifier.height(32.dp))

            // Permission cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                permissions.forEach { permission ->
                    val isGranted = grantedPermissions.contains(permission.id)
                    PermissionCard(
                        permission = permission,
                        isGranted = isGranted,
                        onClick = {
                            when (permission.id) {
                                "vpn" -> {
                                    val vpnIntent = VpnService.prepare(context)
                                    if (vpnIntent != null) {
                                        vpnPermLauncher.launch(vpnIntent)
                                    } else {
                                        viewModel.markPermissionGranted("vpn")
                                    }
                                }
                                "notifications" -> {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    } else {
                                        viewModel.markPermissionGranted("notifications")
                                    }
                                }
                                "accessibility" -> {
                                    onNavigateToAccessibilityGuide()
                                }
                                "overlay" -> {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        android.net.Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                    viewModel.markPermissionGranted("overlay")
                                }
                                "device_admin" -> {
                                    val compName = android.content.ComponentName(context, "com.taqwax.app.receiver.TaqwaDeviceAdminReceiver")
                                    val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                        putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
                                        putExtra(android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Required to protect TaqwaX from unauthorized uninstallation.")
                                    }
                                    context.startActivity(intent)
                                    viewModel.markPermissionGranted("device_admin")
                                }
                                "battery" -> {
                                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                    context.startActivity(intent)
                                    viewModel.markPermissionGranted("battery")
                                }
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Privacy assurance
            Text(
                text = "🔒 Your data never leaves your device",
                style = TaqwaXTheme.typography.bodySmall,
                color = Neutral500,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            TaqwaXPrimaryButton(
                text = "Continue to Dashboard",
                onClick = {
                    viewModel.completeOnboarding()
                    onAllPermissionsGranted()
                },
            )

            Spacer(Modifier.height(32.dp))
            
            // Limitation Disclaimer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated.copy(alpha = 0.5f))
                    .border(1.dp, Coral600.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "⚠️ System Architecture Limitations",
                        style = TaqwaXTheme.typography.titleSmall,
                        color = Coral400,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Please note: Android fundamentally prevents all third-party blockers from functioning if you surgically reboot your device into 'Safe Mode'." +
                               " Certain Chinese OEMs (Xiaomi, Oppo, Huawei) may also silently force-stop operations if battery optimizations are not strictly disabled above.",
                        style = TaqwaXTheme.typography.bodySmall,
                        color = Neutral400,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PermissionCard(
    permission: PermissionItem,
    isGranted: Boolean,
    onClick: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isGranted) Emerald600 else DarkSurfaceBorder,
        animationSpec = tween(300),
        label = "perm_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isGranted) Emerald600.copy(alpha = 0.08f) else DarkSurfaceElevated,
        animationSpec = tween(300),
        label = "perm_bg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = !isGranted, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isGranted) Emerald600.copy(alpha = 0.15f)
                    else Neutral700.copy(alpha = 0.3f)
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isGranted) Icons.Rounded.CheckCircle else permission.icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = if (isGranted) Emerald400 else Neutral400,
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = permission.title,
                style = TaqwaXTheme.typography.titleSmall,
                color = if (isGranted) Emerald400 else Neutral100,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = permission.description,
                style = TaqwaXTheme.typography.bodySmall,
                color = Neutral400,
            )
        }

        if (!isGranted) {
            Text(
                text = if (permission.isRequired) "Required" else "Optional",
                style = TaqwaXTheme.typography.labelSmall,
                color = if (permission.isRequired) Coral400 else Neutral500,
            )
        }
    }
}
