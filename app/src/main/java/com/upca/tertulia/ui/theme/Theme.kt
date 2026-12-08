package com.upca.tertulia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BurgundyPrimaryDark,
    onPrimary = BurgundyOnPrimaryDark,
    primaryContainer = BurgundyContainerDark,
    onPrimaryContainer = BurgundyOnContainerDark,
    secondary = WarmSlateContainer,
    tertiary = OchreAccent,
    background = InkDark,
    surface = InkDark
)

private val LightColorScheme = lightColorScheme(
    primary = BurgundyPrimary,
    onPrimary = BurgundyOnPrimary,
    primaryContainer = BurgundyContainer,
    onPrimaryContainer = BurgundyOnContainer,
    secondary = WarmSlate,
    secondaryContainer = WarmSlateContainer,
    tertiary = OchreAccent,
    background = ParchmentLight,
    surface = ParchmentLight
)

@Composable
fun TertuliaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
