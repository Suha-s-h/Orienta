package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ScreenLockLandscape
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.ScreenLockRotation
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BuiltInPresets
import com.example.model.DeckPreset
import com.example.model.DeckRuntimeState
import com.example.model.ImmersiveMode
import com.example.model.RotationMode
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconOrb
import com.example.ui.components.LiquidGlassPillBadge
import com.example.ui.components.LiquidGlassSectionHeader
import com.example.ui.components.ViewportTelemetryStage
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft

@Composable
fun DeckScreen(
    state: DeckRuntimeState,
    onToggleMaster: (Boolean) -> Unit,
    onToggleGuard: (Boolean) -> Unit,
    onSelectRotation: (RotationMode) -> Unit,
    onSelectImmersive: (ImmersiveMode) -> Unit,
    onApplyPreset: (DeckPreset) -> Unit,
    onToggleFloating: (Boolean) -> Unit,
    onResetAll: () -> Unit,
    onOpenSetupTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.preferences.hapticsEnabled

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row with Floating Glass Capsule Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Orienta",
                        style = MaterialTheme.typography.displaySmall,
                        color = colorScheme.onBackground
                    )
                    Text(
                        text = "UNIVERSAL ROTATION & FULLSCREEN CONTROLLER",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                val floatingOn = state.preferences.floatingDeckEnabled
                val pillRim = if (floatingOn) {
                    Brush.linearGradient(
                        colors = listOf(colorScheme.secondary.copy(alpha = 0.85f), colorScheme.secondary.copy(alpha = 0.35f))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
                    )
                }

                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (floatingOn) colorScheme.secondary.copy(alpha = 0.22f)
                            else GlassFillElevated
                        )
                        .border(1.dp, pillRim, CircleShape)
                        .clickable {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFloating(!floatingOn)
                        }
                        .testTag("quick_floating_toggle")
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Toggle floating mini-deck overlay",
                        tint = if (floatingOn) colorScheme.secondary else colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (floatingOn) "FLOAT ON" else "FLOAT",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (floatingOn) colorScheme.secondary else colorScheme.onSurface
                    )
                }
            }
        }

        // Master Power Switch Glass Card
        item {
            val masterOn = state.preferences.masterEnabled
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("master_power_card"),
                shape = RoundedCornerShape(24.dp),
                isActive = masterOn,
                accentColor = colorScheme.primary,
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleMaster(!masterOn)
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiquidGlassIconOrb(
                        icon = Icons.Default.PowerSettingsNew,
                        contentDescription = "Orienta Master Power Switch",
                        active = masterOn,
                        accentColor = colorScheme.primary,
                        size = 46.dp,
                        iconSize = 24.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ORIENTA ENGINE",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            LiquidGlassPillBadge(
                                text = if (masterOn) "ACTIVE" else "STANDBY",
                                accent = colorScheme.primary,
                                active = masterOn
                            )
                        }
                        Text(
                            text = if (masterOn) {
                                "All background services, overlays & controls running"
                            } else {
                                "All overlays & services paused • Zero battery usage"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = masterOn,
                        onCheckedChange = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMaster(it)
                        },
                        colors = glassSwitchColors(colorScheme.primary, colorScheme.onPrimary)
                    )
                }
            }
        }

        // Overlay Permission Readiness Callout
        if (!state.permissions.hasOverlay) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("permission_readiness_banner"),
                    shape = RoundedCornerShape(20.dp),
                    isActive = true,
                    accentColor = colorScheme.error,
                    onClick = onOpenSetupTab
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiquidGlassIconOrb(
                            icon = Icons.Default.Warning,
                            contentDescription = "Permission required",
                            active = true,
                            accentColor = colorScheme.error,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Enable Display Over Other Apps",
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Required for global rotation lock, fullscreen overlays, and floating controls across all apps.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        LiquidGlassPillBadge(
                            text = "SETUP",
                            accent = colorScheme.error,
                            active = true
                        )
                    }
                }
            }
        }

        // Live Animated Frosted Telemetry Stage
        item {
            ViewportTelemetryStage(
                state = state,
                onResetAll = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResetAll()
                }
            )
        }

        // Global Orientation Guard Shield Card
        item {
            val guardOn = state.preferences.guardEnabled
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("master_guard_card"),
                shape = RoundedCornerShape(24.dp),
                isActive = guardOn,
                accentColor = colorScheme.primary,
                onClick = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleGuard(!guardOn)
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiquidGlassIconOrb(
                        icon = Icons.Default.Security,
                        contentDescription = "Global rotation guard shield",
                        active = guardOn,
                        accentColor = colorScheme.primary,
                        size = 46.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Global Orientation Guard",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (guardOn) {
                                "Active — preventing other apps from overriding orientation"
                            } else {
                                "Standby — enable to enforce lock across all apps"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = guardOn,
                        onCheckedChange = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleGuard(it)
                        },
                        modifier = Modifier.testTag("master_guard_switch"),
                        colors = glassSwitchColors(colorScheme.primary, colorScheme.onPrimary)
                    )
                }
            }
        }

        // Quick Presets Frosted Capsules
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "QUICK PRESETS",
                    trailing = "ONE-TAP PROFILES"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(BuiltInPresets.all, key = { it.id }) { preset ->
                        val isActive = state.preferences.guardEnabled == preset.enableGuard &&
                            state.preferences.globalRotationMode == preset.rotationMode &&
                            state.preferences.globalImmersiveMode == preset.immersiveMode
                        PresetGlassCard(
                            preset = preset,
                            isActive = isActive,
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onApplyPreset(preset)
                            }
                        )
                    }
                }
            }
        }

        // 8-Mode Rotation Control Matrix (Liquid Glass Control Center Tiles)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "ROTATION MATRIX",
                    trailing = state.preferences.globalRotationMode.angleBadge
                )
                val modes = RotationMode.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    modes.chunked(4).forEach { rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            rowModes.forEach { mode ->
                                val selected = state.preferences.globalRotationMode == mode &&
                                    (state.preferences.guardEnabled || mode == RotationMode.AUTO_SYSTEM)
                                GlassMatrixTile(
                                    icon = rotationIconFor(mode),
                                    title = mode.shortLabel,
                                    subtitle = mode.angleBadge,
                                    selected = selected,
                                    accentColor = colorScheme.primary,
                                    onClick = {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectRotation(mode)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rotation_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4-Mode Fullscreen Immersive Matrix (Wide Frosted Glass Cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(
                    title = "FULLSCREEN IMMERSIVE",
                    trailing = state.preferences.globalImmersiveMode.title.uppercase()
                )
                val modes = ImmersiveMode.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    modes.chunked(2).forEach { rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowModes.forEach { mode ->
                                val selected = state.preferences.globalImmersiveMode == mode
                                WideGlassImmersiveTile(
                                    icon = immersiveIconFor(mode),
                                    title = mode.title,
                                    badge = mode.badge,
                                    description = mode.description,
                                    selected = selected,
                                    onClick = {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectImmersive(mode)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("immersive_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun glassSwitchColors(accent: Color, onAccent: Color) = SwitchDefaults.colors(
    checkedThumbColor = onAccent,
    checkedTrackColor = accent,
    uncheckedThumbColor = Color(0xFFCBD5E1),
    uncheckedTrackColor = Color(0x28FFFFFF),
    uncheckedBorderColor = Color(0x38FFFFFF)
)

@Composable
private fun PresetGlassCard(
    preset: DeckPreset,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val accent = if (preset.immersiveMode.isImmersiveActive && !preset.rotationMode.isForcedLock) {
        colorScheme.secondary
    } else {
        colorScheme.primary
    }

    LiquidGlassCard(
        modifier = Modifier.testTag("preset_${preset.id}"),
        shape = RoundedCornerShape(18.dp),
        isActive = isActive,
        accentColor = accent,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) accent
                            else if (preset.immersiveMode.isImmersiveActive) colorScheme.secondary.copy(alpha = 0.7f)
                            else colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                )
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) accent else colorScheme.onSurface
                )
            }
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GlassMatrixTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    LiquidGlassCard(
        modifier = modifier.height(94.dp),
        shape = RoundedCornerShape(20.dp),
        isActive = selected,
        accentColor = accentColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accentColor else colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            LiquidGlassIconOrb(
                icon = icon,
                contentDescription = title,
                active = selected,
                accentColor = accentColor,
                size = 38.dp,
                iconSize = 20.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accentColor else colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WideGlassImmersiveTile(
    icon: ImageVector,
    title: String,
    badge: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.secondary
    LiquidGlassCard(
        modifier = modifier.height(114.dp),
        shape = RoundedCornerShape(22.dp),
        isActive = selected,
        accentColor = accent,
        borderWidth = if (selected) 1.5.dp else 1.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassIconOrb(
                    icon = icon,
                    contentDescription = title,
                    active = selected,
                    accentColor = accent,
                    size = 34.dp,
                    iconSize = 18.dp
                )
                LiquidGlassPillBadge(
                    text = if (selected) "✓ $badge" else badge,
                    accent = accent,
                    active = selected
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) accent else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun rotationIconFor(mode: RotationMode): ImageVector = when (mode) {
    RotationMode.AUTO_SYSTEM -> Icons.Default.AutoMode
    RotationMode.FULL_SENSOR -> Icons.Default.ScreenRotation
    RotationMode.PORTRAIT -> Icons.Default.ScreenLockPortrait
    RotationMode.REVERSE_PORTRAIT -> Icons.Default.StayCurrentPortrait
    RotationMode.SENSOR_PORTRAIT -> Icons.Default.ScreenLockRotation
    RotationMode.LANDSCAPE -> Icons.Default.ScreenLockLandscape
    RotationMode.REVERSE_LANDSCAPE -> Icons.Default.StayCurrentLandscape
    RotationMode.SENSOR_LANDSCAPE -> Icons.AutoMirrored.Filled.ScreenShare
}

private fun immersiveIconFor(mode: ImmersiveMode): ImageVector = when (mode) {
    ImmersiveMode.NORMAL -> Icons.Outlined.FullscreenExit
    ImmersiveMode.HIDE_STATUS -> Icons.Default.ViewAgenda
    ImmersiveMode.HIDE_NAVIGATION -> Icons.Default.CropFree
    ImmersiveMode.FULL_IMMERSIVE -> Icons.Default.Fullscreen
}
