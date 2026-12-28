package dev.tvsopen.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Connected status dot. Fixed rather than taken from the wallpaper, so "the
 * link is up" looks the same on every phone. A dot only, never behind text.
 */
val ConnectedGreen = Color(0xFF05B169)

/**
 * Corner scale. Screens use these through `MaterialTheme.shapes`; none of them
 * declares a radius of its own.
 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** The Material 3 scale in the app's font, with heavier display, headline and title weights. */
private val AppTypography = Typography().inAppFont().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.SemiBold),
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
    )
}

/**
 * Equal-width digits, so a live readout does not shuffle sideways as its value
 * changes. For telemetry figures, never for prose.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

private val ThumbIconSize = SwitchDefaults.IconSize

/**
 * The single switch used everywhere: Material colours, with a check mark in
 * the thumb when on so the state does not rest on colour alone.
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
        thumbContent = if (checked) {
            { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(ThumbIconSize)) }
        } else {
            null
        },
    )
}

/**
 * Applies the app's Material You theme for [mode].
 *
 * Colours come from the rider's wallpaper on Android 12 and later, and from
 * the generated fallback scheme below that. [dynamicColor] exists for the
 * screenshot tests, which pin the fallback.
 *
 * Two deliberate constraints, both about not misrepresenting provenance:
 *
 *  1. No TVS racing red/black as a brand palette. This is an unaffiliated
 *     project; borrowing their colours would imply endorsement.
 *  2. No TVS or Jupiter marks, logos or model wordmarks anywhere in the UI.
 *     The Home layout is adapted from `overclock98/JupiterRideCompanion`
 *     (CC BY-NC 4.0); the structure is kept, the identifiers are ours. See
 *     `research/SOURCES.md`.
 *
 * [ThemeMode.AUTO] follows the system setting, which is why this takes a
 * `darkTheme` boolean computed by the caller rather than calling
 * `isSystemInDarkTheme()` internally — the caller already needs to read it to
 * keep the two in sync.
 */
@Composable
fun TVSRideTheme(
    mode: ThemeMode = ThemeMode.AUTO,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val useDark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> darkTheme
    }
    val colors = baseScheme(useDark, dynamicColor).withTonalCanvas()
    SystemBars(canvas = colors.background, dark = useDark)
    MaterialTheme(
        colorScheme = colors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}

@Composable
private fun baseScheme(dark: Boolean, dynamicColor: Boolean): ColorScheme {
    val ctx = LocalContext.current
    return when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> FallbackDarkColors
        else -> FallbackLightColors
    }
}

/**
 * The window canvas is `surfaceContainer` and cards sit on it in
 * `surfaceBright`, the pairing the Android settings app uses. Separation is
 * tonal, so cards need neither borders nor shadows.
 */
private fun ColorScheme.withTonalCanvas(): ColorScheme = copy(background = surfaceContainer)

/**
 * Paints the status and navigation bars in the canvas colour. Done here and
 * not only in `themes.xml`, because the in-app Light/Dark choice can differ
 * from the system one the XML theme resolves against.
 */
@Composable
private fun SystemBars(canvas: Color, dark: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        window.statusBarColor = canvas.toArgb()
        window.navigationBarColor = canvas.toArgb()
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
