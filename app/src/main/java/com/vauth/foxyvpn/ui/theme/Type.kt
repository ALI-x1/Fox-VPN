package com.vauth.foxyvpn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.R

// فارسی: وزیرمتن · انگلیسی: Plus Jakarta Sans (هر دو با مجوز SIL OFL)
private val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private val JakartaFamily = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_bold, FontWeight.Bold),
)

private val BaseTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
)

/** فونت روی همه‌ی استایل‌ها اعمال می‌شه؛ با عوض شدن زبان، Activity دوباره ساخته می‌شه. */
fun foxyTypography(isFa: Boolean): Typography {
    val family = if (isFa) VazirmatnFamily else JakartaFamily
    fun TextStyle.f() = copy(fontFamily = family)
    val t = BaseTypography
    return Typography(
        displayLarge = t.displayLarge.f(),
        displayMedium = t.displayMedium.f(),
        displaySmall = t.displaySmall.f(),
        headlineLarge = t.headlineLarge.f(),
        headlineMedium = t.headlineMedium.f(),
        headlineSmall = t.headlineSmall.f(),
        titleLarge = t.titleLarge.f(),
        titleMedium = t.titleMedium.f(),
        titleSmall = t.titleSmall.f(),
        bodyLarge = t.bodyLarge.f(),
        bodyMedium = t.bodyMedium.f(),
        bodySmall = t.bodySmall.f(),
        labelLarge = t.labelLarge.f(),
        labelMedium = t.labelMedium.f(),
        labelSmall = t.labelSmall.f(),
    )
}
