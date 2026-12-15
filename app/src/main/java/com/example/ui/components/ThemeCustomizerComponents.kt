package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemePreset
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.LocalMetallicPalette
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.metallicPaletteFor
import kotlin.math.roundToInt

/**
 * Interactive Metallic Theme Customizer card — lets users switch live between 5 metallic dark presets
 * with instant visual preview swatches.
 */
@Composable
fun ThemeCustomizerCard(
    selectedPreset: AppThemePreset,
    onSelectPreset: (AppThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetallicPalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_customizer_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
        border = BorderStroke(1.dp, palette.borderHighlight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.borderHighlight.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.theme_customizer_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PlatinumHighlight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedPreset.subtitleFa,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrushedAluminum,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.backgroundTop,
                    border = BorderStroke(0.9.dp, palette.primaryAccent.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = selectedPreset.titleFa,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primaryAccent,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemePreset.entries.forEach { preset ->
                    val presetPalette = metallicPaletteFor(preset)
                    val isSelected = preset == selectedPreset

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("theme_preset_${preset.name.lowercase()}"),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) palette.surfaceElevated else palette.backgroundBottom.copy(alpha = 0.85f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) presetPalette.primaryAccent else palette.borderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Metallic dual-tone swatch orb
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                presetPalette.swatchPreview,
                                                presetPalette.surfaceElevated,
                                                presetPalette.backgroundTop
                                            )
                                        )
                                    )
                                    .border(1.5.dp, presetPalette.primaryAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = presetPalette.backgroundTop,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = preset.titleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PlatinumHighlight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• ${preset.titleEn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MutedSteelText,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = preset.subtitleFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrushedAluminum,
                                    fontSize = 11.sp
                                )
                            }

                            // Accent color dot preview
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(presetPalette.downloadAccent)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Sound Effects configuration card with toggle, volume slider, and instant sound preview button.
 */
@Composable
fun SoundEffectsCard(
    soundEnabled: Boolean,
    soundVolume: Float,
    onToggleSound: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTestSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetallicPalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sound_effects_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surfaceCard),
        border = BorderStroke(
            width = 1.dp,
            color = if (soundEnabled) palette.borderHighlight else palette.borderSubtle
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleSound(!soundEnabled) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.borderHighlight.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = null,
                        tint = if (soundEnabled) palette.primaryAccent else MutedSteelText,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sound_effects_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatinumHighlight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.sound_effects_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrushedAluminum,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.backgroundTop,
                        checkedTrackColor = palette.primaryAccent,
                        checkedBorderColor = PlatinumHighlight,
                        uncheckedThumbColor = BrushedAluminum,
                        uncheckedTrackColor = palette.backgroundTop,
                        uncheckedBorderColor = palette.borderHighlight
                    ),
                    modifier = Modifier.testTag("sound_effects_toggle")
                )
            }

            if (soundEnabled) {
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.backgroundBottom.copy(alpha = 0.85f),
                    border = BorderStroke(0.8.dp, palette.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "شدت صدای افکت‌ها",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrushedAluminum,
                                fontSize = 11.sp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "${(soundVolume * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Slider(
                            value = soundVolume,
                            onValueChange = onVolumeChange,
                            valueRange = 0.15f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = PlatinumHighlight,
                                activeTrackColor = palette.primaryAccent,
                                inactiveTrackColor = palette.borderSubtle
                            ),
                            modifier = Modifier.testTag("sound_volume_slider")
                        )

                        Button(
                            onClick = onTestSound,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.surfaceElevated,
                                contentColor = PlatinumHighlight
                            ),
                            border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("test_sound_effect_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "پخش تست افکت صوتی اتصال",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact Quick Customization Strip on HomeScreen giving 1-tap access to Theme Customizer
 * and instant Sound Effects mute/unmute toggle.
 */
@Composable
fun QuickThemeAndSoundStrip(
    selectedPreset: AppThemePreset,
    soundEnabled: Boolean,
    onOpenThemeCustomizer: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetallicPalette.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1.15f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenThemeCustomizer)
                .testTag("home_theme_customizer_chip"),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceGunmetal.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, palette.borderHighlight.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(palette.swatchPreview, palette.surfaceElevated)
                            )
                        )
                        .border(1.dp, palette.primaryAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = palette.backgroundTop,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "شخصی‌ساز تم",
                        style = MaterialTheme.typography.labelLarge,
                        color = PlatinumHighlight,
                        fontSize = 12.sp
                    )
                    Text(
                        text = selectedPreset.titleFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.primaryAccent,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(0.95f)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onToggleSound(!soundEnabled) }
                .testTag("home_sound_toggle_chip"),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceGunmetal.copy(alpha = 0.92f),
            border = BorderStroke(
                1.dp,
                if (soundEnabled) palette.primaryAccent.copy(alpha = 0.65f) else palette.borderSubtle
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.borderHighlight.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = null,
                        tint = if (soundEnabled) palette.primaryAccent else MutedSteelText,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "افکت صوتی",
                        style = MaterialTheme.typography.labelLarge,
                        color = PlatinumHighlight,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (soundEnabled) "فعال" else "بی‌صدا",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (soundEnabled) palette.downloadAccent else MutedSteelText,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

/**
 * Quick Modal Bottom Sheet for Theme Customizer & Sound Effects right from HomeScreen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCustomizationSheet(
    selectedPreset: AppThemePreset,
    soundEnabled: Boolean,
    soundVolume: Float,
    onSelectPreset: (AppThemePreset) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTestSound: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalMetallicPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.backgroundMid,
        contentColor = PlatinumHighlight,
        scrimColor = palette.backgroundTop.copy(alpha = 0.84f)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp)
                    .testTag("theme_customizer_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "شخصی‌سازی تم و افکت‌های صوتی",
                        style = MaterialTheme.typography.titleLarge,
                        color = PlatinumHighlight
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_theme_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.dialog_close_button),
                            tint = BrushedAluminum
                        )
                    }
                }

                ThemeCustomizerCard(
                    selectedPreset = selectedPreset,
                    onSelectPreset = onSelectPreset
                )

                SoundEffectsCard(
                    soundEnabled = soundEnabled,
                    soundVolume = soundVolume,
                    onToggleSound = onToggleSound,
                    onVolumeChange = onVolumeChange,
                    onTestSound = onTestSound
                )
            }
        }
    }
}
