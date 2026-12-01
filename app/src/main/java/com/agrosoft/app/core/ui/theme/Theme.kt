package com.agrosoft.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// El diseño solo define modo claro. No se usan colores dinámicos
// porque reemplazarían los colores de Agrosoft en Android 12+.
private val AgrosoftColorScheme = lightColorScheme(
    primary = Green600,
    onPrimary = White,
    background = Slate50,
    onBackground = Slate800,
    surface = White,
    onSurface = Slate800,
    onSurfaceVariant = Slate500,
    outline = Slate400,
    outlineVariant = Slate200,
    error = Red700,
    errorContainer = Red50,
)

@Composable
fun AgrosoftTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AgrosoftColorScheme,
        typography = AgrosoftTypography,
        content = content
    )
}
