package com.koreandictionary.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.koreandictionary.app.data.preferences.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = CrimsonLight,
    onPrimary = OnCrimsonLight,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = OnCrimsonContainerLight,
    secondary = TaegeukBlueLight,
    onSecondary = OnTaegeukBlueLight,
    secondaryContainer = TaegeukBlueContainerLight,
    onSecondaryContainer = OnTaegeukBlueContainerLight,
    tertiary = WarmGoldLight,
    onTertiary = OnWarmGoldLight,
    tertiaryContainer = WarmGoldContainerLight,
    onTertiaryContainer = OnWarmGoldContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonDark,
    onPrimary = OnCrimsonDark,
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = OnCrimsonContainerDark,
    secondary = TaegeukBlueDark,
    onSecondary = OnTaegeukBlueDark,
    secondaryContainer = TaegeukBlueContainerDark,
    onSecondaryContainer = OnTaegeukBlueContainerDark,
    tertiary = WarmGoldDark,
    onTertiary = OnWarmGoldDark,
    tertiaryContainer = WarmGoldContainerDark,
    onTertiaryContainer = OnWarmGoldContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
)

@Composable
fun KoreanDictionaryTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content,
    )
}
