package com.vauth.foxyvpn.ui.screens

import com.vauth.foxyvpn.i18n.tr
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.R
import com.vauth.foxyvpn.data.FxaAuthRepository
import com.vauth.foxyvpn.data.SessionStatus
import com.vauth.foxyvpn.ui.theme.LocalFoxExtras
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

private const val SESSION_RESTORE_TIMEOUT_MS = 8_000L
private const val MIN_SHOW_MS = 400L

@Composable
fun SplashScreen(
    authRepository: FxaAuthRepository,
    onSignedIn: () -> Unit,
    onNeedsLogin: () -> Unit,
) {
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    LaunchedEffect(Unit) {
        // قبلاً همیشه ۰٫۵ ثانیه الکی صبر می‌کرد؛ حالا فقط اگه همه‌چی خیلی سریع تموم شد تا ~۴۰۰ms نگه می‌داریم (نه فلاش ناگهانی)
        val t0 = android.os.SystemClock.elapsedRealtime()
        suspend fun hold() { delay((MIN_SHOW_MS - (android.os.SystemClock.elapsedRealtime() - t0)).coerceAtLeast(0L)) }
        val status = withTimeoutOrNull(SESSION_RESTORE_TIMEOUT_MS) {
            authRepository.restoreSession()
        } ?: SessionStatus.UNREACHABLE

        when (status) {
            SessionStatus.ACTIVE -> { hold(); onSignedIn() }
            SessionStatus.UNREACHABLE -> { hold(); onSignedIn() }
            SessionStatus.NEEDS_LOGIN -> {
                // کلید موزیلا رد شده؛ اگه با کد وارد شده بود، بی‌صدا با همون کد کلید تازه می‌گیریم (نه بیرون‌انداختن از اکانت)
                val recovered = withTimeoutOrNull(12_000L) { com.vauth.foxyvpn.data.SessionRecovery.recover(appContext, authRepository, rotate = true) } ?: false
                hold()
                if (recovered) onSignedIn() else onNeedsLogin()
            }
        }
    }

    // همون پالت و گرادیان هوم‌اسکرین؛ با عوض شدن تم، اسپلش هم عوض می‌شه
    val c = LocalFoxExtras.current

    // تپش آرام هاله‌ی پشت لوگو
    val pulse = rememberInfiniteTransition(label = "splash-pulse")
    val haloScaleState = pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splash-halo-scale",
    )
    // ورود نرم: محتوا محو‌شده شروع می‌شه و کمی بزرگ می‌شه؛ اسپینر فقط اگه بیشتر از ~۱٫۲ ثانیه طول کشید ظاهر می‌شه
    var shown by remember { mutableStateOf(false) }
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true; delay(1_200); slow = true }
    val enter = animateFloatAsState(if (shown) 1f else 0f, tween(380, easing = FastOutSlowInEasing), label = "splash-enter")
    val spinnerAlpha = animateFloatAsState(if (slow) 1f else 0f, tween(300), label = "splash-spinner")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer { val e = enter.value; alpha = e; scaleX = 0.94f + 0.06f * e; scaleY = 0.94f + 0.06f * e },
        ) {
            // لوگوی روباه با دو حلقه‌ی هاله، مثل دکمه‌ی اتصال
            Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer { val k = haloScaleState.value; scaleX = k; scaleY = k }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(c.accent.copy(alpha = 0.16f), c.accent.copy(alpha = 0.02f)),
                            ),
                        )
                        .border(1.dp, c.accent.copy(alpha = 0.14f), CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(158.dp)
                        .clip(CircleShape)
                        .background(c.accent.copy(alpha = 0.08f))
                        .border(1.dp, c.accent.copy(alpha = 0.2f), CircleShape),
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_fox_logo),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            // «NOOR VPN» مثل هدر هوم‌اسکرین
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = c.textPrimary)) { append("NOOR ") }
                    withStyle(SpanStyle(color = c.accent)) { append("VPN") }
                },
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = tr("Secure & Private"),
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                letterSpacing = 1.sp,
            )

            Spacer(Modifier.height(36.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(26.dp).graphicsLayer { alpha = spinnerAlpha.value },
                strokeWidth = 2.5.dp,
                color = c.accent,
            )
        }

        // شعار پایین صفحه
        Text(
            text = "‏نور بر تاریکی پیروز است",
            style = MaterialTheme.typography.bodyLarge,
            color = c.textSecondary,
            letterSpacing = 0.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp)
                .graphicsLayer { alpha = enter.value },
        )
    }
}
