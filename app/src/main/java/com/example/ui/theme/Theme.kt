package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF232630)

private val UltronDarkColorScheme = darkColorScheme(
    primary = LaserCrimson,
    onPrimary = TitaniumWhite,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = CrimsonSoft,
    secondary = MoltenEmber,
    onSecondary = ObsidianBlack,
    secondaryContainer = EmberGlow,
    onSecondaryContainer = MoltenEmber,
    tertiary = CyberCyan,
    onTertiary = ObsidianBlack,
    tertiaryContainer = CyanDim,
    onTertiaryContainer = CyberCyan,
    background = ObsidianBlack,
    onBackground = TitaniumWhite,
    surface = CarbonGlass,
    onSurface = TitaniumWhite,
    surfaceVariant = Gunmetal,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CarbonGlass,
    surfaceContainer = CarbonGlassElevated,
    surfaceContainerHigh = Gunmetal,
    surfaceContainerHighest = GunmetalHighlight,
    outline = CrimsonBorder,
    outlineVariant = ColorOutlineSubtle,
    error = ScarletAlert,
    onError = TitaniumWhite,
    errorContainer = CrimsonDeep,
    onErrorContainer = TitaniumWhite
)

val UltronShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun UltronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltronDarkColorScheme,
        typography = UltronTypography,
        shapes = UltronShapes,
        content = content
    )
}
