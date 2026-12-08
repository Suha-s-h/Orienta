package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DeckRuntimeState
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft

@Composable
fun ViewportTelemetryStage(
    state: DeckRuntimeState,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val rotationMode = state.effectiveRotationMode
    val immersiveMode = state.effectiveImmersiveMode
    val guardActive = state.preferences.guardEnabled || state.activeAppRulePackage != null

    val animatedDegrees by animateFloatAsState(
        targetValue = if (guardActive) rotationMode.previewDegrees else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "viewport_rotation"
    )
    val statusBarAlpha by animateFloatAsState(
        targetValue = if (immersiveMode.hidesStatusBar) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "status_bar_alpha"
    )
    val navBarAlpha by animateFloatAsState(
        targetValue = if (immersiveMode.hidesNavBar) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "nav_bar_alpha"
    )

    val ledColor by animateColorAsState(
        targetValue = when {
            guardActive && rotationMode.isForcedLock -> colorScheme.primary
            immersiveMode.isImmersiveActive -> colorScheme.secondary
            else -> colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        },
        label = "led_color"
    )

    val activeStage = guardActive && rotationMode.isForcedLock || immersiveMode.isImmersiveActive

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        isActive = activeStage,
        accentColor = if (guardActive && rotationMode.isForcedLock) colorScheme.primary else colorScheme.secondary,
        elevated = true
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ledColor.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(200f, 150f),
                        radius = 460f
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Frosted Instrument Lens Preview
                val wellShape = RoundedCornerShape(22.dp)
                val wellRim = Brush.linearGradient(
                    colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
                )
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(wellShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0x28FFFFFF),
                                    Color(0x0D0A1019)
                                )
                            )
                        )
                        .border(1.dp, wellRim, wellShape),
                    contentAlignment = Alignment.Center
                ) {
                    val primaryAccent = colorScheme.primary
                    val secondaryAccent = colorScheme.secondary
                    val frameColor = Color(0x66FFFFFF)
                    val screenFill = Color(0xB3070C14)
                    val barColor = colorScheme.onSurfaceVariant

                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dialRadius = size.minDimension * 0.48f

                        drawCircle(
                            color = Color(0x30FFFFFF),
                            radius = dialRadius,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        listOf(0f, 90f, 180f, 270f).forEach { deg ->
                            rotate(degrees = deg, pivot = center) {
                                drawLine(
                                    color = if (guardActive && rotationMode.previewDegrees == deg && rotationMode.isForcedLock) {
                                        primaryAccent
                                    } else {
                                        Color(0x4DFFFFFF)
                                    },
                                    start = Offset(center.x, center.y - dialRadius - 2.dp.toPx()),
                                    end = Offset(center.x, center.y - dialRadius + 4.dp.toPx()),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }

                        rotate(degrees = animatedDegrees, pivot = center) {
                            val phoneW = size.minDimension * 0.44f
                            val phoneH = size.minDimension * 0.72f
                            val left = center.x - phoneW / 2f
                            val top = center.y - phoneH / 2f

                            drawRoundRect(
                                color = screenFill,
                                topLeft = Offset(left, top),
                                size = Size(phoneW, phoneH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                            drawRoundRect(
                                color = if (guardActive && rotationMode.isForcedLock) primaryAccent else frameColor,
                                topLeft = Offset(left, top),
                                size = Size(phoneW, phoneH),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                style = Stroke(width = 1.8.dp.toPx())
                            )

                            if (immersiveMode.isImmersiveActive) {
                                val pad = 5.dp.toPx()
                                val len = 7.dp.toPx()
                                val bStroke = 1.8.dp.toPx()
                                drawLine(secondaryAccent, Offset(left + pad, top + pad), Offset(left + pad + len, top + pad), bStroke)
                                drawLine(secondaryAccent, Offset(left + pad, top + pad), Offset(left + pad, top + pad + len), bStroke)
                                drawLine(secondaryAccent, Offset(left + phoneW - pad, top + pad), Offset(left + phoneW - pad - len, top + pad), bStroke)
                                drawLine(secondaryAccent, Offset(left + phoneW - pad, top + pad), Offset(left + phoneW - pad, top + pad + len), bStroke)
                                drawLine(secondaryAccent, Offset(left + pad, top + phoneH - pad), Offset(left + pad + len, top + phoneH - pad), bStroke)
                                drawLine(secondaryAccent, Offset(left + pad, top + phoneH - pad), Offset(left + pad, top + phoneH - pad - len), bStroke)
                                drawLine(secondaryAccent, Offset(left + phoneW - pad, top + phoneH - pad), Offset(left + phoneW - pad - len, top + phoneH - pad), bStroke)
                                drawLine(secondaryAccent, Offset(left + phoneW - pad, top + phoneH - pad), Offset(left + phoneW - pad, top + phoneH - pad - len), bStroke)
                            }

                            if (statusBarAlpha > 0.05f) {
                                drawRoundRect(
                                    color = barColor.copy(alpha = 0.70f * statusBarAlpha),
                                    topLeft = Offset(left + 7.dp.toPx(), top + 5.dp.toPx()),
                                    size = Size(phoneW - 14.dp.toPx(), 3.dp.toPx()),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            val triY = center.y - 4.dp.toPx()
                            drawLine(
                                color = if (guardActive && rotationMode.isForcedLock) primaryAccent else barColor.copy(alpha = 0.75f),
                                start = Offset(center.x - 5.dp.toPx(), triY + 4.dp.toPx()),
                                end = Offset(center.x, triY - 2.dp.toPx()),
                                strokeWidth = 2.dp.toPx()
                            )
                            drawLine(
                                color = if (guardActive && rotationMode.isForcedLock) primaryAccent else barColor.copy(alpha = 0.75f),
                                start = Offset(center.x, triY - 2.dp.toPx()),
                                end = Offset(center.x + 5.dp.toPx(), triY + 4.dp.toPx()),
                                strokeWidth = 2.dp.toPx()
                            )

                            if (navBarAlpha > 0.05f) {
                                drawRoundRect(
                                    color = barColor.copy(alpha = 0.70f * navBarAlpha),
                                    topLeft = Offset(left + phoneW * 0.25f, top + phoneH - 7.dp.toPx()),
                                    size = Size(phoneW * 0.50f, 2.5.dp.toPx()),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Live Telemetry Readout & Capsule Reset Action
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ledColor)
                        )
                        Text(
                            text = state.activeSourceLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (guardActive || immersiveMode.isImmersiveActive) ledColor else colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = rotationMode.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPillBadge(
                            text = rotationMode.angleBadge,
                            accent = colorScheme.primary,
                            active = guardActive && rotationMode.isForcedLock
                        )
                        LiquidGlassPillBadge(
                            text = immersiveMode.shortLabel,
                            accent = colorScheme.secondary,
                            active = immersiveMode.isImmersiveActive
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Translucent Glass Pill Action Button
                    val resetRim = Brush.linearGradient(
                        colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x1EFFFFFF))
                            .border(1.dp, resetRim, CircleShape)
                            .clickable(onClick = onResetAll)
                            .testTag("reset_all_overrides_button")
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset rotation and fullscreen to default",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RESET OVERRIDES",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
