package com.dawrati.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DawratiColors {
    val RosePrimary = Color(0xFFD64572)
    val RoseDeep = Color(0xFF9E2A5C)
    val RoseSoft = Color(0xFFFDE8EF)
    val RoseContainer = Color(0xFFFBD5E1)
    val RoseBorder = Color(0xFFF2D4DE)

    val TealFertile = Color(0xFF178E7E)
    val TealSoft = Color(0xFFE1F5F2)
    val TealBright = Color(0xFF28B5A0)
    val OvulationGold = Color(0xFFE69500)
    val OvulationGoldSoft = Color(0xFFFFF4DB)

    val PlumLuteal = Color(0xFF7B57A8)
    val PlumSoft = Color(0xFFF0EAF8)

    val Background = Color(0xFFFFF9FA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceAlt = Color(0xFFFFF2F6)
    val Border = Color(0xFFF1E2E7)

    val TextPrimary = Color(0xFF2C1924)
    val TextSecondary = Color(0xFF6B5360)
    val TextMuted = Color(0xFF9A838F)

    val Success = Color(0xFF2E8B63)
    val SuccessSoft = Color(0xFFE3F4EC)
    val Warning = Color(0xFFC97B18)
    val WarningSoft = Color(0xFFFFF3E0)
    val Danger = Color(0xFFC6284F)
    val WaterBlue = Color(0xFF2B8ED6)
    val WaterBlueSoft = Color(0xFFE4F3FC)
}

private val LightColorScheme = lightColorScheme(
    primary = DawratiColors.RosePrimary,
    onPrimary = Color.White,
    primaryContainer = DawratiColors.RoseSoft,
    onPrimaryContainer = DawratiColors.RoseDeep,
    secondary = DawratiColors.TealFertile,
    onSecondary = Color.White,
    secondaryContainer = DawratiColors.TealSoft,
    onSecondaryContainer = DawratiColors.TealFertile,
    tertiary = DawratiColors.PlumLuteal,
    onTertiary = Color.White,
    tertiaryContainer = DawratiColors.PlumSoft,
    onTertiaryContainer = DawratiColors.PlumLuteal,
    background = DawratiColors.Background,
    onBackground = DawratiColors.TextPrimary,
    surface = DawratiColors.Surface,
    onSurface = DawratiColors.TextPrimary,
    surfaceVariant = DawratiColors.SurfaceAlt,
    onSurfaceVariant = DawratiColors.TextSecondary,
    outline = DawratiColors.Border,
    error = DawratiColors.Danger
)

private val DawratiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun DawratiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = DawratiTypography,
        content = content
    )
}
