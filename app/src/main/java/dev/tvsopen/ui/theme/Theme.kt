package dev.tvsopen.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val DefaultLightScheme = buildExpressiveColorScheme(NtorqPalette.CLASSIC_BLUE, SurfaceStyle.LIGHT)
private val DefaultLightTiles = buildExpressiveTilePalette(DefaultLightScheme)

val LocalTilePalette = staticCompositionLocalOf { DefaultLightTiles }

/**
 * The single switch used everywhere, styled with Material 3 Expressive tokens
 * so it adapts automatically to Light, Dark, Deep Black, and any selected
 * [NtorqPalette].
 *
 * Pass `onCheckedChange = null` when a parent row is the toggleable target
 * (see `SettingSwitchRow`); the switch is then display-only.
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        // Material's Switch only reserves the 48 dp touch-target box when it
        // is itself clickable. A display-only switch (null callback, the row
        // owns the toggle) keeps the same box so its row does not shrink.
        modifier = if (onCheckedChange == null) {
            modifier.minimumInteractiveComponentSize()
        } else {
            modifier
        },
        colors = SwitchDefaults.colors(
            checkedTrackColor = scheme.primary,
            checkedThumbColor = scheme.onPrimary,
            checkedBorderColor = Color.Transparent,
            uncheckedTrackColor = scheme.surfaceContainerHighest,
            uncheckedThumbColor = scheme.outline,
            uncheckedBorderColor = scheme.outline,
        ),
    )
}

/**
 * Material 3 Expressive typography: stronger display and headline weight
 * contrast paired with crisp tracked eyebrow labels.
 */
private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 36.sp,
        lineHeight = 42.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    headlineLarge = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

/** Generous Material 3 Expressive corner radii across cards, chips, and sheets. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Tabular numerals for telemetry readouts only, never prose.
 */
val NumberStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Applies the Material 3 Expressive palette for [mode] and [palette].
 *
 * [ThemeMode.AUTO] follows the system setting via [darkTheme].
 * [ThemeMode.DEEP_BLACK] renders true `#000000` AMOLED surfaces and system bars.
 */
@Composable
fun TVSRideTheme(
    mode: ThemeMode = ThemeMode.AUTO,
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: NtorqPalette = ThemePrefs.palette,
    content: @Composable () -> Unit,
) {
    val surfaceStyle = resolveSurfaceStyle(mode, darkTheme)
    val colorScheme = remember(palette, surfaceStyle) {
        buildExpressiveColorScheme(palette, surfaceStyle)
    }
    val tilePalette = remember(colorScheme) {
        buildExpressiveTilePalette(colorScheme)
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        val isLight = surfaceStyle == SurfaceStyle.LIGHT
        val statusBarColor = colorScheme.background.toArgb()
        val navBarColor = if (surfaceStyle == SurfaceStyle.DEEP_BLACK) {
            Color.Black.toArgb()
        } else {
            colorScheme.surfaceContainer.toArgb()
        }
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = statusBarColor
            @Suppress("DEPRECATION")
            window.navigationBarColor = navBarColor
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = isLight
            controller.isAppearanceLightNavigationBars = isLight
        }
    }

    CompositionLocalProvider(
        LocalTilePalette provides tilePalette,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}