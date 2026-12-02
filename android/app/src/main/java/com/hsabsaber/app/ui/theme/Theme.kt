package com.hsabsaber.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF1E3A5F)
val Blue = Color(0xFF2B7DE9)
val Green = Color(0xFF1A8F3C)
val Red = Color(0xFFC62828)
val Amber = Color(0xFFF9A825)
val BgGray = Color(0xFFF0F4F8)

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    secondary = Green,
    onSecondary = Color.White,
    background = BgGray,
    onBackground = Color(0xFF222222),
    surface = Color.White,
    onSurface = Color(0xFF222222),
    error = Red,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Blue,
    secondary = Green,
    error = Red
)

@Composable
fun HsabsaberTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}
