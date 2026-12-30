package com.vauth.foxyvpn.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.R

internal val NoorGold = Color(0xFFF7A51C)
internal val NoorNameFont = FontFamily(Font(R.font.jakarta_bold, FontWeight.Bold))
internal val NoorFaFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

/**
 * قاب مشترک لودینگ و صفحه‌ی شروع (جای لوگو در هر دو یکی است تا جابه‌جایی دیده نشود).
 * progress: پیشرفت طلوع از 0 تا 1 (فقط در فاز رسم خوانده می‌شود).
 */
@Composable
internal fun NoorIntro(progress: () -> Float, bottom: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1430), Color(0xFF070B18)))),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center).padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.width(280.dp).aspectRatio(832f / 523f).clipToBounds()) {
                Image(
                    painter = painterResource(R.drawable.ic_noor_sun),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        val p = progress()
                        translationY = (1f - p) * size.height * 0.75f
                        val s = 0.75f + 0.25f * p
                        scaleX = s
                        scaleY = s
                        alpha = (p * 2.5f).coerceAtMost(1f)
                    },
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("NOOR ") }
                    withStyle(SpanStyle(color = NoorGold)) { append("VPN") }
                },
                fontFamily = NoorNameFont,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.graphicsLayer { alpha = ((progress() - 0.55f) / 0.45f).coerceIn(0f, 1f) },
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            bottom()
            Spacer(Modifier.height(22.dp))
            Text(
                text = "\u200f\u0646\u0648\u0631 \u0628\u0631 \u062a\u0627\u0631\u06cc\u06a9\u06cc \u067e\u06cc\u0631\u0648\u0632 \u0627\u0633\u062a",
                fontFamily = NoorFaFont,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
                color = Color(0xFFC9D3EE),
            )
        }
    }
}
