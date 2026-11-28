package com.gugugaga.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.ThemeMode

@Immutable
data class VitalDataColors(
    val heart: Color,
    val water: Color,
    val sleep: Color,
    val steps: Color,
    val positive: Color,
    val gold: Color,
    val glassBorder: Color,
    val isDark: Boolean
)

private val LightDataColors = VitalDataColors(
    heart = DataHeartLight,
    water = DataWaterLight,
    sleep = DataSleepLight,
    steps = DataStepsLight,
    positive = DataPositiveLight,
    gold = AmberAccentLight,
    glassBorder = GlassBorderLight,
    isDark = false
)

private val DarkDataColors = VitalDataColors(
    heart = DataHeartDark,
    water = DataWaterDark,
    sleep = DataSleepDark,
    steps = DataStepsDark,
    positive = DataPositiveDark,
    gold = AmberAccentDark,
    glassBorder = GlassBorderDark,
    isDark = true
)

val LocalDataColors = staticCompositionLocalOf { LightDataColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = EmeraldTintLight,
    onPrimaryContainer = Color(0xFF0A4D34),
    secondary = AmberAccentLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF2DD),
    onSecondaryContainer = Color(0xFF5C3400),
    tertiary = DataSleepLight,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = InkPrimaryLight,
    surface = SurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceSubtleLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = HairlineLight,
    outlineVariant = HairlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = Color(0xFF04210F),
    primaryContainer = EmeraldTintDark,
    onPrimaryContainer = Color(0xFFA7F3C5),
    secondary = AmberAccentDark,
    onSecondary = Color(0xFF2B1700),
    secondaryContainer = Color(0xFF33240D),
    onSecondaryContainer = Color(0xFFFFDDA8),
    tertiary = DataSleepDark,
    onTertiary = Color.White,
    background = BackgroundDark,
    onBackground = InkPrimaryDark,
    surface = SurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SurfaceSubtleDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = HairlineDark,
    outlineVariant = HairlineDark
)

@Composable
fun GugugagaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.VI,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val strings = if (language == AppLanguage.VI) VietnameseStrings else EnglishStrings
    val dataColors = if (darkTheme) DarkDataColors else LightDataColors

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalDataColors provides dataColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = GugugagaTypography,
            content = content
        )
    }
}
