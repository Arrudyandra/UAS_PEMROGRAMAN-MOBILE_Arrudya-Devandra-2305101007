package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KostCareLightColorScheme = lightColorScheme(
  primary = SagePrimary,
  onPrimary = Color.White,
  primaryContainer = SagePrimaryContainer,
  onPrimaryContainer = SageOnPrimaryContainer,
  secondary = SageSecondary,
  onSecondary = Color.White,
  secondaryContainer = SageSecondaryContainer,
  onSecondaryContainer = SageOnSecondaryContainer,
  tertiary = SageTertiary,
  onTertiary = Color.White,
  tertiaryContainer = SageTertiaryContainer,
  onTertiaryContainer = SageOnTertiaryContainer,
  background = KostBackground,
  onBackground = KostTextPrimary,
  surface = KostSurface,
  onSurface = KostTextPrimary,
  surfaceVariant = KostSurfaceVariant,
  onSurfaceVariant = KostTextSecondary,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = Color(0xFFFAFBF9),
  surfaceContainer = Color(0xFFF3F6F2),
  surfaceContainerHigh = Color(0xFFEDF1EC),
  surfaceContainerHighest = Color(0xFFE6EBE5),
  outline = KostOutline,
  outlineVariant = KostOutlineVariant,
  error = KostError,
  onError = Color.White,
  errorContainer = KostErrorContainer,
  onErrorContainer = KostOnErrorContainer,
)

/**
 * Fixed light-only minimalist Sage Green theme as requested.
 */
@Composable
fun KostCareTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = KostCareLightColorScheme,
    typography = KostCareTypography,
    shapes = KostCareShapes,
    content = content,
  )
}
