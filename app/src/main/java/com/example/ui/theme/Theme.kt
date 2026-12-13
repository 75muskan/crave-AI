package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BadmoshColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PureWhite,
    secondary = DesiVermilion,
    onSecondary = PureWhite,
    tertiary = DesiTeal,
    onTertiary = PureWhite,
    background = StoneBgTop,
    onBackground = InkBlack,
    surface = GlassCardFillStrong,
    onSurface = InkBlack,
    surfaceVariant = StoneBgMid,
    onSurfaceVariant = MutedInk,
    outline = GlassBorder
)

val BadmoshShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(36.dp),
    extraLarge = RoundedCornerShape(44.dp)
)

@Composable
fun BadmoshTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BadmoshColorScheme,
        typography = BadmoshTypography,
        shapes = BadmoshShapes,
        content = content
    )
}
