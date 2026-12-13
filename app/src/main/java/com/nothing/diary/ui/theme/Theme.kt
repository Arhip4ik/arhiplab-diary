package com.nothing.diary.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nothing.diary.data.local.AppThemeMode

@Composable
fun NothingDiaryTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 250)
    val black = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.Black else NothingLightColors.Background,
        animationSpec = animSpec,
        label = "ThemeBlack"
    ).value
    val surface = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.Surface else NothingLightColors.Surface,
        animationSpec = animSpec,
        label = "ThemeSurface"
    ).value
    val surfaceElevated = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.SurfaceElevated else NothingLightColors.SurfaceElevated,
        animationSpec = animSpec,
        label = "ThemeSurfaceElevated"
    ).value
    val white = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.White else NothingLightColors.Ink,
        animationSpec = animSpec,
        label = "ThemeWhite"
    ).value
    val offWhite = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.OffWhite else NothingLightColors.OffInk,
        animationSpec = animSpec,
        label = "ThemeOffWhite"
    ).value
    val muted = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.Muted else NothingLightColors.Muted,
        animationSpec = animSpec,
        label = "ThemeMuted"
    ).value
    val border = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.Border else NothingLightColors.Border,
        animationSpec = animSpec,
        label = "ThemeBorder"
    ).value
    val dotInactive = animateColorAsState(
        targetValue = if (isDark) NothingDarkColors.DotInactive else NothingLightColors.DotInactive,
        animationSpec = animSpec,
        label = "ThemeDotInactive"
    ).value

    NothingPalette.black = black
    NothingPalette.surface = surface
    NothingPalette.surfaceElevated = surfaceElevated
    NothingPalette.white = white
    NothingPalette.offWhite = offWhite
    NothingPalette.muted = muted
    NothingPalette.border = border
    NothingPalette.dotInactive = dotInactive

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = white,
            onPrimary = black,
            secondary = offWhite,
            onSecondary = black,
            tertiary = NothingRed,
            onTertiary = NothingDarkColors.White,
            background = black,
            onBackground = white,
            surface = surface,
            onSurface = white,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = muted,
            outline = border
        )
    } else {
        lightColorScheme(
            primary = white,
            onPrimary = black,
            secondary = offWhite,
            onSecondary = black,
            tertiary = NothingRed,
            onTertiary = NothingDarkColors.White,
            background = black,
            onBackground = white,
            surface = surface,
            onSurface = white,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = muted,
            outline = border
        )
    }

    val typography = Typography(
        headlineLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 2.sp,
            color = white
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 1.5.sp,
            color = white
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = white
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = offWhite
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            color = muted
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
