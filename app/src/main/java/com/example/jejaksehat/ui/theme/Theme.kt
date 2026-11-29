package com.example.jejaksehat.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldDark,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = MintStrong,
    onSecondaryContainer = EmeraldDark,
    tertiary = Warning,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    tertiaryContainer = WarningSoft,
    onTertiaryContainer = Warning,
    background = PageBackground,
    onBackground = Ink,
    surface = PageBackground,
    onSurface = Ink,
    surfaceVariant = Mint,
    onSurfaceVariant = Muted,
    outline = Hairline,
    outlineVariant = Hairline,
    error = Danger,
    onError = androidx.compose.ui.graphics.Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = Danger,
    surfaceContainer = PageBackground,
    surfaceContainerHigh = Mint,
    surfaceContainerLow = PageBackground
)

@Composable
fun JejakSehatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Aplikasi memakai Bright Light Mode secara konsisten.
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
