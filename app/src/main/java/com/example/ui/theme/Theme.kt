package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Color_OnGold = Color(0xFF78350F)

private val JeeLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = CobaltSecondary,
    onSecondary = SurfaceWhite,
    secondaryContainer = CobaltSoft,
    onSecondaryContainer = NavyPrimary,
    tertiary = GoldAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = Color_OnGold,
    background = PaperBackground,
    onBackground = SlateText,
    surface = SurfaceWhite,
    onSurface = SlateText,
    surfaceVariant = SurfaceTint,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    error = StatusNotAnswered,
    onError = SurfaceWhite,
    errorContainer = StatusNotAnsweredBg,
    onErrorContainer = StatusNotAnswered
)

private val JeeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun JeeMocksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JeeLightColorScheme,
        typography = AppTypography,
        shapes = JeeShapes,
        content = content
    )
}
