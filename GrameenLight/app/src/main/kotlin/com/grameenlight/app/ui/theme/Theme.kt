package com.grameenlight.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary            = GreenPrimary,
    onPrimary          = BgDark,
    primaryContainer   = GreenContainer,
    onPrimaryContainer = GreenPrimary,
    secondary          = GreenDark,
    background         = BgDark,
    surface            = SurfaceDark,
    surfaceVariant     = SurfaceVariantDark,
    onBackground       = OnBgDark,
    onSurface          = OnBgDark,
    onSurfaceVariant   = OnBgDimDark,
    outline            = BorderDark
)

private val LightColorScheme = lightColorScheme(
    primary            = GreenPrimaryLight,
    onPrimary          = SurfaceLight,
    primaryContainer   = SurfaceVariantLight,
    onPrimaryContainer = GreenPrimaryLight,
    secondary          = GreenPrimaryLight,
    background         = BgLight,
    surface            = SurfaceLight,
    surfaceVariant     = SurfaceVariantLight,
    onBackground       = OnBgLight,
    onSurface          = OnBgLight,
    onSurfaceVariant   = OnBgDimLight,
    outline            = BorderLight
)

@Composable
fun GrameenLightTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
