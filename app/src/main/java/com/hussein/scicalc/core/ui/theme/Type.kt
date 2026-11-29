package com.hussein.scicalc.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.hussein.scicalc.R

/**
 * Cairo (Google Fonts, SIL Open Font License) bundled inside the APK as one variable
 * font, so it works offline and needs no INTERNET permission.
 */
@OptIn(ExperimentalTextApi::class)
private fun cairo(weight: FontWeight) = Font(
    resId = R.font.cairo_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Cairo = FontFamily(
    cairo(FontWeight.Light),
    cairo(FontWeight.Normal),
    cairo(FontWeight.Medium),
    cairo(FontWeight.SemiBold),
    cairo(FontWeight.Bold),
)

private val base = Typography()

val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Cairo),
    displayMedium = base.displayMedium.copy(fontFamily = Cairo),
    displaySmall = base.displaySmall.copy(fontFamily = Cairo),
    headlineLarge = base.headlineLarge.copy(fontFamily = Cairo),
    headlineMedium = base.headlineMedium.copy(fontFamily = Cairo),
    headlineSmall = base.headlineSmall.copy(fontFamily = Cairo),
    titleLarge = base.titleLarge.copy(fontFamily = Cairo, fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontFamily = Cairo),
    titleSmall = base.titleSmall.copy(fontFamily = Cairo),
    bodyLarge = base.bodyLarge.copy(fontFamily = Cairo),
    bodyMedium = base.bodyMedium.copy(fontFamily = Cairo),
    bodySmall = base.bodySmall.copy(fontFamily = Cairo),
    labelLarge = base.labelLarge.copy(fontFamily = Cairo),
    labelMedium = base.labelMedium.copy(fontFamily = Cairo),
    labelSmall = base.labelSmall.copy(fontFamily = Cairo),
)
