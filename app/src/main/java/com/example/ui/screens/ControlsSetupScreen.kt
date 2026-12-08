package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.model.DeckRuntimeState
import com.example.model.FloatingDeckSize
import com.example.service.SystemScreenBridge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconOrb
import com.example.ui.components.LiquidGlassPillBadge
import com.example.ui.components.LiquidGlassSectionHeader
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft
import kotlin.math.roundToInt

@Composable
fun ControlsSetupScreen(
    state: DeckRuntimeState,
    onRequestOverlayPermission: () -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onToggleFloating: (Boolean) -> Unit,
    onFloatingOpacityChange: (Float) -> Unit,
    onFloatingSizeChange: (FloatingDeckSize) -> Unit,
    onFloatingSnapChange: (Boolean) -> Unit,
    onNotificationBarChange: (Boolean) -> Unit,
    onStartOnBootChange: (Boolean) -> Unit,
    onSyncAutoRotateChange: (Boolean) -> Unit,
    onOledMaskChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val adbCommand = remember(context.packageName) { SystemScreenBridge.buildAdbGrantCommand(context) }
    var adbExpanded by remember { mutableStateOf(false) }

    val glassDividerColor = Color(0x16FFFFFF)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Controls & Setup",
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "PERMISSIONS, FLOATING DECK & SYSTEM SURFACES",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        // Section 1: Normal Android Permissions Checklist
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "ANDROID PERMISSIONS (NO ROOT)",
                    trailing = "${state.permissions.coreReadyCount}/3 CORE READY",
                    trailingColor = if (state.permissions.isFullyConfigured) colorScheme.tertiary else colorScheme.primary
                )

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column {
                        PermissionRow(
                            icon = Icons.Default.Layers,
                            title = "Display Over Other Apps",
                            subtitle = "Core permission for global rotation lock, fullscreen overlays, and floating controls.",
                            granted = state.permissions.hasOverlay,
                            badge = "REQUIRED",
                            onClick = onRequestOverlayPermission,
                            testTag = "perm_overlay_row"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        PermissionRow(
                            icon = Icons.Default.AccessibilityNew,
                            title = "Accessibility Auto-Switch",
                            subtitle = "Instantly applies per-app rules when switching apps & enables smart keyboard auto-yield.",
                            granted = state.permissions.hasAccessibility,
                            badge = "RECOMMENDED",
                            onClick = onRequestAccessibilityPermission,
                            testTag = "perm_accessibility_row"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        PermissionRow(
                            icon = Icons.Default.NotificationsActive,
                            title = "Notification Control Bar",
                            subtitle = "Keeps one-tap Guard, Portrait, Landscape, 4-Way, and Fullscreen buttons in your shade.",
                            granted = state.permissions.hasNotification,
                            badge = "REQUIRED",
                            onClick = onRequestNotificationPermission,
                            testTag = "perm_notifications_row"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        PermissionRow(
                            icon = Icons.Default.SettingsSuggest,
                            title = "Modify System Settings",
                            subtitle = "Optional sync with Android's built-in Auto-Rotate setting.",
                            granted = state.permissions.hasWriteSettings,
                            badge = "OPTIONAL",
                            onClick = onRequestWriteSettingsPermission,
                            testTag = "perm_write_settings_row"
                        )
                    }
                }
            }
        }

        // Section 2: Floating Mini-Deck Studio
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "FLOATING MINI-DECK",
                    trailing = if (state.preferences.floatingDeckEnabled) "VISIBLE" else "HIDDEN"
                )
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    isActive = state.preferences.floatingDeckEnabled,
                    accentColor = colorScheme.secondary
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ToggleRow(
                            title = "Show Floating Control",
                            subtitle = "Draggable edge handle to flip rotation, fullscreen, or pin app rules inside any app.",
                            checked = state.preferences.floatingDeckEnabled,
                            onCheckedChange = onToggleFloating,
                            testTag = "switch_floating_deck"
                        )

                        HorizontalDivider(color = glassDividerColor)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Handle Size",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FloatingDeckSize.entries.forEach { size ->
                                    val selected = state.preferences.floatingSize == size
                                    val rim = if (selected) {
                                        Brush.linearGradient(
                                            colors = listOf(colorScheme.secondary.copy(alpha = 0.85f), colorScheme.secondary.copy(alpha = 0.35f))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) colorScheme.secondary.copy(alpha = 0.22f)
                                                else Color(0x16FFFFFF)
                                            )
                                            .border(1.dp, rim, CircleShape)
                                            .clickable { onFloatingSizeChange(size) }
                                            .testTag("floating_size_${size.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = size.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) colorScheme.secondary else colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Overlay Opacity",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colorScheme.onSurface
                                )
                                LiquidGlassPillBadge(
                                    text = "${(state.preferences.floatingOpacity * 100).roundToInt()}%",
                                    accent = colorScheme.secondary,
                                    active = true
                                )
                            }
                            Slider(
                                value = state.preferences.floatingOpacity,
                                onValueChange = onFloatingOpacityChange,
                                valueRange = 0.35f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.secondary,
                                    activeTrackColor = colorScheme.secondary,
                                    inactiveTrackColor = Color(0x28FFFFFF)
                                )
                            )
                        }

                        ToggleRow(
                            title = "Magnetic Edge Snap",
                            subtitle = "Automatically docks the floating button cleanly against the nearest screen edge.",
                            checked = state.preferences.floatingSnapToEdge,
                            onCheckedChange = onFloatingSnapChange,
                            testTag = "switch_edge_snap"
                        )
                    }
                }
            }
        }

        // Section 3: Control Surfaces & Engine
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "CONTROL SURFACES & ENGINE",
                    trailing = "PREFERENCES"
                )
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ToggleRow(
                            title = "Interactive Notification Bar",
                            subtitle = "Displays Guard, Auto, Port, Land, 4-Way, and Fullscreen buttons right in the notification shade.",
                            checked = state.preferences.notificationBarEnabled,
                            onCheckedChange = onNotificationBarChange,
                            testTag = "switch_notif_bar"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        ToggleRow(
                            title = "OLED Clean Bar Masking",
                            subtitle = "Masks status and navigation bar regions cleanly in immersive modes without blocking touches or typing.",
                            checked = state.preferences.oledEdgeMaskEnabled,
                            onCheckedChange = onOledMaskChange,
                            testTag = "switch_oled_mask"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        ToggleRow(
                            title = "Sync System Auto-Rotate",
                            subtitle = "Keeps Android's system auto-rotate setting aligned with your selected rotation lock.",
                            checked = state.preferences.syncSystemAutoRotate,
                            onCheckedChange = onSyncAutoRotateChange,
                            testTag = "switch_sync_autorotate"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        ToggleRow(
                            title = "Restore on Device Boot",
                            subtitle = "Automatically re-arms Orienta after your phone restarts.",
                            checked = state.preferences.startOnBoot,
                            onCheckedChange = onStartOnBootChange,
                            testTag = "switch_start_boot"
                        )
                        HorizontalDivider(color = glassDividerColor)
                        ToggleRow(
                            title = "Tactile Haptic Feedback",
                            subtitle = "Subtle hardware click feedback on keycap presses and guard toggles.",
                            checked = state.preferences.hapticsEnabled,
                            onCheckedChange = onHapticsChange,
                            testTag = "switch_haptics"
                        )
                    }
                }
            }
        }

        // Quick Settings Tile Tip Glass Card
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    LiquidGlassIconOrb(
                        icon = Icons.Default.GridView,
                        contentDescription = "Quick Settings Tiles",
                        active = true,
                        accentColor = colorScheme.primary,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Quick Settings Tiles Ready",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Swipe down twice from the top of your screen, tap the pencil (Edit) icon, and drag 'Rotation Lock' and 'Fullscreen Mode' into your Quick Settings panel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Optional Advanced ADB Boost
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                isActive = state.permissions.hasWriteSecureSettings,
                accentColor = colorScheme.tertiary
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { adbExpanded = !adbExpanded }
                            .testTag("adb_boost_expand_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidGlassIconOrb(
                            icon = if (state.permissions.hasWriteSecureSettings) Icons.Default.VerifiedUser else Icons.Default.Terminal,
                            contentDescription = "Optional ADB boost",
                            active = state.permissions.hasWriteSecureSettings,
                            accentColor = colorScheme.tertiary,
                            size = 40.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Optional ADB Boost (Advanced)",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = if (state.permissions.hasWriteSecureSettings) {
                                    "WRITE_SECURE_SETTINGS Active — Native policy_control enabled"
                                } else {
                                    "Not required. Optional one-time command for legacy OEM policy_control."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.permissions.hasWriteSecureSettings) colorScheme.tertiary else colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (adbExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (adbExpanded) "Collapse ADB section" else "Expand ADB section",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = adbExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Orienta already works with normal Android permissions above. If your device ROM supports system policy_control, you may optionally grant WRITE_SECURE_SETTINGS via computer or Wireless Debugging:",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0x99060A10))
                                    .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = adbCommand,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.secondary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(adbCommand))
                                        onShowMessage("Copied ADB command to clipboard")
                                    },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, Color(0x38FFFFFF)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("copy_adb_command_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy ADB command",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                Button(
                                    onClick = {
                                        onRefreshPermissions()
                                        val granted = state.permissions.hasWriteSecureSettings
                                        onShowMessage(
                                            if (granted) "ADB Boost verified and active"
                                            else "Standard normal-permission mode active (ADB not granted)"
                                        )
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("verify_adb_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colorScheme.secondary,
                                        contentColor = colorScheme.onSecondary
                                    )
                                ) {
                                    Text("Verify Now")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    badge: String,
    onClick: () -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidGlassIconOrb(
            icon = if (granted) Icons.Default.CheckCircle else icon,
            contentDescription = title,
            active = granted,
            accentColor = if (granted) colorScheme.tertiary else colorScheme.primary,
            size = 42.dp,
            iconSize = 20.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }

        LiquidGlassPillBadge(
            text = if (granted) "GRANTED" else if (badge == "OPTIONAL") "SETUP" else "GRANT",
            accent = if (granted) colorScheme.tertiary else colorScheme.primary,
            active = true
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary,
                uncheckedThumbColor = Color(0xFFCBD5E1),
                uncheckedTrackColor = Color(0x28FFFFFF),
                uncheckedBorderColor = Color(0x38FFFFFF)
            )
        )
    }
}
