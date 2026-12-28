package dev.tvsopen.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import dev.tvsopen.R

/**
 * Figtree, bundled as one variable font file. SIL Open Font License 1.1; its
 * text ships in the APK as `assets/licenses/Figtree-OFL.txt`. Characters it
 * lacks, such as Indian scripts in street names, fall back to the phone's font.
 */
private val Figtree = FontFamily(
    figtree(FontWeight.Normal),
    figtree(FontWeight.Medium),
    figtree(FontWeight.SemiBold),
    figtree(FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
private fun figtree(weight: FontWeight) = Font(
    resId = R.font.figtree,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Every style of the scale in [Figtree]. Material 3 1.3 has no single setting for this. */
internal fun Typography.inAppFont(): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = Figtree),
    displayMedium = displayMedium.copy(fontFamily = Figtree),
    displaySmall = displaySmall.copy(fontFamily = Figtree),
    headlineLarge = headlineLarge.copy(fontFamily = Figtree),
    headlineMedium = headlineMedium.copy(fontFamily = Figtree),
    headlineSmall = headlineSmall.copy(fontFamily = Figtree),
    titleLarge = titleLarge.copy(fontFamily = Figtree),
    titleMedium = titleMedium.copy(fontFamily = Figtree),
    titleSmall = titleSmall.copy(fontFamily = Figtree),
    bodyLarge = bodyLarge.copy(fontFamily = Figtree),
    bodyMedium = bodyMedium.copy(fontFamily = Figtree),
    bodySmall = bodySmall.copy(fontFamily = Figtree),
    labelLarge = labelLarge.copy(fontFamily = Figtree),
    labelMedium = labelMedium.copy(fontFamily = Figtree),
    labelSmall = labelSmall.copy(fontFamily = Figtree),
)
