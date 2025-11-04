package com.astrology.analiz

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.astrology.analiz.ui.theme.Aurora
import com.astrology.analiz.ui.theme.Midnight
import com.astrology.analiz.ui.theme.PurpleLight
import com.astrology.analiz.ui.theme.PurpleNight
import com.astrology.analiz.ui.theme.Stardust

private val DarkColors = darkColorScheme(
    primary = PurpleNight,
    onPrimary = Stardust,
    secondary = PurpleLight,
    background = Midnight,
    onBackground = Stardust,
    surface = Midnight,
    onSurface = Stardust,
    tertiary = Aurora,
)

private val LightColors = lightColorScheme(
    primary = PurpleNight,
    onPrimary = Stardust,
    secondary = PurpleLight,
    background = Stardust,
    onBackground = Midnight,
    surface = Stardust,
    onSurface = Midnight,
    tertiary = Aurora,
)

@Composable
fun AstrologyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content,
    )
}
