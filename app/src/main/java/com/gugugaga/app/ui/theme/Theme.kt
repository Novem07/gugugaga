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

// Disciplined monochrome + single emerald accent + muted coral only for real alerts
private val LightDataColors = VitalDataColors(
    heart = DataAlertLight,
    water = DataNeutralStrongLight,
    sleep = DataNeutralMutedLight,
    steps = DataNeutralStrongLight,
    positive = DataPositiveLight,
    gold = DataNeutralMutedLight,
    glassBorder = GlassBorderLight,
    isDark = false
)

private val DarkDataColors = VitalDataColors(
    heart = DataAlertDark,
    water = DataNeutralStrongDark,
    sleep = DataNeutralMutedDark,
    steps = DataNeutralStrongDark,
    positive = DataPositiveDark,
    gold = DataNeutralMutedDark,
    glassBorder = GlassBorderDark,
    isDark = true
)

val LocalDataColors = staticCompositionLocalOf { LightDataColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = EmeraldTintLight,
    onPrimaryContainer = Color(0xFF0E4D36),
    secondary = DataNeutralStrongLight,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtleLight,
    onSecondaryContainer = InkPrimaryLight,
    tertiary = DataNeutralMutedLight,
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
    onPrimary = Color(0xFF062115),
    primaryContainer = EmeraldTintDark,
    onPrimaryContainer = Color(0xFFA6F4CB),
    secondary = DataNeutralStrongDark,
    onSecondary = Color(0xFF111113),
    secondaryContainer = SurfaceSubtleDark,
    onSecondaryContainer = InkPrimaryDark,
    tertiary = DataNeutralMutedDark,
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
