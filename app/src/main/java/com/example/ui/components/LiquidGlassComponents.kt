package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberWarmGlow
import com.example.ui.theme.GlassFillBase
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.GlassSheenBottom
import com.example.ui.theme.GlassSheenTop
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft
import com.example.ui.theme.ObsidianChassis
import com.example.ui.theme.OceanTealGlow
import com.example.ui.theme.SapphireDepthGlow

/**
 * Static, battery-free Liquid Glass ambient depth canvas rendered behind all screens.
 * Uses smooth multi-stop radial gradients (zero continuous animation or GPU blur passes).
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianChassis)
            .drawWithCache {
                val tealBrush = Brush.radialGradient(
                    colors = listOf(
                        OceanTealGlow.copy(alpha = 0.62f),
                        OceanTealGlow.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.10f),
                    radius = size.maxDimension * 0.62f
                )
                val sapphireBrush = Brush.radialGradient(
                    colors = listOf(
                        SapphireDepthGlow.copy(alpha = 0.56f),
                        SapphireDepthGlow.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.48f),
                    radius = size.maxDimension * 0.58f
                )
                val amberBrush = Brush.radialGradient(
                    colors = listOf(
                        AmberWarmGlow.copy(alpha = 0.40f),
                        AmberWarmGlow.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.86f),
                    radius = size.maxDimension * 0.48f
                )
                onDrawBehind {
                    drawRect(brush = tealBrush)
                    drawRect(brush = sapphireBrush)
                    drawRect(brush = amberBrush)
                }
            },
        content = content
    )
}

/**
 * Translucent frosted glass container with top-left specular rim highlight and
 * optional tinted luminous glow when active.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    isActive: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    elevated: Boolean = false,
    borderWidth: Dp = if (isActive) 1.25.dp else 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseFill = if (elevated) GlassFillElevated else GlassFillBase
    val sheenBrush = Brush.linearGradient(
        colors = listOf(
            if (isActive) accentColor.copy(alpha = 0.22f) else GlassSheenTop,
            if (isActive) accentColor.copy(alpha = 0.08f) else GlassSheenBottom
        )
    )
    val rimBrush = if (isActive) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.82f),
                GlassSpecularTopLeft.copy(alpha = 0.25f),
                accentColor.copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                GlassSpecularTopLeft,
                GlassSpecularMid,
                GlassSpecularBottomRight
            )
        )
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(baseFill)
            .background(sheenBrush)
            .border(width = borderWidth, brush = rimBrush, shape = shape)
            .then(clickableModifier),
        content = content
    )
}

/**
 * Circular frosted icon orb with optional luminous inner glow for active toggles.
 */
@Composable
fun LiquidGlassIconOrb(
    icon: ImageVector,
    contentDescription: String?,
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val colorScheme = MaterialTheme.colorScheme
    val orbFill = if (active) {
        Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.36f),
                accentColor.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0x26FFFFFF),
                Color(0x0DFFFFFF)
            )
        )
    }
    val orbBorder = if (active) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.88f),
                Color(0x40FFFFFF),
                accentColor.copy(alpha = 0.50f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0x45FFFFFF),
                Color(0x14FFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(orbFill)
            .border(1.dp, orbBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) accentColor else colorScheme.onSurface,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Translucent capsule badge for telemetry, status, and rule tags.
 */
@Composable
fun LiquidGlassPillBadge(
    text: String,
    accent: Color,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (active) accent.copy(alpha = 0.22f) else Color(0x16FFFFFF)
            )
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.70f) else Color(0x28FFFFFF),
                shape = CircleShape
            )
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) accent else colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LiquidGlassSectionHeader(
    title: String,
    trailing: String,
    modifier: Modifier = Modifier,
    trailingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall,
            color = trailingColor
        )
    }
}
