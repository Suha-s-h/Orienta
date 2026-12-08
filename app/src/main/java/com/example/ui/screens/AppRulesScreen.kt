package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.model.BuiltInPresets
import com.example.model.DeckRuntimeState
import com.example.model.ImmersiveMode
import com.example.model.RotationMode
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconOrb
import com.example.ui.components.LiquidGlassPillBadge
import com.example.ui.theme.GlassFillBase
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.GlassFillSheet
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft
import com.example.ui.viewmodel.AppRuleRowUi
import com.example.ui.viewmodel.AppRulesFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRulesScreen(
    state: DeckRuntimeState,
    rows: List<AppRuleRowUi>,
    isLoading: Boolean,
    searchQuery: String,
    selectedFilter: AppRulesFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (AppRulesFilter) -> Unit,
    onSaveRule: (String, String, RotationMode, ImmersiveMode, String?) -> Unit,
    onToggleRule: (String, Boolean) -> Unit,
    onDeleteRule: (String, String) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var editingRow by remember { mutableStateOf<AppRuleRowUi?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "App Rules",
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "PER-APP ROTATION & FULLSCREEN AUTOMATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
            val activeCount = rows.count { it.rule != null && it.rule.isEnabled }
            LiquidGlassPillBadge(
                text = "$activeCount ACTIVE",
                accent = colorScheme.primary,
                active = activeCount > 0,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!state.permissions.hasAccessibility) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enable_accessibility_banner"),
                shape = RoundedCornerShape(20.dp),
                isActive = true,
                accentColor = colorScheme.secondary,
                onClick = onOpenAccessibilitySettings
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassIconOrb(
                        icon = Icons.Default.AccessibilityNew,
                        contentDescription = "Enable Accessibility Service",
                        active = true,
                        accentColor = colorScheme.secondary,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Auto-Switch Accessibility",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Tap to detect app launches and apply per-app rules automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    LiquidGlassPillBadge(
                        text = "ENABLE",
                        accent = colorScheme.secondary,
                        active = true
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Frosted Glass Search Pill
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_apps_input"),
            placeholder = {
                Text(
                    text = "Search installed apps…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search apps",
                    tint = colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GlassFillElevated,
                unfocusedContainerColor = GlassFillBase,
                focusedBorderColor = colorScheme.primary.copy(alpha = 0.8f),
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Frosted Glass Filter Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppRulesFilter.entries.forEach { filter ->
                val selected = selectedFilter == filter
                val rim = if (selected) {
                    Brush.linearGradient(
                        colors = listOf(colorScheme.primary.copy(alpha = 0.85f), colorScheme.primary.copy(alpha = 0.35f))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
                    )
                }
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(if (selected) colorScheme.primary.copy(alpha = 0.22f) else GlassFillBase)
                        .border(1.dp, rim, CircleShape)
                        .clickable { onFilterSelected(filter) }
                        .testTag("filter_${filter.name.lowercase()}")
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colorScheme.primary)
            }
        } else if (rows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp, start = 12.dp, end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconOrb(
                            icon = Icons.Default.Apps,
                            contentDescription = null,
                            active = false,
                            accentColor = colorScheme.primary,
                            size = 52.dp,
                            iconSize = 26.dp
                        )
                        Text(
                            text = if (selectedFilter == AppRulesFilter.CONFIGURED) {
                                "No per-app rules yet"
                            } else {
                                "No matching apps found"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedFilter == AppRulesFilter.CONFIGURED) {
                                "Switch to All Apps and tap any app to configure automatic rotation and fullscreen modes."
                            } else {
                                "Try a different search keyword or switch filters."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        if (selectedFilter == AppRulesFilter.CONFIGURED) {
                            OutlinedButton(
                                onClick = { onFilterSelected(AppRulesFilter.ALL) },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.65f)),
                                modifier = Modifier.testTag("browse_all_apps_button")
                            ) {
                                Text("Browse All Apps", color = colorScheme.primary)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rows, key = { it.app.packageName }) { row ->
                    AppRuleRowCard(
                        row = row,
                        onClick = { editingRow = row },
                        onToggleEnabled = { enabled ->
                            onToggleRule(row.app.packageName, enabled)
                        }
                    )
                }
            }
        }
    }

    val currentEdit = editingRow
    if (currentEdit != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { editingRow = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = GlassFillSheet,
            contentColor = colorScheme.onSurface
        ) {
            AppRuleEditorSheet(
                row = currentEdit,
                onSave = { rot, imm, presetTag ->
                    onSaveRule(currentEdit.app.packageName, currentEdit.app.label, rot, imm, presetTag)
                    editingRow = null
                },
                onDelete = {
                    onDeleteRule(currentEdit.app.packageName, currentEdit.app.label)
                    editingRow = null
                },
                onDismiss = { editingRow = null }
            )
        }
    }
}

@Composable
private fun AppRuleRowCard(
    row: AppRuleRowUi,
    onClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rule = row.rule
    val isRuleActive = rule != null && rule.isEnabled

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_rule_card_${row.app.packageName}"),
        shape = RoundedCornerShape(20.dp),
        isActive = isRuleActive,
        accentColor = colorScheme.primary,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InstalledAppIcon(
                packageName = row.app.packageName,
                appLabel = row.app.label
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = row.app.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (rule != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LiquidGlassPillBadge(
                            text = rule.rotationMode.shortLabel,
                            accent = colorScheme.primary,
                            active = isRuleActive && rule.rotationMode.isForcedLock
                        )
                        LiquidGlassPillBadge(
                            text = rule.immersiveMode.shortLabel,
                            accent = colorScheme.secondary,
                            active = isRuleActive && rule.immersiveMode.isImmersiveActive
                        )
                    }
                } else {
                    Text(
                        text = "Follows global deck",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (rule != null) {
                Switch(
                    checked = rule.isEnabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colorScheme.onPrimary,
                        checkedTrackColor = colorScheme.primary,
                        uncheckedThumbColor = Color(0xFFCBD5E1),
                        uncheckedTrackColor = Color(0x28FFFFFF),
                        uncheckedBorderColor = Color(0x38FFFFFF)
                    )
                )
            } else {
                LiquidGlassIconOrb(
                    icon = Icons.Default.Tune,
                    contentDescription = "Configure rule for ${row.app.label}",
                    active = false,
                    accentColor = colorScheme.primary,
                    size = 34.dp,
                    iconSize = 18.dp
                )
            }
        }
    }
}

@Composable
private fun InstalledAppIcon(
    packageName: String,
    appLabel: String
) {
    val context = LocalContext.current
    val bitmap: ImageBitmap? = remember(packageName) {
        try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawable.toBitmap(width = 96, height = 96).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    val iconShape = RoundedCornerShape(13.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "$appLabel icon",
            modifier = Modifier
                .size(44.dp)
                .clip(iconShape)
                .border(1.dp, Color(0x33FFFFFF), iconShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(iconShape)
                .background(Color(0x20FFFFFF))
                .border(1.dp, Color(0x33FFFFFF), iconShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = appLabel.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppRuleEditorSheet(
    row: AppRuleRowUi,
    onSave: (RotationMode, ImmersiveMode, String?) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var chosenRotation by remember(row) {
        mutableStateOf(row.rule?.rotationMode ?: RotationMode.LANDSCAPE)
    }
    var chosenImmersive by remember(row) {
        mutableStateOf(row.rule?.immersiveMode ?: ImmersiveMode.FULL_IMMERSIVE)
    }
    var chosenPresetTag by remember(row) { mutableStateOf(row.rule?.presetTag) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InstalledAppIcon(row.app.packageName, row.app.label)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.app.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )
                Text(
                    text = row.app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "QUICK PRESETS",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuiltInPresets.all.filter { it.id != "reset" }.forEach { preset ->
                    val matched = chosenRotation == preset.rotationMode &&
                        chosenImmersive == preset.immersiveMode
                    SheetGlassChip(
                        text = preset.title,
                        selected = matched,
                        accent = colorScheme.primary,
                        onClick = {
                            chosenRotation = preset.rotationMode
                            chosenImmersive = preset.immersiveMode
                            chosenPresetTag = preset.title
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "ROTATION OVERRIDE",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RotationMode.entries.forEach { mode ->
                    val selected = chosenRotation == mode
                    SheetGlassChip(
                        text = "${mode.shortLabel} (${mode.angleBadge})",
                        selected = selected,
                        accent = colorScheme.primary,
                        onClick = {
                            chosenRotation = mode
                            chosenPresetTag = null
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "FULLSCREEN MODE",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ImmersiveMode.entries.forEach { mode ->
                    val selected = chosenImmersive == mode
                    SheetGlassChip(
                        text = mode.title,
                        selected = selected,
                        accent = colorScheme.secondary,
                        onClick = {
                            chosenImmersive = mode
                            chosenPresetTag = null
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (row.rule != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("delete_app_rule_button"),
                    border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.error)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove rule",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Remove")
                }
            } else {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0x38FFFFFF)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel")
                }
            }

            Button(
                onClick = { onSave(chosenRotation, chosenImmersive, chosenPresetTag) },
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_app_rule_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Text("Save App Rule")
            }
        }
    }
}

@Composable
private fun SheetGlassChip(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rim = if (selected) accent.copy(alpha = 0.75f) else Color(0x2EFFFFFF)
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else Color(0x18FFFFFF))
            .border(1.dp, rim, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else colorScheme.onSurface
        )
    }
}
