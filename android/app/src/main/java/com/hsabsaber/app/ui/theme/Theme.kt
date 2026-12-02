package com.hsabsaber.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.R

// ===== لوحة الألوان (تصميم راقي) =====
val Navy = Color(0xFF16324F)
val NavyDeep = Color(0xFF0E2438)
val Blue = Color(0xFF2B7DE9)
val BlueSoft = Color(0xFFEAF3FF)
val Green = Color(0xFF1A8F3C)
val GreenSoft = Color(0xFFE8F7EE)
val Red = Color(0xFFC62828)
val RedSoft = Color(0xFFFFEBEE)
val Amber = Color(0xFFF9A825)
val Gold = Color(0xFFD4A017)
val BgGray = Color(0xFFF3F6FB)
val CardWhite = Color(0xFFFFFFFF)
val InkDark = Color(0xFF1A2230)
val InkGray = Color(0xFF66707F)
val DividerGray = Color(0xFFE3E9F2)

// ===== خط عربي راقي (Tajawal) =====
val AppFont = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_extrabold, FontWeight.ExtraBold)
)

/** يضمن استخدام Tajawal في كل النصوص حتى المكتوبة بـ fontSize صريح */
val LocalAppFont = staticCompositionLocalOf { AppFont }

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = BlueSoft,
    onPrimaryContainer = Navy,
    secondary = Blue,
    onSecondary = Color.White,
    secondaryContainer = BlueSoft,
    onSecondaryContainer = Navy,
    tertiary = Green,
    onTertiary = Color.White,
    background = BgGray,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFEDF1F8),
    onSurfaceVariant = InkGray,
    outline = DividerGray,
    error = Red,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Blue,
    secondary = Green,
    error = Red
)

/** تنسيق نصوص موحّد بأحجام متناسقة */
private val AppTypography: Typography = run {
    fun base(size: Int, weight: FontWeight, line: Int = size * 3 / 2) = TextStyle(
        fontFamily = AppFont,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp
    )
    Typography(
            displayLarge = base(56, FontWeight.ExtraBold),
            displayMedium = base(44, FontWeight.ExtraBold),
            displaySmall = base(36, FontWeight.Bold),
            headlineLarge = base(30, FontWeight.Bold),
            headlineMedium = base(26, FontWeight.Bold),
            headlineSmall = base(22, FontWeight.Bold),
            titleLarge = base(20, FontWeight.Bold),
            titleMedium = base(17, FontWeight.Bold),
            titleSmall = base(15, FontWeight.Bold),
            bodyLarge = base(16, FontWeight.Normal, 24),
            bodyMedium = base(14, FontWeight.Normal, 21),
            bodySmall = base(12, FontWeight.Normal, 17),
            labelLarge = base(14, FontWeight.Medium),
            labelMedium = base(12, FontWeight.Medium),
            labelSmall = base(11, FontWeight.Medium)
        )
    }

@Composable
fun HsabsaberTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography
    ) {
        CompositionLocalProvider(
            LocalAppFont provides AppFont,
            // ضمان الخط العربي في كل نصوص التطبيق — بلا lineHeight صريح
            // حتى لا يُضخّم ارتفاع خلايا الجداول الصغيرة
            LocalTextStyle provides TextStyle(fontFamily = AppFont, fontSize = 14.sp)
        ) {
            content()
        }
    }
}

