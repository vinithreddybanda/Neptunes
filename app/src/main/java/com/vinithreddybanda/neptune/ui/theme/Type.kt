package com.vinithreddybanda.neptune.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.vinithreddybanda.neptune.R

/**
 * The single application typeface.
 *
 * Keep typography tokens centralized here; screens should consume Material
 * typography styles instead of declaring independent font families.
 */
val PlusJakartaSans = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold
    )
)

private fun androidx.compose.ui.text.TextStyle.neptuneBold() = copy(
    fontFamily = PlusJakartaSans,
    fontWeight = FontWeight.Bold
)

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
