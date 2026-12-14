package com.vinithreddybanda.neptune.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.vinithreddybanda.neptune.R

/**
 * The app's only typeface. The bundled variable font is pinned to its real
 * 700 weight axis, matching Convx's Plus Jakarta Sans registration.
 */
@OptIn(ExperimentalTextApi::class)
val PlusJakartaSans = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700)
        )
    )
)

private fun TextStyle.neptuneBold() = copy(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Bold
)

/** Every Material text role resolves to Plus Jakarta Sans Bold (700). */
val NeptuneTypography: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.neptuneBold(),
        displayMedium = base.displayMedium.neptuneBold(),
        displaySmall = base.displaySmall.neptuneBold(),
        headlineLarge = base.headlineLarge.neptuneBold(),
        headlineMedium = base.headlineMedium.neptuneBold(),
        headlineSmall = base.headlineSmall.neptuneBold(),
        titleLarge = base.titleLarge.neptuneBold(),
        titleMedium = base.titleMedium.neptuneBold(),
        titleSmall = base.titleSmall.neptuneBold(),
        bodyLarge = base.bodyLarge.neptuneBold(),
        bodyMedium = base.bodyMedium.neptuneBold(),
        bodySmall = base.bodySmall.neptuneBold(),
        labelLarge = base.labelLarge.neptuneBold(),
        labelMedium = base.labelMedium.neptuneBold(),
        labelSmall = base.labelSmall.neptuneBold()
    )
}
