package com.lexidaily.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ParchmentBg = Color(0xFFFBF6EE)
val ParchmentCard = Color(0xFFFFFCF7)
val ParchmentSubtle = Color(0xFFF3EBDF)
val ParchmentBorder = Color(0xFFE6DAC9)
val InkDark = Color(0xFF1F1A17)
val InkBody = Color(0xFF3E352F)
val InkMuted = Color(0xFF74685E)
val Terracotta = Color(0xFFB84A32)
val TerracottaSoft = Color(0xFFF9E5DF)
val Sage = Color(0xFF3D6B59)
val SageSoft = Color(0xFFE2EFE9)

val MidnightBg = Color(0xFF15181C)
val MidnightCard = Color(0xFF1E2228)
val MidnightSubtle = Color(0xFF282E35)
val MidnightBorder = Color(0xFF353D46)
val CreamText = Color(0xFFF5EFE6)
val MistBody = Color(0xFFD2C9BE)
val SlateMuted = Color(0xFF9C9288)
val TerracottaLight = Color(0xFFE58A70)
val TerracottaDarkBg = Color(0xFF3F231C)
val SageLight = Color(0xFF7CC0A4)
val SageDarkBg = Color(0xFF1D352C)

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = Color(0xFF5A1D10),
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = SageSoft,
    onSecondaryContainer = Color(0xFF16382B),
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentBg,
    onSurface = InkDark,
    surfaceVariant = ParchmentSubtle,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = Color(0xFFF8F2E8),
    surfaceContainer = ParchmentSubtle,
    surfaceContainerHigh = Color(0xFFEDE3D4),
    outline = ParchmentBorder,
    outlineVariant = Color(0xFFEDE4D7)
)

private val DarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3D1107),
    primaryContainer = TerracottaDarkBg,
    onPrimaryContainer = Color(0xFFFFD6CB),
    secondary = SageLight,
    onSecondary = Color(0xFF0A2E21),
    secondaryContainer = SageDarkBg,
    onSecondaryContainer = Color(0xFFC5EFE0),
    background = MidnightBg,
    onBackground = CreamText,
    surface = MidnightBg,
    onSurface = CreamText,
    surfaceVariant = MidnightSubtle,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = Color(0xFF121518),
    surfaceContainerLow = MidnightCard,
    surfaceContainer = MidnightSubtle,
    surfaceContainerHigh = Color(0xFF2F363F),
    outline = MidnightBorder,
    outlineVariant = Color(0xFF2A3139)
)

val LexiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.sp
    )
)

val ExampleSentenceStyle = TextStyle(
    fontFamily = FontFamily.Serif,
    fontStyle = FontStyle.Italic,
    fontSize = 15.sp,
    lineHeight = 22.sp
)

@Composable
fun LexiDailyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = LexiTypography,
        content = content
    )
}
