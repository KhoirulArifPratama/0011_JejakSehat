package com.example.jejaksehat.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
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
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = Ink,
    surfaceVariant = Mint,
    onSurfaceVariant = Muted,
    outline = Hairline,
    outlineVariant = SurfaceSoft,
    error = Danger,
    onError = androidx.compose.ui.graphics.Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = Danger,
    surfaceTint = Emerald,
    surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
    surfaceContainerLow = androidx.compose.ui.graphics.Color.White,
    surfaceContainer = PageBackground,
    surfaceContainerHigh = Mint,
    surfaceContainerHighest = MintStrong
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
