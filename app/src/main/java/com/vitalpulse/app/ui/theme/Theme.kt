package com.vitalpulse.app.ui.theme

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
import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.ThemeMode

@Immutable
data class VitalDataColors(
    val heart: Color,
    val water: Color,
    val sleep: Color,
    val steps: Color,
    val positive: Color
)

private val LightDataColors = VitalDataColors(
    heart = DataHeartLight,
    water = DataWaterLight,
    sleep = DataSleepLight,
    steps = DataStepsLight,
    positive = DataPositiveLight
)

private val DarkDataColors = VitalDataColors(
    heart = DataHeartDark,
    water = DataWaterDark,
    sleep = DataSleepDark,
    steps = DataStepsDark,
    positive = DataPositiveDark
)

val LocalDataColors = staticCompositionLocalOf { LightDataColors }

private val LightColorScheme = lightColorScheme(
    primary = SagePrimaryLight,
    onPrimary = Color.White,
    primaryContainer = SageTintLight,
    onPrimaryContainer = Color(0xFF0E3B2F),
    secondary = SagePrimaryLight,
    onSecondary = Color.White,
    secondaryContainer = SageTintLight,
    onSecondaryContainer = Color(0xFF0E3B2F),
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
    primary = SagePrimaryDark,
    onPrimary = Color(0xFF0A241D),
    primaryContainer = SageTintDark,
    onPrimaryContainer = Color(0xFFBFE9DC),
    secondary = SagePrimaryDark,
    onSecondary = Color(0xFF0A241D),
    secondaryContainer = SageTintDark,
    onSecondaryContainer = Color(0xFFBFE9DC),
    tertiary = DataSleepDark,
    onTertiary = Color(0xFF14182B),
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
fun VitalPulseTheme(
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
            typography = VitalPulseTypography,
            content = content
        )
    }
}
