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

private val DarkColorScheme =
  darkColorScheme(
    primary = OrangeVibrant,
    secondary = DarkBrown,
    background = DarkBrown,
    surface = Color(0xFF331C0F),
    onPrimary = OffWhite,
    onSecondary = LightCream,
    onBackground = LightCream,
    onSurface = LightCream
  )

private val LightColorScheme =
  lightColorScheme(
    primary = OrangeVibrant,
    secondary = DarkBrown,
    background = LightCream,
    surface = OffWhite,
    onPrimary = OffWhite,
    onSecondary = OffWhite,
    onBackground = DarkText,
    onSurface = DarkText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to maintain cultural branding colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
