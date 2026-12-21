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

private val LightColorScheme = lightColorScheme(
    primary = MedicalGreen,
    onPrimary = Color.White,
    primaryContainer = MedicalGreenContainer,
    onPrimaryContainer = OnMedicalGreenContainer,
    secondary = ClinicalBlue,
    onSecondary = Color.White,
    secondaryContainer = ClinicalBlueContainer,
    onSecondaryContainer = OnClinicalBlueContainer,
    tertiary = ClinicalMintAccent,
    onTertiary = Color.White,
    tertiaryContainer = ClinicalMintContainer,
    onTertiaryContainer = OnMedicalGreenContainer,
    background = BackgroundLightGrey,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantGrey,
    onSurfaceVariant = TextSecondary,
    outline = OutlineGrey,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed
)

private val DarkColorScheme = darkColorScheme(
    primary = MedicalGreenLight,
    onPrimary = Color(0xFF04291B),
    primaryContainer = MedicalGreenDark,
    onPrimaryContainer = MedicalGreenContainer,
    secondary = ClinicalSkyBlue,
    onSecondary = Color(0xFF062536),
    secondaryContainer = Color(0xFF0B4666),
    onSecondaryContainer = ClinicalBlueContainer,
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF042F2E),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val SupplementShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SupplementTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SupplementTypography,
        shapes = SupplementShapes,
        content = content
    )
}
