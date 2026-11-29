package com.example.studmate.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.Category
import com.example.studmate.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = VioletTint,
    onPrimaryContainer = VioletPressed,
    secondary = Ink,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSunken,
    onSecondaryContainer = Ink,
    tertiary = Success,
    onTertiary = Color.White,
    tertiaryContainer = SuccessTint,
    onTertiaryContainer = Color(0xFF05603A),
    error = Danger,
    onError = Color.White,
    errorContainer = DangerTint,
    onErrorContainer = Color(0xFF912018),
    background = Canvas,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceSunken,
    onSurfaceVariant = Ink.copy(alpha = 0.64f),
    surfaceContainerLowest = Surface,
    surfaceContainerLow = Surface,
    surfaceContainer = Surface,
    surfaceContainerHigh = Surface,
    surfaceContainerHighest = SurfaceSunken,
    outline = Ink.copy(alpha = 0.14f),
    outlineVariant = Ink.copy(alpha = 0.07f),
    scrim = Color.Black.copy(alpha = 0.4f),
)

private val DarkColors = darkColorScheme(
    primary = VioletDark,
    onPrimary = Color(0xFF14104A),
    primaryContainer = VioletTintDark,
    onPrimaryContainer = Color(0xFFD6D1FF),
    secondary = InkDark,
    onSecondary = CanvasDark,
    secondaryContainer = SurfaceSunkenDark,
    onSecondaryContainer = InkDark,
    tertiary = Color(0xFF4CD6A0),
    onTertiary = Color(0xFF003824),
    tertiaryContainer = Color(0xFF113A2C),
    onTertiaryContainer = Color(0xFFA6F0D0),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5C0D08),
    errorContainer = Color(0xFF4A1612),
    onErrorContainer = Color(0xFFFFD2CC),
    background = CanvasDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceSunkenDark,
    onSurfaceVariant = InkDark.copy(alpha = 0.66f),
    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceSunkenDark,
    surfaceContainerHighest = SurfaceSunkenDark,
    outline = InkDark.copy(alpha = 0.16f),
    outlineVariant = InkDark.copy(alpha = 0.08f),
    scrim = Color.Black.copy(alpha = 0.6f),
)

private val StudMateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Extra tokens Material 3 has no slot for. */
@Immutable
data class StudMateColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val dark: Boolean,
    private val tones: Map<Category, Tone>,
) {
    fun tone(category: Category): Tone = tones.getValue(category)
}

private val LightExtra = StudMateColors(
    success = Success, successContainer = SuccessTint, warning = Warning, warningContainer = WarningTint, dark = false,
    tones = mapOf(
        Category.ACADEMIC to ToneAcademic, Category.TECH to ToneTech, Category.BUSINESS to ToneBusiness,
        Category.LANGUAGE to ToneLanguage, Category.DESIGN to ToneDesign, Category.CAREER to ToneCareer,
    ),
)

private val DarkExtra = StudMateColors(
    success = Color(0xFF4CD6A0), successContainer = Color(0xFF113A2C), warning = Color(0xFFFFB46B),
    warningContainer = Color(0xFF3D2810), dark = true,
    tones = mapOf(
        Category.ACADEMIC to ToneAcademicDark, Category.TECH to ToneTechDark, Category.BUSINESS to ToneBusinessDark,
        Category.LANGUAGE to ToneLanguageDark, Category.DESIGN to ToneDesignDark, Category.CAREER to ToneCareerDark,
    ),
)

private val LocalStudMateColors = staticCompositionLocalOf { LightExtra }

object StudMate {
    val colors: StudMateColors
        @Composable @ReadOnlyComposable get() = LocalStudMateColors.current
}

@Composable
fun StudMateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalStudMateColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudMateTypography,
            shapes = StudMateShapes,
            content = content,
        )
    }
}
