package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DeepNavyBlack
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetallicSlate
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SubtleSteelBorder

@Composable
fun SplashScreen(
    progress: Float,
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_metallic_motion")

    // Subtle slow rotation for delicate outer concentric rings
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    // Subtle breathing glow behind the metallic shield
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shield_glow_pulse"
    )

    // Shimmer light sweep across the bottom progress bar
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_shimmer"
    )

    val matteWhite = Color(0xFFF8FAFC)
    val brightSilver = Color(0xFFE2E8F0)
    val chromeSilver = Color(0xFFCBD5E1)
    val steelMid = Color(0xFF475263)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF171C26),
                        DeepNavyBlack,
                        ObsidianBlack
                    ),
                    radius = 1100f
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Center Section: Metallic Shield + Delicate Concentric Circular Rings + DaniVpn / SECURE CONNECTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                // Delicate Concentric Metallic Rings & Ambient Silver Lighting
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension / 2f

                    // Soft metallic silver ambient glow in center
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                brightSilver.copy(alpha = 0.22f * glowPulse),
                                chromeSilver.copy(alpha = 0.08f * glowPulse),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxR * 0.88f
                        ),
                        radius = maxR * 0.88f,
                        center = center
                    )

                    // Outer delicate circular ring 1 (very fine)
                    drawCircle(
                        color = SubtleSteelBorder.copy(alpha = 0.55f),
                        radius = maxR * 0.94f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Outer delicate circular ring 2 (subtle dashed precision ring)
                    rotate(degrees = ringRotation, pivot = center) {
                        drawCircle(
                            color = SilverEdgeBorder.copy(alpha = 0.45f),
                            radius = maxR * 0.78f,
                            center = center,
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 18f), 0f)
                            )
                        )
                    }

                    // Middle delicate circular ring 3 with silver top-bottom sheen
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                brightSilver.copy(alpha = 0.55f),
                                SubtleSteelBorder.copy(alpha = 0.25f),
                                chromeSilver.copy(alpha = 0.4f)
                            )
                        ),
                        radius = maxR * 0.63f,
                        center = center,
                        style = Stroke(width = 1.4.dp.toPx())
                    )

                    // Rotating subtle silver highlight arc along the middle ring
                    rotate(degrees = ringRotation * 1.4f, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    brightSilver.copy(alpha = 0.85f),
                                    Color.Transparent
                                ),
                                center = center
                            ),
                            startAngle = 0f,
                            sweepAngle = 95f,
                            useCenter = false,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Inner ring framing the metallic shield pedestal
                    drawCircle(
                        color = chromeSilver.copy(alpha = 0.35f),
                        radius = maxR * 0.48f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // Metallic Shield Pedestal
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            ambientColor = brightSilver,
                            spotColor = matteWhite
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF5E6A7E),
                                    Color(0xFF2D3544),
                                    Color(0xFF151A23),
                                    Color(0xFF0C0F15)
                                )
                            )
                        )
                        .border(
                            width = 1.8.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    matteWhite.copy(alpha = 0.92f),
                                    chromeSilver.copy(alpha = 0.45f),
                                    steelMid.copy(alpha = 0.65f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "DaniVpn Shield",
                        tint = matteWhite,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Brand Name: DaniVpn (replacing Steel VPN)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "DaniVpn",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        letterSpacing = 2.sp
                    ),
                    color = matteWhite,
                    modifier = Modifier.testTag("splash_title_danivpn")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Subtitle: SECURE CONNECTION
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "SECURE CONNECTION",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        letterSpacing = 4.5.sp
                    ),
                    color = BrushedAluminum,
                    modifier = Modifier.testTag("splash_subtitle_secure")
                )
            }
        }

        // Bottom Section: 12-Second Motion-Graphic Progress Box with Real Background Server Sync
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("splash_progress_card"),
                shape = RoundedCornerShape(18.dp),
                color = GunmetalSurface.copy(alpha = 0.92f),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            SilverEdgeBorder.copy(alpha = 0.7f),
                            PlatinumHighlight.copy(alpha = 0.55f),
                            SilverEdgeBorder.copy(alpha = 0.7f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlatinumHighlight,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${(progress * 100).toInt().coerceIn(0, 100)}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChromeSilver,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Motion-Graphic Metallic Illuminated Progress Bar
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(CarbonBlack)
                                .border(
                                    width = 0.8.dp,
                                    color = SubtleSteelBorder,
                                    shape = RoundedCornerShape(50)
                                )
                        ) {
                            val clampedProgress = progress.coerceIn(0.02f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(clampedProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                steelMid,
                                                chromeSilver,
                                                matteWhite
                                            )
                                        )
                                    )
                            ) {
                                // Traveling silver shimmer highlight inside the progress bar
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val bandCenter = size.width * shimmerOffset
                                    val bandWidth = size.width * 0.35f
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.65f),
                                                Color.Transparent
                                            ),
                                            startX = bandCenter - bandWidth,
                                            endX = bandCenter + bandWidth
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
