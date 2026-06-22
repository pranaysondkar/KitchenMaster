package com.example.kitchenmaster.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateDark = Color(0xFF1E2030)
val SlateMedium = Color(0xFF2B2D42)
val SlateLight = Color(0xFF8D99AE)
val SlateBackground = Color(0xFFF4F5F7)
val PaletteRed = Color(0xFFEF233C)
val PaletteOrange = Color(0xFFFFB703)
val PaletteGreen = Color(0xFF2EC4B6)

private val LightColorScheme = lightColorScheme(
    primary = SlateMedium,
    secondary = SlateLight,
    background = SlateBackground,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = SlateDark,
    onSurface = SlateDark,
    error = PaletteRed
)

private val DarkColorScheme = darkColorScheme(
    primary = SlateLight,
    secondary = SlateMedium,
    background = SlateDark,
    surface = SlateMedium,
    onPrimary = SlateDark,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = PaletteRed
)

@Composable
fun KitchenMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
