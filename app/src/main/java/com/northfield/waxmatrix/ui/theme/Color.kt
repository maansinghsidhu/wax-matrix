package com.northfield.waxmatrix.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Editorial Ink — Archival Sleeve Paper (Light) & Midnight Listening Room (Dark)
val LightSurface = Color(0xFFFBF7F0)
val LightSurfaceVariant = Color(0xFFF0E8DA)
val LightSurfaceContainerHigh = Color(0xFFE6DDD0)
val LightOnSurface = Color(0xFF181411)
val LightOnSurfaceVariant = Color(0xFF4E463F)
val LightPrimary = Color(0xFFB04110)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD95D24)
val LightOnPrimaryContainer = Color(0xFF14110F)
val LightSecondary = Color(0xFF2C6E63)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD1EAE5)
val LightOnSecondaryContainer = Color(0xFF0E322C)
val LightOutline = Color(0xFF8C7F73)
val LightError = Color(0xFFA62626)
val LightOnError = Color(0xFFFFFFFF)

val DarkSurface = Color(0xFF14110F)
val DarkSurfaceVariant = Color(0xFF211C18)
val DarkSurfaceContainerHigh = Color(0xFF2C2621)
val DarkOnSurface = Color(0xFFF5EFE6)
val DarkOnSurfaceVariant = Color(0xFFC7BCB0)
val DarkPrimary = Color(0xFFF07840)
val DarkOnPrimary = Color(0xFF14110F)
val DarkPrimaryContainer = Color(0xFFD95D24)
val DarkOnPrimaryContainer = Color(0xFF14110F)
val DarkSecondary = Color(0xFF5AC2B0)
val DarkOnSecondary = Color(0xFF091E1B)
val DarkSecondaryContainer = Color(0xFF1C4740)
val DarkOnSecondaryContainer = Color(0xFFD1EAE5)
val DarkOutline = Color(0xFF63584E)
val DarkError = Color(0xFFF27979)
val DarkOnError = Color(0xFF220808)

val WaxLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
)

val WaxDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
)
