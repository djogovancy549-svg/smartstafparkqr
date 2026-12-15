package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ParkQrDarkColorScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = DeepSlate950,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanContainerLight,
    secondary = EmeraldSuccess,
    onSecondary = DeepSlate950,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = EmeraldContainerLight,
    tertiary = IndigoSoft,
    onTertiary = DeepSlate950,
    background = DeepSlate950,
    onBackground = Color.White,
    surface = DeepSlate900,
    onSurface = Color.White,
    surfaceVariant = DeepSlate800,
    onSurfaceVariant = Slate300,
    outline = Slate700,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseContainerDark,
    onErrorContainer = RoseContainerLight
)

private val ParkQrLightColorScheme = lightColorScheme(
    primary = CyanPrimary,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = CyanContainerDark,
    secondary = EmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = EmeraldContainerDark,
    tertiary = IndigoAccent,
    onTertiary = Color.White,
    background = Slate100,
    onBackground = DeepSlate900,
    surface = Color.White,
    onSurface = DeepSlate900,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate500,
    outline = Slate300,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseContainerLight,
    onErrorContainer = RoseContainerDark
)

val ParkQrShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ParkQrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ParkQrDarkColorScheme else ParkQrLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ParkQrTypography,
        shapes = ParkQrShapes,
        content = content
    )
}
