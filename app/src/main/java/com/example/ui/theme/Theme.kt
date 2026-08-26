package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = SleekPrimary,
    onPrimary = Color.White,
    primaryContainer = SleekPrimaryContainer,
    onPrimaryContainer = OnSleekPrimaryContainer,
    secondary = SleekSecondary,
    onSecondary = Color.White,
    secondaryContainer = SleekSecondaryContainer,
    onSecondaryContainer = OnSleekSecondaryContainer,
    tertiary = IncomeGreen,
    onTertiary = Color.White,
    tertiaryContainer = IncomeGreenLight,
    onTertiaryContainer = OnIncomeGreen,
    background = SleekBackgroundLight,
    onBackground = SleekTextPrimaryLight,
    surface = SleekSurfaceLight,
    onSurface = SleekTextPrimaryLight,
    surfaceVariant = SleekSurfaceVariantLight,
    onSurfaceVariant = SleekTextSecondaryLight,
    outline = SleekOutlineLight,
    error = DebtRed,
    onError = Color.White,
    errorContainer = DebtRedLight,
    onErrorContainer = OnDebtRed
)

private val DarkColorScheme = darkColorScheme(
    primary = SleekPrimaryLight,
    onPrimary = Color(0xFF003258),
    primaryContainer = SleekPrimaryDark,
    onPrimaryContainer = SleekPrimaryContainer,
    secondary = Color(0xFFBCC7DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = SleekSecondaryContainer,
    tertiary = Color(0xFF6EE7B7),
    onTertiary = Color(0xFF003824),
    tertiaryContainer = Color(0xFF005238),
    onTertiaryContainer = IncomeGreenLight,
    background = SleekBackgroundDark,
    onBackground = SleekTextPrimaryDark,
    surface = SleekSurfaceDark,
    onSurface = SleekTextPrimaryDark,
    surfaceVariant = SleekSurfaceVariantDark,
    onSurfaceVariant = SleekTextSecondaryDark,
    outline = SleekOutlineDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = DebtRedLight
)

@Composable
fun CatatHutangTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent branding colors
    content: @Composable () -> Unit,
) {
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
        typography = Typography,
        content = content
    )
}

