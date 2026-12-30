package com.vauth.foxyvpn.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Animatable
import com.vauth.foxyvpn.i18n.tr
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.R
import com.vauth.foxyvpn.data.FxaAuthRepository
import com.vauth.foxyvpn.data.SessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

private const val SESSION_RESTORE_TIMEOUT_MS = 8_000L
private const val MIN_SHOW_MS = 1_700L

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

    // طلوع خورشید
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(1500, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))) }
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(2_200); slow = true }
    val spinnerAlpha = animateFloatAsState(if (slow) 1f else 0f, tween(300), label = "splash-spinner")

    NoorIntro(progress = { rise.value }) {
        CircularProgressIndicator(
            modifier = Modifier.size(26.dp).graphicsLayer { alpha = spinnerAlpha.value },
            strokeWidth = 2.5.dp,
            color = NoorGold,
        )
    }
}
