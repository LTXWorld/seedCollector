package com.seed.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F6B4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDEFE5),
    onPrimaryContainer = Color(0xFF123B2E),
    secondary = Color(0xFF486A5C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8E1),
    tertiary = Color(0xFF7B5B2E),
    background = Color(0xFFF5F7F1),
    onBackground = Color(0xFF20251F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF20251F),
    surfaceVariant = Color(0xFFE8EDE5),
    onSurfaceVariant = Color(0xFF5A635A),
    outline = Color(0xFFCBD4C9),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9D5BB),
    onPrimary = Color(0xFF123B2E),
    primaryContainer = Color(0xFF28563F),
    secondary = Color(0xFFC1D0C6),
    background = Color(0xFF111511),
    surface = Color(0xFF1A201A),
    surfaceVariant = Color(0xFF313A32),
)

private val SeedTypography = Typography(
    headlineSmall = Typography().headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private val SeedShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp),
)

@Composable
fun SeedTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SeedTypography,
        shapes = SeedShapes,
        content = content,
    )
}
