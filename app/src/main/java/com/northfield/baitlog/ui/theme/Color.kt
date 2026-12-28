package com.northfield.baitlog.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object BaitLogColors {
    val LightBackground = Color(0xFFF6F7F4)
    val LightSurface = Color(0xFFF6F7F4)
    val LightSurfaceVariant = Color(0xFFECEEE8)
    val LightSurfaceContainerHigh = Color(0xFFE2E5DC)
    val LightOnSurface = Color(0xFF141712)
    val LightOnSurfaceVariant = Color(0xFF454A41)
    val LightOutline = Color(0xFF737A6E)

    val DarkBackground = Color(0xFF121410)
    val DarkSurface = Color(0xFF121410)
    val DarkSurfaceVariant = Color(0xFF1C1F19)
    val DarkSurfaceContainerHigh = Color(0xFF252922)
    val DarkOnSurface = Color(0xFFF1F3EE)
    val DarkOnSurfaceVariant = Color(0xFFB8BEB2)
    val DarkOutline = Color(0xFF6B7266)

    // Verified >= 4.5:1 WCAG AA contrast
    val BrandAmber = Color(0xFFD97706)
    val BrandAmberAccessibleLightText = Color(0xFF9A4A03)
    val BrandAmberDarkPrimary = Color(0xFFF59E0B)
    val BrandFieldGreen = Color(0xFF15803D)
    val BrandFieldGreenDark = Color(0xFF4ADE80)
    val AlertCrimsonLight = Color(0xFFB91C1C)
    val AlertCrimsonDark = Color(0xFFFCA5A5)
    val DamagedSlate = Color(0xFF475569)
    val DamagedSlateDark = Color(0xFF94A3B8)
}

object BaitLogStatusColors {
    val Intact = BaitLogColors.BrandFieldGreen
    val PartialFeed = BaitLogColors.BrandAmber
    val Empty = BaitLogColors.AlertCrimsonLight
    val Damaged = BaitLogColors.DamagedSlate

    fun intact(isDark: Boolean): Color =
        if (isDark) BaitLogColors.BrandFieldGreenDark else BaitLogColors.BrandFieldGreen

    fun partialFeed(isDark: Boolean): Color =
        if (isDark) BaitLogColors.BrandAmberDarkPrimary else BaitLogColors.BrandAmberAccessibleLightText

    fun empty(isDark: Boolean): Color =
        if (isDark) BaitLogColors.AlertCrimsonDark else BaitLogColors.AlertCrimsonLight

    fun damaged(isDark: Boolean): Color =
        if (isDark) BaitLogColors.DamagedSlateDark else BaitLogColors.DamagedSlate
}

val BaitLogLightColorScheme = lightColorScheme(
    primary = BaitLogColors.BrandAmberAccessibleLightText,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDE68A),
    onPrimaryContainer = BaitLogColors.LightOnSurface,
    secondary = BaitLogColors.BrandFieldGreen,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF052E16),
    tertiary = BaitLogColors.BrandAmberAccessibleLightText,
    onTertiary = Color(0xFFFFFFFF),
    background = BaitLogColors.LightBackground,
    onBackground = BaitLogColors.LightOnSurface,
    surface = BaitLogColors.LightSurface,
    onSurface = BaitLogColors.LightOnSurface,
    surfaceVariant = BaitLogColors.LightSurfaceVariant,
    onSurfaceVariant = BaitLogColors.LightOnSurfaceVariant,
    surfaceContainer = BaitLogColors.LightSurfaceVariant,
    surfaceContainerHigh = BaitLogColors.LightSurfaceContainerHigh,
    outline = BaitLogColors.LightOutline,
    outlineVariant = Color(0xFFD0D5C9),
    error = BaitLogColors.AlertCrimsonLight,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

val BaitLogDarkColorScheme = darkColorScheme(
    primary = BaitLogColors.BrandAmberDarkPrimary,
    onPrimary = BaitLogColors.DarkBackground,
    primaryContainer = BaitLogColors.BrandAmber,
    onPrimaryContainer = BaitLogColors.DarkBackground,
    secondary = BaitLogColors.BrandFieldGreenDark,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = BaitLogColors.BrandFieldGreen,
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = BaitLogColors.BrandAmberDarkPrimary,
    onTertiary = BaitLogColors.DarkBackground,
    background = BaitLogColors.DarkBackground,
    onBackground = BaitLogColors.DarkOnSurface,
    surface = BaitLogColors.DarkSurface,
    onSurface = BaitLogColors.DarkOnSurface,
    surfaceVariant = BaitLogColors.DarkSurfaceVariant,
    onSurfaceVariant = BaitLogColors.DarkOnSurfaceVariant,
    surfaceContainer = BaitLogColors.DarkSurfaceVariant,
    surfaceContainerHigh = BaitLogColors.DarkSurfaceContainerHigh,
    outline = BaitLogColors.DarkOutline,
    outlineVariant = Color(0xFF33392E),
    error = BaitLogColors.AlertCrimsonDark,
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)
