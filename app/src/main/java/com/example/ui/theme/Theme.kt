package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val TaallamLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = GoldPrimary,
    onSecondary = Color(0xFF281C00),
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = WuduSkyBlue,
    onTertiary = Color.White,
    tertiaryContainer = WuduSkyContainer,
    onTertiaryContainer = Color(0xFF052E3D),
    background = IvoryBackground,
    onBackground = OnLightText,
    surface = CreamCard,
    onSurface = OnLightText,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = OnLightMuted,
    outline = OutlineLight,
    outlineVariant = Color(0xFFE7DFD1),
    error = ErrorRose,
    onError = Color.White
)

private val TaallamDarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = Color(0xFF03281F),
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = Color(0xFFC2F5E3),
    secondary = GoldDarkPrimary,
    onSecondary = Color(0xFF332500),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = Color(0xFFFFE5A0),
    tertiary = Color(0xFF70C9E8),
    onTertiary = Color(0xFF042F40),
    tertiaryContainer = Color(0xFF0C3E52),
    onTertiaryContainer = Color(0xFFC6ECFA),
    background = NightBackground,
    onBackground = OnDarkText,
    surface = NightSurface,
    onSurface = OnDarkText,
    surfaceVariant = NightCard,
    onSurfaceVariant = OnDarkMuted,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1A3A31),
    error = Color(0xFFF08080),
    onError = Color(0xFF3B0909)
)

val TaallamShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TaallamTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) TaallamDarkColorScheme else TaallamLightColorScheme,
        typography = AppTypography,
        shapes = TaallamShapes,
        content = content
    )
}
