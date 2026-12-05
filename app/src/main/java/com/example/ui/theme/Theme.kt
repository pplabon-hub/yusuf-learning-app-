package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class EditorialExtendedColors(
    val isDark: Boolean,
    val surfaceSoft: Color,
    val surfaceCard: Color,
    val surfaceStrong: Color,
    val darkShowcase: Color,
    val darkShowcaseElevated: Color,
    val onDarkShowcase: Color,
    val onDarkShowcaseMuted: Color,
    val hairline: Color,
    val mutedText: Color,
    val accentTeal: Color,
    val accentAmber: Color,
    val success: Color,
    val pastelBlush: Color,
    val pastelMint: Color,
    val pastelSky: Color,
    val pastelButter: Color,
    val pastelLavender: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val plasmaPink: Color = PlasmaPink,
    val plasmaCyan: Color = PlasmaCyan,
    val plasmaViolet: Color = PlasmaViolet,
    val plasmaGold: Color = PlasmaGold,
    val plasmaMint: Color = PlasmaMint
)

private val LightExtendedColors = EditorialExtendedColors(
    isDark = false,
    surfaceSoft = CreamSurfaceSoft,
    surfaceCard = CreamSurfaceCard,
    surfaceStrong = CreamSurfaceStrong,
    darkShowcase = Color(0xFF1A103D),
    darkShowcaseElevated = Color(0xFF2B1C5C),
    onDarkShowcase = OnDarkCream,
    onDarkShowcaseMuted = OnDarkSoft,
    hairline = HairlineWarm,
    mutedText = MutedInk,
    accentTeal = AccentTeal,
    accentAmber = AccentAmber,
    success = SuccessGreen,
    pastelBlush = PastelBlush,
    pastelMint = PastelMint,
    pastelSky = PastelSky,
    pastelButter = PastelButter,
    pastelLavender = PastelLavender,
    glassSurface = Color(0xD9FFFFFF),
    glassBorder = Color(0xAAFF7EB3)
)

private val DarkExtendedColors = EditorialExtendedColors(
    isDark = true,
    surfaceSoft = DarkSurfaceSoft,
    surfaceCard = DarkSurfaceElevated,
    surfaceStrong = DarkSurfaceCard,
    darkShowcase = Color(0xFF130B2E),
    darkShowcaseElevated = Color(0xFF261854),
    onDarkShowcase = OnDarkCream,
    onDarkShowcaseMuted = OnDarkSoft,
    hairline = DarkHairline,
    mutedText = OnDarkSoft,
    accentTeal = SpideyCyberCyan,
    accentAmber = PlasmaGold,
    success = PlasmaMint,
    pastelBlush = Color(0xDD4D1B3D),
    pastelMint = Color(0xDD113E3B),
    pastelSky = Color(0xDD133554),
    pastelButter = Color(0xDD4A3510),
    pastelLavender = Color(0xDD351E5E),
    glassSurface = Color(0xCC211645),
    glassBorder = Color(0x9900F5D4)
)

val LocalEditorialColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PastelBlush,
    onPrimaryContainer = CoralActive,
    secondary = PlasmaViolet,
    onSecondary = OnPrimaryWhite,
    secondaryContainer = PastelLavender,
    onSecondaryContainer = WarmInk,
    tertiary = PlasmaCyan,
    onTertiary = WarmInk,
    tertiaryContainer = PastelSky,
    onTertiaryContainer = WarmInk,
    background = CreamCanvas,
    onBackground = WarmInk,
    surface = CreamCanvas,
    onSurface = WarmInk,
    surfaceVariant = CreamSurfaceCard,
    onSurfaceVariant = BodyInk,
    outline = HairlineWarm,
    outlineVariant = HairlineSoft,
    error = ErrorCrimson,
    onError = OnPrimaryWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = PlasmaPink,
    onPrimary = OnPrimaryWhite,
    primaryContainer = Color(0xFF591437),
    onPrimaryContainer = PastelBlush,
    secondary = SpideyCyberCyan,
    onSecondary = DarkCanvas,
    secondaryContainer = Color(0xFF0E3E3B),
    onSecondaryContainer = PastelMint,
    tertiary = PlasmaGold,
    onTertiary = DarkCanvas,
    tertiaryContainer = Color(0xFF4F3809),
    onTertiaryContainer = PastelButter,
    background = DarkCanvas,
    onBackground = OnDarkCream,
    surface = DarkCanvas,
    onSurface = OnDarkCream,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = OnDarkSoft,
    outline = DarkHairline,
    outlineVariant = Color(0xFF3A2B6B),
    error = ErrorCrimson,
    onError = OnPrimaryWhite
)

val EditorialShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun YusufLearnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalEditorialColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = EditorialShapes,
            content = content
        )
    }
}
