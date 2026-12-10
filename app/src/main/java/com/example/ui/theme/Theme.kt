package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SovereignLightColorScheme =
  lightColorScheme(
    primary = AshokaCobalt,
    onPrimary = Color.White,
    primaryContainer = SoftCobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = SovereignSaffron,
    onSecondary = Color.White,
    secondaryContainer = SoftSaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = ParliamentEmerald,
    onTertiary = Color.White,
    tertiaryContainer = SoftEmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = SandstoneIvory,
    onBackground = InkPrimary,
    surface = CrispPaper,
    onSurface = InkPrimary,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CrispPaper,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = Color(0xFFE6DEC9),
    outline = OutlineStone,
    outlineVariant = Color(0xFFE2DAC8),
    error = CrisisCrimson,
    onError = Color.White,
    errorContainer = SoftCrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
  )

private val SovereignDarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF7FA6FF),
    onPrimary = Color(0xFF071B4B),
    primaryContainer = Color(0xFF1A316B),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFFF9B5E),
    onSecondary = Color(0xFF471A00),
    secondaryContainer = Color(0xFF5D2706),
    onSecondaryContainer = Color(0xFFFFDFCA),
    tertiary = Color(0xFF66D19E),
    onTertiary = Color(0xFF003820),
    tertiaryContainer = Color(0xFF0E4D30),
    onTertiaryContainer = Color(0xFFC3F6DA),
    background = ConstitutionalNavy,
    onBackground = Color(0xFFF3EFE6),
    surface = DeepSlateNavy,
    onSurface = Color(0xFFF3EFE6),
    surfaceVariant = Color(0xFF1C2E52),
    onSurfaceVariant = Color(0xFFB5C0D4),
    surfaceContainerLowest = Color(0xFF081020),
    surfaceContainerLow = Color(0xFF101C36),
    surfaceContainer = Color(0xFF162749),
    surfaceContainerHigh = Color(0xFF1F335C),
    outline = OutlineDark,
    outlineVariant = Color(0xFF22314F),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F0E08),
    errorContainer = Color(0xFF7D1912),
    onErrorContainer = Color(0xFFFFDAD6),
  )

val SovereignShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun PowerParliamentTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SovereignDarkColorScheme else SovereignLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = SovereignShapes,
    content = content,
  )
}
