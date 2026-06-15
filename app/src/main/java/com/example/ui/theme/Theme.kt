package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF90CAF9), // Bright Ice Blue
    onPrimary = androidx.compose.ui.graphics.Color(0xFF0D1B2A), // Dark Navy
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF0B3C5D), // Navy Blue Container
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFEAF2F8), // White-Blue Text
    secondary = androidx.compose.ui.graphics.Color(0xFF64B5F6), // Accent Blue
    onSecondary = androidx.compose.ui.graphics.Color(0xFF0D1B2A),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFF1E293B),
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFE2E8F0),
    background = androidx.compose.ui.graphics.Color(0xFF051121), // Midnight Navy Background
    onBackground = androidx.compose.ui.graphics.Color(0xFFFFFFFF), // Crisp White Text
    surface = androidx.compose.ui.graphics.Color(0xFF091424), // Slate Navy Surface
    onSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF132238), // Blue-Grey Dark Surface Variant
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF94A3B8),
    outline = androidx.compose.ui.graphics.Color(0xFF475569),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF1E293B)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    onPrimary = SleekOnPrimary,
    primaryContainer = SleekPrimaryContainer,
    onPrimaryContainer = SleekOnPrimaryContainer,
    secondary = SleekSecondary,
    secondaryContainer = SleekSecondaryContainer,
    onSecondaryContainer = SleekOnSecondaryContainer,
    background = SleekBackground,
    onBackground = SleekOnBackground,
    surface = SleekSurface,
    onSurface = SleekOnSurface,
    surfaceVariant = SleekSurfaceVariant,
    onSurfaceVariant = SleekOnSurfaceVariant,
    outline = SleekOutline,
    outlineVariant = SleekOutlineVariant
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+ (disabled for themed consistency)
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
