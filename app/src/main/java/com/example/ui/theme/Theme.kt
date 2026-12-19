package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MangaLightColorScheme = lightColorScheme(
    primary = VermilionRed,
    onPrimary = Color.White,
    primaryContainer = VermilionContainer,
    onPrimaryContainer = Color(0xFF541008),
    secondary = IndigoInk,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = Color(0xFF141D3D),
    tertiary = DraftingBlue,
    onTertiary = Color.White,
    tertiaryContainer = DraftingBlueContainer,
    onTertiaryContainer = Color(0xFF0B276B),
    background = WashiCream,
    onBackground = SumiInk,
    surface = WashiCard,
    onSurface = SumiInk,
    surfaceVariant = WashiSurface,
    onSurfaceVariant = SumiMuted,
    outline = WashiBorder,
    outlineVariant = SumiInk,
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val MangaDarkColorScheme = darkColorScheme(
    primary = VermilionGlow,
    onPrimary = Color(0xFF280603),
    primaryContainer = VermilionContainerDark,
    onPrimaryContainer = Color(0xFFFFD8D3),
    secondary = IndigoSoft,
    onSecondary = Color(0xFF111A36),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = Color(0xFFDCE4FF),
    tertiary = DraftingBlueSoft,
    onTertiary = Color(0xFF0A1F4D),
    tertiaryContainer = DraftingBlueContainerDark,
    onTertiaryContainer = Color(0xFFD6E4FF),
    background = DarkCanvas,
    onBackground = WashiCream,
    surface = DarkSurface,
    onSurface = WashiCream,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = Color(0xFFB5B0C4),
    outline = DarkBorder,
    outlineVariant = Color(0xFF4C475E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

val MangaShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun MangaSenseiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MangaDarkColorScheme else MangaLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MangaTypography,
            shapes = MangaShapes,
            content = content,
        )
    }
}
