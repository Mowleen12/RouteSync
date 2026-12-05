package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RouteSyncLightColorScheme = lightColorScheme(
    primary = Graphite,
    onPrimary = PureWhite,
    primaryContainer = ElectricLime,
    onPrimaryContainer = Graphite,
    secondary = SurfaceDarkElevated,
    onSecondary = WarmIvory,
    secondaryContainer = LightSage,
    onSecondaryContainer = OnSurfaceMuted,
    tertiary = Coral,
    onTertiary = Graphite,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = CoralText,
    background = WarmIvory,
    onBackground = Graphite,
    surface = WarmIvory,
    onSurface = Graphite,
    surfaceVariant = LightSage,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = LightSage,
    outline = BorderGrey,
    outlineVariant = BorderGrey,
    error = Coral,
    onError = Graphite,
    errorContainer = CoralSoft,
    onErrorContainer = CoralText,
)

val RouteSyncShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Composable
fun RouteSyncTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RouteSyncLightColorScheme,
        typography = RouteSyncTypography,
        shapes = RouteSyncShapes,
        content = content,
    )
}
