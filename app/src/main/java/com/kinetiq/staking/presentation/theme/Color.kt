package com.kinetiq.staking.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Primary colors for Kinetiq branding
val KinetiqPurple = Color(0xFF6C3EFF)
val KinetiqPurpleLight = Color(0xFF9A6FFF)
val KinetiqPurpleDark = Color(0xFF4A25CC)

val KinetiqBlue = Color(0xFF3B82F6)
val KinetiqBlueLight = Color(0xFF60A5FA)
val KinetiqBlueDark = Color(0xFF2563EB)

// Accent colors
val Success = Color(0xFF10B981)
val Error = Color(0xFFEF4444)
val Warning = Color(0xFFF59E0B)

// Light theme
val LightColorScheme = lightColorScheme(
    primary = KinetiqPurple,
    onPrimary = Color.White,
    primaryContainer = KinetiqPurpleLight,
    onPrimaryContainer = Color(0xFF1A0033),
    
    secondary = KinetiqBlue,
    onSecondary = Color.White,
    secondaryContainer = KinetiqBlueLight,
    onSecondaryContainer = Color(0xFF001A3D),
    
    tertiary = Color(0xFF7C5800),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDEA6),
    onTertiaryContainer = Color(0xFF271900),
    
    error = Error,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF1C1B1F),
    
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0)
)

// Dark theme
val DarkColorScheme = darkColorScheme(
    primary = KinetiqPurpleLight,
    onPrimary = Color(0xFF380066),
    primaryContainer = KinetiqPurpleDark,
    onPrimaryContainer = Color(0xFFE9DDFF),
    
    secondary = KinetiqBlueLight,
    onSecondary = Color(0xFF003062),
    secondaryContainer = KinetiqBlueDark,
    onSecondaryContainer = Color(0xFFD6E3FF),
    
    tertiary = Color(0xFFFFB95A),
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = Color(0xFF5E4200),
    onTertiaryContainer = Color(0xFFFFDEA6),
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F)
)
