package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ConnectionStatus
import com.example.model.TrafficGraphFilter
import com.example.model.TrafficSample
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMetallicPalette
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.PlatinumHighlight
import java.util.Locale

@Composable
fun TrafficGraphCard(
    samples: List<TrafficSample>,
    connectionStatus: ConnectionStatus,
    liveDownloadKbPerSec: Int,
    liveUploadKbPerSec: Int,
    totalDownloadedKb: Long,
    totalUploadedKb: Long,
    peakDownloadKbPerSec: Int,
    activeFilter: TrafficGraphFilter,
    onFilterChange: (TrafficGraphFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetallicPalette.current
    val isConnected = connectionStatus == ConnectionStatus.CONNECTED

    val maxScaleKb = run {
        val rawMax = samples.maxOfOrNull { sample ->
            when (activeFilter) {
                TrafficGraphFilter.BOTH -> maxOf(sample.downloadKbPerSec, sample.uploadKbPerSec)
                TrafficGraphFilter.DOWNLOAD -> sample.downloadKbPerSec
                TrafficGraphFilter.UPLOAD -> sample.uploadKbPerSec
            }
        } ?: 0
        maxOf(rawMax, 250) * 1.18f
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_traffic_graph_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceGunmetal.copy(alpha = 0.94f)),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.borderSubtle,
                    palette.borderHighlight,
                    palette.borderSubtle
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Row: Title + Interactive Filter Chips (Both / Download / Upload)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.borderHighlight.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = palette.downloadAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.traffic_graph_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PlatinumHighlight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isConnected) {
                                stringResource(R.string.traffic_graph_live_subtitle)
                            } else {
                                stringResource(R.string.traffic_graph_idle_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 10.sp
                        )
                    }
                }

                // Filter segmented chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrafficGraphFilter.entries.forEach { filter ->
                        val selected = activeFilter == filter
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onFilterChange(filter) }
                                .testTag("traffic_filter_${filter.name.lowercase()}"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) palette.surfaceElevated else palette.backgroundBottom,
                            border = BorderStroke(
                                width = 0.9.dp,
                                color = if (selected) palette.primaryAccent else palette.borderSubtle
                            )
                        ) {
                            Text(
                                text = filter.labelFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PlatinumHighlight else MutedSteelText,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real-time Canvas Dual-Channel Area Graph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.backgroundTop.copy(alpha = 0.85f))
                    .border(0.9.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                if (samples.size < 2) {
                    // Subtle gridlines behind standby message
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                        for (row in 1..3) {
                            val y = size.height * (row / 4f)
                            drawLine(
                                color = palette.borderSubtle.copy(alpha = 0.45f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = dash
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.traffic_graph_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrushedAluminum,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                        val gridRows = 3
                        for (row in 0..gridRows) {
                            val y = size.height * (row.toFloat() / gridRows.toFloat())
                            drawLine(
                                color = palette.borderSubtle.copy(alpha = 0.45f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.9.dp.toPx(),
                                pathEffect = if (row == gridRows) null else dash
                            )
                        }

                        val maxPoints = 30
                        val visible = samples.takeLast(maxPoints)
                        val count = visible.size
                        val stepX = size.width / (count - 1).coerceAtLeast(1)

                        fun drawSmoothSeries(
                            values: List<Int>,
                            strokeColor: Color,
                            fillAlphaTop: Float
                        ) {
                            if (values.size < 2) return
                            val points = values.mapIndexed { idx, v ->
                                val x = idx * stepX
                                val normalized = (v.toFloat() / maxScaleKb).coerceIn(0.02f, 0.96f)
                                val y = size.height - (normalized * size.height)
                                Offset(x, y)
                            }

                            val linePath = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val curr = points[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                                }
                            }

                            val fillPath = Path().apply {
                                addPath(linePath)
                                lineTo(points.last().x, size.height)
                                lineTo(points.first().x, size.height)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        strokeColor.copy(alpha = fillAlphaTop),
                                        Color.Transparent
                                    )
                                )
                            )

                            drawPath(
                                path = linePath,
                                color = strokeColor,
                                style = Stroke(
                                    width = 2.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            // Live glowing dot on newest point
                            val head = points.last()
                            drawCircle(
                                color = strokeColor.copy(alpha = 0.35f),
                                radius = 7.dp.toPx(),
                                center = head
                            )
                            drawCircle(
                                color = PlatinumHighlight,
                                radius = 3.2.dp.toPx(),
                                center = head
                            )
                        }

                        if (activeFilter == TrafficGraphFilter.BOTH || activeFilter == TrafficGraphFilter.UPLOAD) {
                            drawSmoothSeries(
                                values = visible.map { it.uploadKbPerSec },
                                strokeColor = palette.uploadAccent,
                                fillAlphaTop = 0.22f
                            )
                        }
                        if (activeFilter == TrafficGraphFilter.BOTH || activeFilter == TrafficGraphFilter.DOWNLOAD) {
                            drawSmoothSeries(
                                values = visible.map { it.downloadKbPerSec },
                                strokeColor = palette.downloadAccent,
                                fillAlphaTop = 0.34f
                            )
                        }
                    }

                    // Top-left scale ceiling badge
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart),
                            shape = RoundedCornerShape(6.dp),
                            color = palette.surfaceCard.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = formatRateKb(maxScaleKb.toInt()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSteelText,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Telemetry Footer Row: Live DL, Live UL, Peak & Total Session Data
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrafficStatPill(
                    label = "دانلود لحظه‌ای",
                    value = formatRateKb(liveDownloadKbPerSec),
                    subValue = "کل: ${formatDataVolumeKb(totalDownloadedKb)}",
                    accentColor = palette.downloadAccent,
                    isDownload = true,
                    modifier = Modifier.weight(1f)
                )
                TrafficStatPill(
                    label = "آپلود لحظه‌ای",
                    value = formatRateKb(liveUploadKbPerSec),
                    subValue = "کل: ${formatDataVolumeKb(totalUploadedKb)}",
                    accentColor = palette.uploadAccent,
                    isDownload = false,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    modifier = Modifier.weight(0.88f),
                    shape = RoundedCornerShape(11.dp),
                    color = palette.backgroundBottom.copy(alpha = 0.85f),
                    border = BorderStroke(0.8.dp, palette.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "اوج سرعت",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formatRateKb(peakDownloadKbPerSec),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.primaryAccent,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Peak DL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSteelText,
                            fontSize = 8.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrafficStatPill(
    label: String,
    value: String,
    subValue: String,
    accentColor: Color,
    isDownload: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetallicPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = palette.backgroundBottom.copy(alpha = 0.85f),
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDownload) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrushedAluminum,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PlatinumHighlight,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteelText,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatRateKb(kbPerSec: Int): String {
    return if (kbPerSec >= 1024) {
        String.format(Locale.US, "%.1f MB/s", kbPerSec / 1024f)
    } else {
        "$kbPerSec KB/s"
    }
}

private fun formatDataVolumeKb(totalKb: Long): String {
    return when {
        totalKb >= 1024L * 1024L -> String.format(Locale.US, "%.2f GB", totalKb / (1024f * 1024f))
        totalKb >= 1024L -> String.format(Locale.US, "%.1f MB", totalKb / 1024f)
        else -> "$totalKb KB"
    }
}
