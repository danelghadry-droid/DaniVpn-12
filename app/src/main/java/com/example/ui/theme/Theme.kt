package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemePreset

@Immutable
data class MetallicPalette(
    val preset: AppThemePreset,
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val surfaceGunmetal: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val borderHighlight: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val downloadAccent: Color,
    val uploadAccent: Color,
    val orbGlow: Color,
    val swatchPreview: Color
)

fun metallicPaletteFor(preset: AppThemePreset): MetallicPalette = when (preset) {
    AppThemePreset.INDIGO_VIOLET -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFF10132B),
        backgroundMid = Color(0xFF0C0E21),
        backgroundBottom = Color(0xFF070814),
        surfaceGunmetal = Color(0xFF141833),
        surfaceCard = Color(0xFF181D3D),
        surfaceElevated = Color(0xFF222854),
        borderSubtle = Color(0xFF2E3669),
        borderHighlight = Color(0xFF6366F1),
        primaryAccent = Color(0xFF818CF8),
        secondaryAccent = Color(0xFFA5B4FC),
        downloadAccent = Color(0xFF34D399),
        uploadAccent = Color(0xFFC4B5FD),
        orbGlow = Color(0xFF818CF8),
        swatchPreview = Color(0xFF6366F1)
    )

    AppThemePreset.CLEAN_WHITE -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFFF8FAFC),
        backgroundMid = Color(0xFFF1F5F9),
        backgroundBottom = Color(0xFFE2E8F0),
        surfaceGunmetal = Color(0xFFFFFFFF),
        surfaceCard = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFEFF6FF),
        borderSubtle = Color(0xFFCBD5E1),
        borderHighlight = Color(0xFF94A3B8),
        primaryAccent = Color(0xFF2563EB),
        secondaryAccent = Color(0xFF475569),
        downloadAccent = Color(0xFF059669),
        uploadAccent = Color(0xFF4F46E5),
        orbGlow = Color(0xFF3B82F6),
        swatchPreview = Color(0xFFFFFFFF)
    )

    AppThemePreset.STEEL_CHROME -> MetallicPalette(
        preset = preset,
        backgroundTop = ObsidianBlack,
        backgroundMid = DeepNavyBlack,
        backgroundBottom = CarbonBlack,
        surfaceGunmetal = GunmetalSurface,
        surfaceCard = SteelCardSurface,
        surfaceElevated = BrushedSteelElevated,
        borderSubtle = SubtleSteelBorder,
        borderHighlight = SilverEdgeBorder,
        primaryAccent = ChromeSilver,
        secondaryAccent = BrushedAluminum,
        downloadAccent = EmeraldSteel,
        uploadAccent = ChromeSilver,
        orbGlow = Color(0xFFE2E8F0),
        swatchPreview = Color(0xFFD6DCE5)
    )

    AppThemePreset.TITANIUM_EMERALD -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFF050A08),
        backgroundMid = Color(0xFF09120E),
        backgroundBottom = Color(0xFF0E1A15),
        surfaceGunmetal = Color(0xFF121E19),
        surfaceCard = Color(0xFF172620),
        surfaceElevated = Color(0xFF20352D),
        borderSubtle = Color(0xFF2B463B),
        borderHighlight = Color(0xFF4A7865),
        primaryAccent = Color(0xFF6EE7B7),
        secondaryAccent = Color(0xFFA7F3D0),
        downloadAccent = Color(0xFF34D399),
        uploadAccent = Color(0xFFA7F3D0),
        orbGlow = Color(0xFF6EE7B7),
        swatchPreview = Color(0xFF34D399)
    )

    AppThemePreset.MIDNIGHT_COBALT -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFF050811),
        backgroundMid = Color(0xFF0A1020),
        backgroundBottom = Color(0xFF10182C),
        surfaceGunmetal = Color(0xFF131C30),
        surfaceCard = Color(0xFF18233B),
        surfaceElevated = Color(0xFF22314F),
        borderSubtle = Color(0xFF2F4269),
        borderHighlight = Color(0xFF5372A8),
        primaryAccent = Color(0xFF7DD3FC),
        secondaryAccent = Color(0xFFBAE6FD),
        downloadAccent = Color(0xFF38BDF8),
        uploadAccent = Color(0xFFCBD5E1),
        orbGlow = Color(0xFF7DD3FC),
        swatchPreview = Color(0xFF38BDF8)
    )

    AppThemePreset.OBSIDIAN_GOLD -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFF0A0806),
        backgroundMid = Color(0xFF120F0B),
        backgroundBottom = Color(0xFF1A1510),
        surfaceGunmetal = Color(0xFF1D1812),
        surfaceCard = Color(0xFF251F17),
        surfaceElevated = Color(0xFF342B20),
        borderSubtle = Color(0xFF473B2B),
        borderHighlight = Color(0xFF8C734B),
        primaryAccent = Color(0xFFFCD34D),
        secondaryAccent = Color(0xFFFDE68A),
        downloadAccent = Color(0xFFF59E0B),
        uploadAccent = Color(0xFFFDE68A),
        orbGlow = Color(0xFFFCD34D),
        swatchPreview = Color(0xFFF59E0B)
    )

    AppThemePreset.CRIMSON_CARBON -> MetallicPalette(
        preset = preset,
        backgroundTop = Color(0xFF0B0608),
        backgroundMid = Color(0xFF140C10),
        backgroundBottom = Color(0xFF1D1116),
        surfaceGunmetal = Color(0xFF201318),
        surfaceCard = Color(0xFF28181F),
        surfaceElevated = Color(0xFF38222B),
        borderSubtle = Color(0xFF4D2E3B),
        borderHighlight = Color(0xFF8E4F65),
        primaryAccent = Color(0xFFFDA4AF),
        secondaryAccent = Color(0xFFFECDD3),
        downloadAccent = Color(0xFFFB7185),
        uploadAccent = Color(0xFFE2E8F0),
        orbGlow = Color(0xFFFDA4AF),
        swatchPreview = Color(0xFFFB7185)
    )
}

val LocalMetallicPalette = staticCompositionLocalOf {
    metallicPaletteFor(AppThemePreset.INDIGO_VIOLET)
}

@Composable
fun DaniVpnTheme(
    themePreset: AppThemePreset = AppThemePreset.INDIGO_VIOLET,
    content: @Composable () -> Unit
) {
    val palette = metallicPaletteFor(themePreset)
    val isLightPreset = themePreset == AppThemePreset.CLEAN_WHITE

    val colorScheme = if (isLightPreset) {
        lightColorScheme(
            primary = palette.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = palette.surfaceElevated,
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = palette.secondaryAccent,
            onSecondary = Color.White,
            secondaryContainer = palette.surfaceGunmetal,
            onSecondaryContainer = Color(0xFF0F172A),
            tertiary = palette.downloadAccent,
            onTertiary = Color.White,
            background = palette.backgroundTop,
            onBackground = Color(0xFF0F172A),
            surface = palette.backgroundMid,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = Color(0xFF334155),
            outline = palette.borderHighlight,
            outlineVariant = palette.borderSubtle
        )
    } else {
        darkColorScheme(
            primary = palette.primaryAccent,
            onPrimary = palette.backgroundTop,
            primaryContainer = palette.surfaceElevated,
            onPrimaryContainer = PlatinumHighlight,
            secondary = palette.secondaryAccent,
            onSecondary = palette.backgroundTop,
            secondaryContainer = palette.surfaceGunmetal,
            onSecondaryContainer = palette.primaryAccent,
            tertiary = palette.downloadAccent,
            onTertiary = palette.backgroundTop,
            background = palette.backgroundTop,
            onBackground = PlatinumHighlight,
            surface = palette.backgroundMid,
            onSurface = PlatinumHighlight,
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = BrushedAluminum,
            outline = palette.borderHighlight,
            outlineVariant = palette.borderSubtle
        )
    }

    CompositionLocalProvider(LocalMetallicPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    DaniVpnTheme(content = content)
}
