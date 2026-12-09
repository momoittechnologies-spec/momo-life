package com.momoit.momolife.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.momoit.momolife.core.ThemePreference

val LocalTouchMin = staticCompositionLocalOf { 48.dp }

@Composable
fun MomoLifeTheme(
    themePreference: ThemePreference = ThemePreference.LIGHT,
    comfortMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val momoColors = if (useDark) DarkMomoColors else LightMomoColors
    val touchMin: Dp = if (comfortMode) 54.dp else 48.dp

    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = momoColors.btnPrimaryBg,
            onPrimary = momoColors.btnPrimaryFg,
            secondary = momoColors.btnAiBg,
            onSecondary = momoColors.btnAiFg,
            background = momoColors.bgCanvas,
            onBackground = momoColors.textPrimary,
            surface = momoColors.bgSurface,
            onSurface = momoColors.textPrimary,
            surfaceVariant = momoColors.bgElevated,
            onSurfaceVariant = momoColors.textSecondary,
            outline = momoColors.borderStrong,
            error = momoColors.btnDangerBg,
            onError = momoColors.btnDangerFg
        )
    } else {
        lightColorScheme(
            primary = momoColors.btnPrimaryBg,
            onPrimary = momoColors.btnPrimaryFg,
            secondary = momoColors.btnAiBg,
            onSecondary = momoColors.btnAiFg,
            background = momoColors.bgCanvas,
            onBackground = momoColors.textPrimary,
            surface = momoColors.bgSurface,
            onSurface = momoColors.textPrimary,
            surfaceVariant = momoColors.bgElevated,
            onSurfaceVariant = momoColors.textSecondary,
            outline = momoColors.borderStrong,
            error = momoColors.btnDangerBg,
            onError = momoColors.btnDangerFg
        )
    }

    CompositionLocalProvider(
        LocalMomoColors provides momoColors,
        LocalTouchMin provides touchMin
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = momoTypography(comfortMode),
            content = content
        )
    }
}
