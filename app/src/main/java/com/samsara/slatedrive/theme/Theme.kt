package com.samsara.slatedrive.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.samsara.slatedrive.data.model.AccentColor
import com.samsara.slatedrive.data.model.ThemeMode

val RoadlineDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkNavyBackground,
    onBackground = DarkNavyOnSurface,
    surface = DarkNavySurface,
    onSurface = DarkNavyOnSurface,
    surfaceVariant = DarkNavySurfaceVariant,
    onSurfaceVariant = DarkNavyOnSurfaceVariant,
    surfaceContainerLowest = DarkNavySurfaceContainerLowest,
    surfaceContainerLow = DarkNavySurfaceContainerLow,
    surfaceContainer = DarkNavySurfaceContainer,
    surfaceContainerHigh = DarkNavySurfaceContainerHigh,
    surfaceContainerHighest = DarkNavySurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    surfaceTint = DarkPrimary
)

val RoadlineAmoledColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFE2E8F0),
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFCBD5E1),
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = Color(0xFF1E293B),
    onTertiaryContainer = Color(0xFFCBD5E1),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF08080A),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF050508),
    surfaceContainer = Color(0xFF0B0B0F),
    surfaceContainerHigh = Color(0xFF131318),
    surfaceContainerHighest = Color(0xFF1C1C23),
    outline = Color(0xFF282832),
    outlineVariant = Color(0xFF181820),
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    surfaceTint = DarkPrimary
)

val RoadlineLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightSurfaceContainerLow,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    surfaceTint = LightPrimary
)

@Composable
fun RoadlineTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useAmoledDark: Boolean = false,
    autoDarkOverride: Boolean? = null,
    accentColor: AccentColor = AccentColor.SLATE_BLUE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> autoDarkOverride ?: systemInDark
    }

    val context = LocalContext.current
    val baseScheme = when {
        isDark && useAmoledDark -> RoadlineAmoledColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> RoadlineDarkColorScheme
        else -> RoadlineLightColorScheme
    }

    val colorScheme = if (accentColor != AccentColor.SLATE_BLUE) {
        if (isDark) {
            baseScheme.copy(
                primary = Color(accentColor.primaryDark),
                primaryContainer = Color(accentColor.containerDark),
                surfaceTint = Color(accentColor.primaryDark)
            )
        } else {
            baseScheme.copy(
                primary = Color(accentColor.primaryLight),
                primaryContainer = Color(accentColor.containerLight),
                surfaceTint = Color(accentColor.primaryLight)
            )
        }
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = RoadlineShapes,
        content = content
    )
}

@Composable
fun SlateDriveTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useAmoledDark: Boolean = false,
    autoDarkOverride: Boolean? = null,
    accentColor: AccentColor = AccentColor.SLATE_BLUE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    RoadlineTheme(
        themeMode = themeMode,
        useAmoledDark = useAmoledDark,
        autoDarkOverride = autoDarkOverride,
        accentColor = accentColor,
        dynamicColor = dynamicColor,
        content = content
    )
}
