package com.vauth.foxyvpn.ui.screens

import com.vauth.foxyvpn.ui.components.softGlowShape
import com.vauth.foxyvpn.ui.components.softGlow
import com.vauth.foxyvpn.i18n.tr
import com.vauth.foxyvpn.i18n.trf
import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import com.vauth.foxyvpn.ui.theme.ThemeMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.FoxyVpnApp
import com.vauth.foxyvpn.R
import com.vauth.foxyvpn.data.FxaAuthRepository
import com.vauth.foxyvpn.data.GUARDIAN_ENDPOINT_DEFAULT
import com.vauth.foxyvpn.data.GuardianClient
import com.vauth.foxyvpn.data.LicenseBlock
import com.vauth.foxyvpn.data.LicenseState
import com.vauth.foxyvpn.data.RedeemClient
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.draw.scale
import android.content.Context
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.platform.LocalUriHandler
import com.vauth.foxyvpn.notice.NoticeClient
import com.vauth.foxyvpn.notice.NoticeResult
import com.vauth.foxyvpn.data.TrafficMonitor
import com.vauth.foxyvpn.data.TrafficState
import com.vauth.foxyvpn.data.formatBytes
import com.vauth.foxyvpn.data.formatBytesPerSecond
import com.vauth.foxyvpn.data.model.ConnectionState
import com.vauth.foxyvpn.data.model.Entitlement
import com.vauth.foxyvpn.ui.theme.FoxExtras
import com.vauth.foxyvpn.ui.theme.LocalFoxExtras
import com.vauth.foxyvpn.ui.theme.LocalFoxyStatusColors
import com.vauth.foxyvpn.ui.theme.ThemeController
import com.vauth.foxyvpn.vpn.ExitCheck
import com.vauth.foxyvpn.vpn.FoxyVpnService
import com.vauth.foxyvpn.vpn.IpInfo
import com.vauth.foxyvpn.vpn.PingUtil
import com.vauth.foxyvpn.widget.WidgetQuotaCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.pointerInput
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding

// ───────────────────────── تایمر اتصال ─────────────────────────

/** زمان شروع اتصال؛ در سطح process نگه داشته می‌شه تا با رفتن به تنظیمات و برگشتن، تایمر صفر نشه. */
/** انیمیشن ورود فقط یک‌بار در هر اجرای برنامه پخش می‌شه (نه هر بار که از تنظیمات برمی‌گردی). */
private object EntryGate {
    var played = false
}

@Composable
private fun rememberEntrance(entered: Boolean, index: Int): State<Float> = animateFloatAsState(
    targetValue = if (entered) 1f else 0f,
    animationSpec = tween(durationMillis = 380, delayMillis = 60 + index * 70, easing = FastOutSlowInEasing),
    label = "entrance-$index",
)

/** محو شدن + کمی بالا اومدن؛ فقط در فاز draw خونده می‌شه، پس recompose نداره. */
private fun Modifier.entrance(progress: State<Float>): Modifier = graphicsLayer {
    val p = progress.value
    // ModulateAlpha: بدون بافر جدا، تا هاله‌های بیرون از کادر (softGlow) وسط انیمیشن بریده نشن و بعدش یهو ظاهر نشن
    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
    alpha = p
    translationY = (1f - p) * 20.dp.toPx()
}

/** تایمر جدا از HomeScreen: با هر ثانیه فقط همین متن recompose می‌شه، نه کل صفحه. */
@Composable
private fun TimerText(elapsed: () -> Long, color: Color) {
    Text(
        text = formatElapsed(elapsed()),
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        color = color
    )
}

/**
 * سرعت: عدد در مقیاس لگاریتمی و آهسته می‌لغزه (بدون رقم‌شماریِ شلوغ بین ۶۷ B/s و چند MB/s)،
 * و وقتی داده در جریانه یه «نفس» ملایم سبز داره، هماهنگ با فلش و نوار زیرش.
 */
@Composable
private fun SmoothSpeedText(speedBytes: Long, color: Color, active: Boolean = false, tint: Color = color) {
    val logTarget = kotlin.math.ln(1.0 + speedBytes.coerceAtLeast(0L)).toFloat()
    val logNow by animateFloatAsState(
        targetValue = logTarget,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "speed-number",
    )
    val shown = kotlin.math.expm1(logNow.toDouble()).toLong().coerceAtLeast(0L)
    val breath = if (active) {
        val t by rememberInfiniteTransition(label = "speed-breath").animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                tween(1600, easing = FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse,
            ),
            label = "speed-breath-v",
        )
        t
    } else 0f
    Text(
        text = formatBytesPerSecond(shown),
        style = TextStyle(
            fontFeatureSettings = "tnum",
            shadow = if (active) androidx.compose.ui.graphics.Shadow(tint.copy(alpha = 0.10f + 0.30f * breath), blurRadius = 10f + 14f * breath) else null,
        ),
        fontSize = 19.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (active) androidx.compose.ui.graphics.lerp(color, tint, 0.25f * breath) else color,
        maxLines = 1
    )
}

private object SessionClock {
    var startedAt: Long = 0L
}

/** کد دو حرفی کشور (مثل "DE") → ایموجی پرچم. برای کد نامعتبر null برمی‌گردونه. */
private fun flagEmoji(code: String): String? {
    val cc = code.trim().uppercase().let { if (it == "UK") "GB" else it }
    if (cc.length != 2 || !cc.all { it in 'A'..'Z' }) return null
    val base = 0x1F1E6
    return String(Character.toChars(base + (cc[0] - 'A'))) +
        String(Character.toChars(base + (cc[1] - 'A')))
}

/** اسم کامل کشور به انگلیسی (DE → Germany)؛ اگه کد معتبر نبود null. */
private fun countryDisplayName(code: String): String? {
    val cc = code.trim().uppercase()
    if (cc.length != 2 || !cc.all { it in 'A'..'Z' }) return null
    val name = Locale("", cc).getDisplayCountry(com.vauth.foxyvpn.i18n.Lang.locale)
    return name.takeIf { it.isNotBlank() && !it.equals(cc, ignoreCase = true) }
}

private fun formatElapsed(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val sec = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, sec)
}

// ───────────────────────── دیتای باقی‌مانده ─────────────────────────

/** اگه کل حجم به‌جای 50 مثلاً 46.6 نشون داده شد، این رو بکن 1_000_000_000.0 */
private const val BYTES_PER_GB = 1_073_741_824.0

// ───────────────────────── پینگ و چک آی‌پی ─────────────────────────
// همان سنجش TCP صفحه‌ی انتخاب سرور، بعد از اتصال روی سرور انتخاب‌شده اجرا می‌شود.

private const val PING_REFRESH_MS = 5_000L

/** برای اینکه وصل شدن خودکار فقط یک بار در هر اجرای برنامه انجام بشه. */
private object AutoConnectGate {
    @Volatile var consumed = false
}

// همان رنگ‌های کیفیت پینگِ لیست سرورها: زیر ۳۰۰ سبز، زیر ۵۰۰ نارنجی، بالاتر قرمز
private val PingGood = Color(0xFF22B573)
private val PingMedium = Color(0xFFF2A81D)
private val PingBad = Color(0xFFEF5350)
// در حال اتصال: نارنجی، هم‌رنگ نقطه‌ی وضعیت
private val PingConnecting = Color(0xFFFF9F1C)
private const val EXIT_CHECK_ATTEMPTS = 3
private const val EXIT_CHECK_RETRY_MS = 2_000L

// ───────────────────────── کارت (رنگ‌ها از تم فعال) ─────────────────────────

private fun Modifier.foxCard(c: FoxExtras, radius: Dp, color: Color = c.card): Modifier {
    val shape: Shape = RoundedCornerShape(radius)
    return this
        .softGlowShape(shape, c.accent, spread = 6f, strength = 0.10f)
        .clip(shape)
        .background(color)
        .border(1.dp, c.cardBorder, shape)
}

// ───────────────────────── صفحه اصلی ─────────────────────────

@Composable
fun HomeScreen(
    app: FoxyVpnApp,
    themeController: ThemeController,
    onRequestConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenSettings: () -> Unit,
    authRepository: FxaAuthRepository? = null,
    onOpenPlans: () -> Unit = {},
    onOpenAccount: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
) {
    val state by FoxyVpnService.state.collectAsState()
    val reconnectingFlag by FoxyVpnService.reconnecting.collectAsState()
    val reconnecting = reconnectingFlag && state == ConnectionState.CONNECTED
    val selectedProxy by app.proxyStateStore.selectedProxyFlow.collectAsState()
    val lastError by FoxyVpnService.lastError.collectAsState()

    // وضعیت کد (Redeem): مصرف، سقف روزانه، اعتبار؛ ادمین (ورود با ایمیل) محدودیتی نداره
    val redeemClient = remember { RedeemClient(app) }
    val isAdmin = remember { redeemClient.adminMode }
    LaunchedEffect(Unit) { LicenseState.load(app) }
    val license by LicenseState.status.collectAsState()
    val useLicense = !isAdmin && license != null
    val block = if (isAdmin) null else LicenseState.blockOf(license)
    // سوییچ پولی‌سازی (از ربات): خاموش = برنامه ساده و رایگان؛ بدون کارت حجم، دکمه‌ی ارتقا و آفر
    val monOn = isAdmin || license?.mon == true

    // وقتی برنامه تو پس‌زمینه‌ست (یا صفحه خاموشه) حلقه‌های تکراری زیر متوقف می‌شن تا باتری هدر نره.
    val lifecycleOwner = LocalContext.current.findActivity() as? LifecycleOwner
    var isForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val lifecycle = lifecycleOwner?.lifecycle
        if (lifecycle == null) {
            onDispose { }
        } else {
            isForeground = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> isForeground = true
                    Lifecycle.Event.ON_STOP -> isForeground = false
                    else -> Unit
                }
            }
            lifecycle.addObserver(observer)
            onDispose { lifecycle.removeObserver(observer) }
        }
    }

    // وضعیت کد رو هر یک دقیقه از سرور می‌گیره (وقتی وصله، خود UsageReporter این کار رو می‌کنه)
    LaunchedEffect(isForeground, state, isAdmin) {
        if (isAdmin || !isForeground || redeemClient.activeCode == null) return@LaunchedEffect
        while (true) {
            if (state != ConnectionState.CONNECTED) redeemClient.reportUsage(0)
            delay(60_000)
        }
    }

    // State رو به TrafficCard می‌دیم (نه مقدارش رو) تا هر ثانیه فقط همون باکس recompose بشه
    val trafficState = TrafficMonitor.trafficState.collectAsState()
    var ipAddress by remember { mutableStateOf("-") }
    var countryCode by remember { mutableStateOf("") }

    // وصل شدن خودکار (اگه تو تنظیمات روشن باشه): فقط یک بار در هر بار اجرای برنامه
    LaunchedEffect(Unit) {
        if (!AutoConnectGate.consumed) {
            AutoConnectGate.consumed = true
            if (app.settingsStore.autoConnect &&
                app.proxyStateStore.load() != null &&
                FoxyVpnService.state.value == ConnectionState.DISCONNECTED
            ) {
                onRequestConnect()
            }
        }
    }

    // مانیتور ترافیک فقط به وضعیت اتصال وابسته‌ست (نه به عوض شدن سرور)
    LaunchedEffect(state, isForeground) {
        if (state == ConnectionState.CONNECTED && isForeground) {
            TrafficMonitor.start()
        } else {
            TrafficMonitor.stop()
        }
    }

    // آی‌پی و کشور خروجی: وقتی وصلیم از طریق SOCKS تونل، وگرنه مستقیم (آی‌پی واقعی خودمون).
    //  - با هر تغییر وضعیت/سرور مقدار قبلی پاک می‌شه تا پرچم و آی‌پی سرور قبلی نمونه.
    //  - اگه چک شکست خورد (مثلاً تونل هنوز آماده نیست) چند بار با فاصله دوباره امتحان می‌شه.
    //  - تو حالت CONNECTING چک نمی‌کنیم؛ نتیجه‌اش بی‌معنیه.
    val exitKey = if (state == ConnectionState.CONNECTED) "${selectedProxy?.host}:${selectedProxy?.port}" else ""
    LaunchedEffect(state, exitKey) {
        ipAddress = "-"
        countryCode = ""
        if (state == ConnectionState.CONNECTING) return@LaunchedEffect

        val proxyPort = if (state == ConnectionState.CONNECTED) 1080 else null
        repeat(EXIT_CHECK_ATTEMPTS) { attempt ->
            val result: Result<IpInfo> = try {
                ExitCheck().verifyExitCountry(socksPort = proxyPort)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
            val info = result.getOrNull()
            if (info != null) {
                ipAddress = info.ip.ifBlank { "-" }
                countryCode = info.countryCode
                return@LaunchedEffect
            }
            if (attempt < EXIT_CHECK_ATTEMPTS - 1) delay(EXIT_CHECK_RETRY_MS)
        }
    }

    var elapsedSeconds by remember { mutableStateOf(0L) }
    LaunchedEffect(state, isForeground) {
        if (state == ConnectionState.CONNECTED) {
            if (SessionClock.startedAt == 0L) SessionClock.startedAt = SystemClock.elapsedRealtime()
            if (isForeground) {
                while (true) {
                    elapsedSeconds = (SystemClock.elapsedRealtime() - SessionClock.startedAt) / 1000
                    delay(1000)
                }
            }
        } else {
            SessionClock.startedAt = 0L
            elapsedSeconds = 0L
        }
    }

    // دیتای اکانت (همون منبع صفحه‌ی Account)؛ بعد از هر تغییر وضعیت اتصال و هر یک دقیقه رفرش می‌شه
    var entitlement by remember { mutableStateOf<Entitlement?>(null) }
    LaunchedEffect(authRepository, state, isForeground) {
        if (authRepository == null || !isForeground || useLicense) return@LaunchedEffect
        // وسط «در حال اتصال» درخواست نزن: با دریافت پروکسی‌پس سرویس رقابت می‌کرد و اتصال اول را کند می‌کرد
        if (state == ConnectionState.CONNECTING) return@LaunchedEffect
        while (true) {
            try {
                val token = authRepository.currentAccessToken()
                if (token != null) {
                    entitlement = GuardianClient().fetchUserInfo(GUARDIAN_ENDPOINT_DEFAULT, token)
                    // آخرین حجم باقی‌مانده برای ویجت بزرگ (بدون درخواست شبکه‌ی جدا)
                    WidgetQuotaCache.save(app, entitlement)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // آخرین مقدار معتبر نگه داشته می‌شه
            }
            delay(60_000)
        }
    }
    val ent = entitlement
    val lic = license
    val dataUnlimited = if (useLicense) lic?.totalBytes == null else (ent != null && !ent.limitedBandwidth)
    val dataTotalGb = if (useLicense) {
        (lic?.totalBytes ?: 0L) / BYTES_PER_GB
    } else {
        ent?.maxBytes?.let { it.toDouble() / BYTES_PER_GB }?.takeIf { it > 0.0 } ?: 50.0
    }
    val dataRemainingGb = if (useLicense) {
        lic?.let { l -> l.totalBytes?.let { (it - l.usedBytes).coerceAtLeast(0L) / BYTES_PER_GB } }
    } else {
        ent?.quotaRemaining?.let { it.toDouble() / BYTES_PER_GB }
    }
    // برچسب دکمه‌ی پلن: Free / Pro / Max (برای ادمین یا بدون کد: Plans)
    val planLabel = if (isAdmin) tr("Plans")
        else license?.plan?.takeIf { it.isNotBlank() && it != "custom" }?.replaceFirstChar { it.uppercase() } ?: tr("Plans")
    val planName = if (useLicense) lic?.plan?.takeIf { it.isNotBlank() && it != "custom" }
        ?.replaceFirstChar { it.uppercase() } else null
    val dailyTotalGb = if (useLicense) (lic?.dailyBytes ?: 0L) / BYTES_PER_GB else 0.0
    val dailyRemainingGb = if (useLicense) lic?.dailyBytes?.let { ((it - lic.dailyUsed).coerceAtLeast(0L)) / BYTES_PER_GB } else null
    val daysLeftCard: Long? = if (useLicense) lic?.expiresAt?.let {
        kotlin.math.ceil((it - System.currentTimeMillis() / 1000) / 86400.0).toLong().coerceAtLeast(0)
    } else null
    val licenseNote: String? = if (useLicense && lic != null) {
        val parts = mutableListOf<String>()
        lic.dailyBytes?.let {
            parts += trf("Today %.1f / %.1f GB", lic.dailyUsed / BYTES_PER_GB, it / BYTES_PER_GB)
        }
        lic.expiresAt?.let {
            val days = kotlin.math.ceil((it - System.currentTimeMillis() / 1000) / 86400.0).toLong().coerceAtLeast(0)
            parts += if (days == 1L) tr("1 day left") else trf("%d days left", days)
        }
        parts.joinToString(" · ").ifBlank { null }
    } else null

    // ───── نوار وضعیت بالای صفحه: فقط وقتی چیزی برای گفتن هست ─────
    val uriHandler = LocalUriHandler.current
    var serverStatus by remember { mutableStateOf<NoticeResult?>(null) }
    LaunchedEffect(isForeground) {
        if (!isForeground) return@LaunchedEffect
        while (true) {
            serverStatus = NoticeClient.fetchStatus(app)
            delay(300_000)
        }
    }
    val bannerWarn = LocalFoxyStatusColors.current.connecting
    val bannerAccent = LocalFoxExtras.current.accent
    val bannerErr = MaterialTheme.colorScheme.error
    val daysLeft = if (useLicense) license?.expiresAt?.let { kotlin.math.ceil((it - System.currentTimeMillis() / 1000) / 86400.0).toLong() } else null
    val remainingPct = if (useLicense && !dataUnlimited && dataRemainingGb != null && dataTotalGb > 0.0) (dataRemainingGb / dataTotalGb * 100).toInt() else null
    val blockMsg = block?.message ?: ""
    val okTone = LocalFoxyStatusColors.current.connected
    val serverBars = serverStatus?.banners.orEmpty().ifEmpty { listOfNotNull(serverStatus?.banner) }
    val localBanner: HomeBanner? = when {
        block == LicenseBlock.MAINT -> HomeBanner(Icons.Filled.Build, blockMsg, bannerWarn, null)
        block == LicenseBlock.FROZEN -> HomeBanner(Icons.Filled.AcUnit, blockMsg, bannerAccent) { onOpenSupport() }
        block == LicenseBlock.DAILY -> {
            // رایگان: به‌جای پیام خشک، زمان تمدید + دعوت به ارتقا
            val left = ((license?.resetAt ?: 0L) - System.currentTimeMillis() / 1000).coerceAtLeast(0)
            val msg = if (license?.plan == "free" && left > 0) {
                val h = left / 3600; val m = (left % 3600) / 60
                val t = if (h > 0) trf("%dh %dm", h, m) else trf("%dm", maxOf(m, 1L))
                trf("Today's free data is used up. It renews in %s, or upgrade now to keep going.", t)
            } else blockMsg
            HomeBanner(Icons.Filled.Schedule, msg, bannerWarn) { onOpenPlans() }
        }
        block == LicenseBlock.TOTAL -> HomeBanner(Icons.Filled.DataUsage, blockMsg, bannerErr) { onOpenPlans() }
        block != null -> HomeBanner(Icons.Filled.Block, blockMsg, bannerErr) { onOpenPlans() }
        daysLeft != null && daysLeft in 1..3 -> HomeBanner(Icons.Filled.Timer, trf("Your plan ends in %d days. Renew it to stay connected.", daysLeft), bannerWarn) { onOpenPlans() }
        remainingPct != null && remainingPct <= 10 -> HomeBanner(Icons.Filled.DataUsage, trf("Only %d%% of your data is left.", remainingPct), bannerWarn) { onOpenPlans() }
        serverStatus?.update != null -> serverStatus?.update?.let { u ->
            HomeBanner(Icons.Filled.SystemUpdate, tr("A new version is available. Tap to update."), bannerAccent) { if (u.url.isNotBlank()) uriHandler.openUri(u.url) }
        }
        else -> null
    }
    // نوارهای سرور (چندتا می‌تونه باشه) + پیام محلی (حجم/انقضا/بلاک)؛ همه به‌نوبت نشون داده می‌شن
    // آفر/تخفیفِ زمان‌دار (فقط وقتی از ربات با تایمر گذاشته شده): همان ظاهر نوار صفحه‌ی پلن‌ها + لمس = باز شدن همان پلن
    val planCfg by com.vauth.foxyvpn.data.rememberPlanConfig()
    val nowOffer = System.currentTimeMillis() / 1000
    // دکمه‌ی بالای صفحه هوشمنده: کسی که باید خرید کنه ← ارتقا (تاج + تپش)؛ کاربر پولیِ سرحال ← حمایت (قلب)؛ بقیه ← تاج آرام
    val nowHdr = System.currentTimeMillis() / 1000
    val needsUpgrade = license?.let { l ->
        val t = l.totalBytes?.takeIf { it > 0 }
        val low = t != null && (t - l.usedBytes).toFloat() / t.toFloat() <= 0.2f
        val soon = l.expiresAt?.let { it - nowHdr in 0L..(3 * 86400L) } == true
        l.plan == "free" || block != null || low || soon
    } == true
    // سفارشی‌ها (از ربات): هر ۱۰ ثانیه بینشون عوض می‌شه
    val slots = remember(planCfg) { planCfg.contacts.slots() }
    var rotIdx by remember { mutableStateOf(0) }
    val anyCustom = planCfg.hdr == "custom" || planCfg.hdrf == "custom"
    LaunchedEffect(anyCustom, slots.size, planCfg.hrot) {
        if (anyCustom && slots.size > 1) while (true) { delay(planCfg.hrot * 1000L); rotIdx++ }
    }
    val slot = if (anyCustom && slots.isNotEmpty()) slots[rotIdx % slots.size] else null
    // رایگان/کم‌حجم/نزدیک انقضا ← تاج ارتقا؛ کاربر پولیِ سرحال ← قلب (یا سفارشی‌های صاحب برنامه از ربات)
    val headerMode = when {
        !monOn -> if (planCfg.hdrf == "custom" && slot != null) HeaderMode.CUSTOM else HeaderMode.NONE
        isAdmin || license == null -> if (planCfg.hdrf == "custom" && slot != null) HeaderMode.CUSTOM else HeaderMode.CALM
        needsUpgrade -> when {
            planCfg.hdrf == "off" -> HeaderMode.NONE
            planCfg.hdrf == "custom" -> if (slot != null) HeaderMode.CUSTOM else HeaderMode.HEART // «سفارشی» انتخاب شده ولی هنوز دکمه‌ای ساخته نشده: تاج نشان نده
            else -> HeaderMode.UPGRADE
        }
        planCfg.hdr == "off" -> HeaderMode.NONE
        planCfg.hdr == "custom" && slot != null -> HeaderMode.CUSTOM
        else -> HeaderMode.HEART
    }
    var showRefHome by remember { mutableStateOf(false) }
    if (showRefHome) ReferralDialog(onDismiss = { showRefHome = false })
    val headerDisc = if (headerMode == HeaderMode.UPGRADE)
        PAID_KEYS.map { planCfg.plan(it) }.filter { it.disc > 0 && (it.dend == 0L || it.dend > nowHdr) }.maxOfOrNull { it.disc } ?: 0
    else 0
    val hintPrefs = remember { app.getSharedPreferences("foxvpn_hints", android.content.Context.MODE_PRIVATE) }
    var tipOpen by remember { mutableStateOf(false) }
    LaunchedEffect(headerMode) {
        if (headerMode == HeaderMode.UPGRADE && !hintPrefs.getBoolean("upgrade_tip", false)) {
            delay(1500)
            hintPrefs.edit().putBoolean("upgrade_tip", true).apply() // همان لحظه‌ی نمایش ثبت می‌شود تا با هر بار ورود دوباره نیاید
            tipOpen = true; delay(4000); tipOpen = false
        } else tipOpen = false
    }
    val offerKey = if (!monOn) null else PAID_KEYS.filter { k ->
        val i = planCfg.plan(k); i.disc > 0 && i.dend > nowOffer && rank(k) >= rank(license?.plan)
    }.minByOrNull { planCfg.plan(it).dend }
    val offerBanner: HomeBanner? = offerKey?.let { k ->
        val i = planCfg.plan(k)
        HomeBanner(Icons.Filled.LocalFireDepartment, trf("%s · %d%% off", tr(k.replaceFirstChar { it.uppercase() }), i.disc), bannerAccent) { PlanFocus.key = k; onOpenPlans() }
            .also { it.offerEnd = i.dend }
    }
    // سرورِ موقتِ باز برای همه (ادمین از ربات می‌ذاره): فقط برای کسی که قفل داره، تا پایان تایمر
    val perksOpen = com.vauth.foxyvpn.ui.components.Perks.rememberUnlocked()
    val tempBanner: HomeBanner? = planCfg.temp?.takeIf { !perksOpen && it.active(nowOffer * 1000) }?.let { tmp ->
        // خلاصه: یک کشور = پرچم + اسم؛ چند کشور = فقط پرچم‌ها (تا نوار از دو خط بیشتر نشه)
        val names = if (tmp.codes.size == 1) tmp.codes.first().let { code -> (com.vauth.foxyvpn.data.CountryUtil.flagEmoji(code) + " " + (com.vauth.foxyvpn.data.CountryUtil.countryName(code) ?: code)).trim() }
        else tmp.codes.joinToString(" ") { com.vauth.foxyvpn.data.CountryUtil.flagEmoji(it) }
        HomeBanner(Icons.Filled.LocalFireDepartment, trf("%s is open for everyone", names), bannerAccent) { onOpenServers() }
            .also { it.offerEnd = tmp.untilMs / 1000; it.promoLabel = tr("Free for a limited time") }
    }
    val homeBanners: List<HomeBanner> = serverBars.map { sb ->
        val (ic, tone) = when (sb.kind) {
            "good" -> Icons.Filled.CheckCircle to okTone
            "alert" -> Icons.Filled.ErrorOutline to bannerErr
            "info" -> Icons.Filled.Info to bannerAccent
            else -> Icons.Filled.Build to bannerWarn // maint / warn
        }
        HomeBanner(ic, sb.text.ifBlank { tr("The server is being updated. Please try again in a few minutes.") }, tone, null)
    }.let { listOfNotNull(tempBanner, offerBanner) + it } + listOfNotNull(localBanner)
    // افکت تمام‌صفحه‌ی نوار (برای هر نوار فقط یک بار)
    var fxPlaying by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(serverBars) {
        val pending = serverBars.firstOrNull { it.fx.isNotBlank() && it.fx != "none" && it.id.isNotBlank() && !NoticeClient.fxSeen(app, it.id) }
        if (pending != null && fxPlaying == null) { NoticeClient.markFxSeen(app, pending.id); fxPlaying = pending.fx }
    }

    // پینگ فقط «بعد از اتصال» اندازه‌گیری می‌شه؛ قبل از اتصال (و تو حالت CONNECTING) null می‌مونه
    // و قرص پینگ خاکستری و بدون عدد ("---") نشون داده می‌شه.
    // سنجش TCP مستقیم به سرور انتخابی از شبکه‌ی واقعی گوشی انجام می‌شه (نه از دل تونل)؛ PingUtil.init لازمه.
    var pingMs by remember { mutableStateOf<Int?>(null) }
    // با ضربه روی قرص پینگ زیاد می‌شه تا سنجش فوراً از نو شروع بشه؛ pingBusy تا رسیدن جواب قرص رو کم‌رنگ نگه می‌داره
    var pingRefreshTick by remember { mutableStateOf(0) }
    var pingBusy by remember { mutableStateOf(false) }
    LaunchedEffect(state, selectedProxy?.host, selectedProxy?.port, isForeground, pingRefreshTick) {
        if (state != ConnectionState.CONNECTED) {
            pingMs = null
            pingBusy = false
        }
        if (state != ConnectionState.CONNECTED || !isForeground) return@LaunchedEffect
        val proxy = selectedProxy ?: return@LaunchedEffect
        var misses = 0
        while (true) {
            val ms = PingUtil.measureTcpLatencyMs(proxy.host, proxy.port, samples = 3)
            pingBusy = false
            if (ms != null) {
                pingMs = ms
                misses = 0
            } else if (++misses >= 2) {
                pingMs = null // دو بار پشت‌سرهم جواب نداد: واقعاً در دسترس نیست
            }
            delay(PING_REFRESH_MS)
        }
    }

    val c = LocalFoxExtras.current

    // کشوری که نمایش می‌دیم: وصل → کشور خروجی (تا چک تموم نشده کشور سرور انتخابی)،
    // در حال اتصال → کشور سرور انتخابی، قطع → کشور واقعی خودمون (اگه چک نشد، ایران).
    val shownCountry = when (state) {
        ConnectionState.CONNECTED -> countryCode.ifBlank { selectedProxy?.countryCode.orEmpty() }
        ConnectionState.CONNECTING -> selectedProxy?.countryCode.orEmpty()
        ConnectionState.DISCONNECTED -> countryCode.ifBlank { "IR" }
    }

    val statusColors = LocalFoxyStatusColors.current
    val ping = pingMs
    // رنگ پینگ مثل لیست سرورها: سبز / زرد / قرمز بر اساس کیفیت؛ بدون عدد (قبل از اتصال) خاکستری
    val pingLevel = ping?.let { PingUtil.level(it) } ?: 0
    val pingColor = when (pingLevel) {
        3 -> PingGood
        2 -> PingMedium
        1 -> PingBad
        // قبل از اتصال خاکستری؛ وقتی در حال اتصال هست نارنجی
        else -> if (state == ConnectionState.CONNECTING) PingConnecting else c.textSecondary
    }
    val view = LocalView.current

    // لرزش ریز موقع وصل شدنِ موفق (فقط وقتی از «در حال اتصال» به «وصل» می‌ره، نه موقع باز شدن برنامه)
    var previousState by remember { mutableStateOf(state) }
    LaunchedEffect(state) {
        if (previousState == ConnectionState.CONNECTING && state == ConnectionState.CONNECTED) hapticSuccess(view)
        previousState = state
    }
    // موج کوتاه لحظه‌ی وصل شدن (و وصل شدنِ دوباره)
    val connectBurst = remember { androidx.compose.animation.core.Animatable(0f) }
    var wasLive by remember { mutableStateOf(state == ConnectionState.CONNECTED && !reconnecting) }
    LaunchedEffect(state, reconnecting) {
        val live = state == ConnectionState.CONNECTED && !reconnecting
        val justConnected = live && !wasLive
        wasLive = live
        if (justConnected) {
            connectBurst.snapTo(0f)
            connectBurst.animateTo(1f, tween(750, easing = LinearOutSlowInEasing))
        }
    }
    // دلیل خطا: با ✕ بسته می‌شه؛ خطای جدید (متن متفاوت) دوباره نشون داده می‌شه
    var dismissedError by remember { mutableStateOf<String?>(null) }
    val visibleError = lastError?.takeIf { it.isNotBlank() && it != dismissedError }
    // پایش اینترنت گوشی: اگه آنتن/اینترنت مشکل داره، به کاربر بگو (نه اینکه فکر کنه VPN خرابه)
    val netIssue = com.vauth.foxyvpn.vpn.rememberNetIssue(state)
    var showDiag by remember { mutableStateOf(false) }
    if (showDiag) DiagnoseDialog(onDismiss = { showDiag = false })
    // کشورِ انتخاب‌شده دیگه مجاز نیست (آفر تموم شد / ادمین کشور رو بست)؟ وقتی قطعیم، خودکار می‌ره روی یک سرور رایگان
    LaunchedEffect(state, license?.plan) {
        if (state != ConnectionState.DISCONNECTED) return@LaunchedEffect
        while (true) {
            val sw = com.vauth.foxyvpn.vpn.LockGuard.refreshAndFix(app)
            if (sw != null) android.widget.Toast.makeText(app, tr("This server is no longer available for your plan. Switched to a free server."), android.widget.Toast.LENGTH_LONG).show()
            delay(20_000)
        }
    }
    // لرزش خطا فقط برای خطای تازه؛ نه هر بار که صفحه از نو ساخته می‌شه و خطای قدیمی هنوز تو سرویس مونده
    val initialError = remember { lastError }
    LaunchedEffect(lastError) {
        if (!lastError.isNullOrBlank() && lastError != initialError) hapticError(view)
    }
    // با شروع اتصال تازه، خطای قبلی (حتی با همون متن) دوباره می‌تونه نشون داده بشه
    LaunchedEffect(state) {
        if (state == ConnectionState.CONNECTING) dismissedError = null
    }
    val targetRingColor = when (state) {
        ConnectionState.CONNECTED -> if (reconnecting) statusColors.connecting else statusColors.connected
        ConnectionState.CONNECTING -> statusColors.connecting
        ConnectionState.DISCONNECTED -> if (block != null) MaterialTheme.colorScheme.error else c.accent
    }
    val ringColor by animateColorAsState(targetValue = targetRingColor, label = "connect-ring-color")
    // State (نه مقدار): فقط در فاز draw خونده می‌شه تا فنر دکمه کل صفحه رو recompose/relayout نکنه
    val scale = animateFloatAsState(
        targetValue = if (state == ConnectionState.CONNECTED) 1f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "connect-scale",
    )

    val layoutDirection = LocalLayoutDirection.current

    // ───── انیمیشن ورود (یک‌بار در هر اجرا) ─────
    var entered by remember { mutableStateOf(EntryGate.played) }
    LaunchedEffect(Unit) {
        if (!EntryGate.played) {
            EntryGate.played = true
            entered = true
        }
    }
    val entranceHeader = rememberEntrance(entered, 0)
    val entranceMain = rememberEntrance(entered, 1)
    val entranceData = rememberEntrance(entered, 3)
    // دکمه‌ی اتصال: پرش فنری + حلقه‌ی یک‌باره
    val buttonPop = animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "button-pop",
    )
    val buttonBurst = animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 900, delayMillis = 250, easing = LinearOutSlowInEasing),
        label = "button-burst",
    )

    Scaffold(containerColor = Color.Transparent) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))
        ) {
            // بدون اسکرول: بالا (هدر + کارت اصلی) ثابته، وسط فضای باقی‌مانده رو برای دکمه‌ی اتصال
            // می‌گیره و کارت دیتا چسبیده به لبه‌ی پایین صفحه‌ست.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = padding.calculateStartPadding(layoutDirection),
                        end = padding.calculateEndPadding(layoutDirection),
                        top = padding.calculateTopPadding(),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // zIndex: بالا (هدر + کارت اصلی) روی هاله‌ی ضربانیِ دکمه‌ی اتصال می‌شینه؛ هاله پشتش می‌ره (مثل کارت دیتا پایین)
                Column(
                    modifier = Modifier
                        .zIndex(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // ───── هدر: لوگو + نام + تنظیمات ─────
                    Row(
                        modifier = Modifier.fillMaxWidth().entrance(entranceHeader),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f, fill = false), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_fox_logo),
                                contentDescription = null,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = c.textPrimary)) { append("NOOR ") }
                                        withStyle(SpanStyle(color = c.accent)) { append("VPN") }
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = tr("Secure & Private"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.textSecondary,
                                    letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // کلید خورشید/ماه: فقط برای تم‌های لایت/دارک‌دار و وقتی از تنظیمات خاموشش نکرده باشن
                            val systemDark = isSystemInDarkTheme()
                            if (themeController.showHomeToggle && themeController.palette.supportsLightDark) {
                                val isDarkNow = themeController.resolveDark(systemDark)
                                ThemeToggleButton(
                                    isDark = isDarkNow,
                                    c = c,
                                    onClick = {
                                        themeController.set(if (isDarkNow) ThemeMode.LIGHT else ThemeMode.DARK)
                                    },
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            if (headerMode != HeaderMode.NONE) UpgradeHeaderButton(
                                c = c, mode = headerMode, discPct = headerDisc, slotEmoji = slot?.first ?: "", iconKey = planCfg.hi, fillMode = planCfg.hfill, badge = planCfg.hbadge, badgeText = planCfg.hbtxt, anim = planCfg.hanim,
                                tip = if (tipOpen) tr("Get more data here") else null,
                                onClick = {
                                    if (headerMode == HeaderMode.HEART || headerMode == HeaderMode.CUSTOM) {
                                        val d = if (headerMode == HeaderMode.CUSTOM) slot?.second.orEmpty() else planCfg.contacts.donate
                                        when {
                                            d.isBlank() || d == "plans" -> onOpenPlans()
                                            d == "invite" -> showRefHome = true
                                            d.startsWith("http") || d.startsWith("tg:") -> runCatching { uriHandler.openUri(d) }
                                            else -> copyText(app, d, tr("Copied"))
                                        }
                                    } else {
                                        tipOpen = false
                                        onOpenPlans()
                                    }
                                },
                            )
                            if (headerMode != HeaderMode.NONE) Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(c.card)
                                    .border(1.dp, c.cardBorder, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = tr("Settings"),
                                    tint = c.textPrimary.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }


                    Spacer(Modifier.height(10.dp))

                    AnimatedVisibility(
                        visible = homeBanners.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                    ) {
                        Column {
                            BannerCarousel(homeBanners, c)
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    // ───── کارت اصلی: وضعیت، تایمر، ترافیک، سرور ─────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .entrance(entranceMain)
                            .foxCard(c, 28.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(
                                                // قطع: خاکستری · در حال اتصال: نارنجی · وصل: سبز
                                                when (state) {
                                                    ConnectionState.DISCONNECTED -> c.textSecondary.copy(alpha = 0.45f)
                                                    ConnectionState.CONNECTING -> statusColors.connecting
                                                    ConnectionState.CONNECTED -> if (reconnecting) statusColors.connecting else statusColors.connected
                                                }
                                            )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Crossfade(targetState = state to reconnecting, animationSpec = tween(300), label = "status-label") { (st, again) ->
                                        Text(
                                            text = when (st) {
                                                ConnectionState.CONNECTED -> if (again) tr("RECONNECTING…") else tr("CONNECTED")
                                                ConnectionState.CONNECTING -> tr("CONNECTING…")
                                                ConnectionState.DISCONNECTED -> if (block != null) tr("LOCKED") else tr("READY TO CONNECT")
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium,
                                            letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp,
                                            color = c.textSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                // تایمر بزرگ
                                // وقتی وصل نیست کم‌رنگ می‌شه و موقع اتصال نرم پررنگ می‌شه
                                val timerColor by animateColorAsState(
                                    targetValue = if (state == ConnectionState.CONNECTED) c.textPrimary
                                    else c.textPrimary.copy(alpha = 0.45f),
                                    animationSpec = tween(450),
                                    label = "timer-color",
                                )
                                TimerText(elapsed = { elapsedSeconds }, color = timerColor)
                            }

                            // پینگ (بعد از اتصال اندازه‌گیری می‌شه؛ قبلش خاکستری "---")
                            PingPill(
                                pingMs = ping,
                                color = pingColor,
                                busy = pingBusy,
                                // فقط وقتی وصله: لرزش ریز + سنجش دوباره‌ی پینگ
                                onClick = if (state == ConnectionState.CONNECTED && !pingBusy) {
                                    {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        pingBusy = true
                                        pingRefreshTick++
                                    }
                                } else null,
                            )
                        }

                        // سرعت لحظه‌ای + مصرف کل (دانلود و آپلود کنار هم در یک باکس)
                        TrafficCard(c = c, traffic = trafficState, connected = state == ConnectionState.CONNECTED)

                        // سطر کشور / IP سرور + دکمه‌ی تغییر سرور
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .foxCard(c, 18.dp, color = c.innerCard.copy(alpha = 0.6f))
                                .clickable(onClick = onOpenServers)
                                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isIranShown = shownCountry.equals("IR", ignoreCase = true)
                            val shownCountryName = remember(shownCountry) { countryDisplayName(shownCountry) }
                            val locationTitle = when {
                                isIranShown -> tr("Iran")
                                shownCountryName != null -> shownCountryName
                                state == ConnectionState.CONNECTING -> tr("Connecting…")
                                else -> tr("Location")
                            }
                            Box(
                                modifier = Modifier.size(width = 52.dp, height = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // با عوض شدن کشور، پرچم نرم جایگزین می‌شه (به‌جای پرش ناگهانی)
                                AnimatedContent(
                                    targetState = shownCountry,
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                    transitionSpec = {
                                        // قبلی زود و آرام محو می‌شه، جدید از همان وسط نرم بزرگ می‌شه
                                        (fadeIn(tween(380, delayMillis = 120)) + scaleIn(tween(420, delayMillis = 120, easing = FastOutSlowInEasing), initialScale = 0.7f)) togetherWith
                                            (fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.85f))
                                    },
                                    label = "flag",
                                ) { code ->
                                    // هر پرچم همیشه وسط قاب خودش؛ وگرنه موقع محو‌شدن، پرچم باریک‌تر به چپ می‌چسبید
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    val isIran = code.equals("IR", ignoreCase = true)
                                    val emoji = flagEmoji(code)
                                    when {
                                        isIran -> Image(
                                            painter = painterResource(id = R.drawable.ic_flag_lion_sun),
                                            contentDescription = tr("Iran flag"),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        emoji != null -> Text(text = emoji, fontSize = 30.sp)
                                        else -> Icon(
                                            imageVector = Icons.Filled.Public,
                                            contentDescription = tr("Server location"),
                                            tint = if (state == ConnectionState.CONNECTED) c.accent else c.textSecondary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state == ConnectionState.DISCONNECTED) tr("YOUR LOCATION") else tr("SERVER LOCATION"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp,
                                    color = c.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Crossfade(targetState = locationTitle, animationSpec = tween(350), label = "location-title") { title ->
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = c.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Crossfade(targetState = ipAddress, animationSpec = tween(350), label = "ip-address") { ip ->
                                    Text(
                                        text = trf("IP  %s", ip),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            ChangeServerButton(c = c, onClick = onOpenServers)
                        }
                    }

                    // ───── راهنمای اینترنت ضعیف/قطع (هوشمند؛ فقط وقتی مشکل از اینترنت گوشی باشه) ─────
                    AnimatedVisibility(
                        visible = netIssue != com.vauth.foxyvpn.vpn.NetIssue.NONE,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        var shownIssue by remember { mutableStateOf(netIssue) }
                        if (netIssue != com.vauth.foxyvpn.vpn.NetIssue.NONE) shownIssue = netIssue
                        Column {
                            Spacer(Modifier.height(10.dp))
                            NetHintBanner(shownIssue, state == ConnectionState.CONNECTED, statusColors.connecting)
                        }
                    }

                    // ───── دلیل خطا / هشدار اتصال (فقط وقتی هست) ─────
                    AnimatedVisibility(
                        visible = visibleError != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        // آخرین متن رو نگه می‌داریم تا موقع محو شدن، متن نپره
                        var shown by remember { mutableStateOf("") }
                        if (visibleError != null) shown = visibleError
                        Column {
                            Spacer(Modifier.height(10.dp))
                            ErrorBanner(message = shown, onDismiss = { dismissedError = lastError }, onDiagnose = { showDiag = true })
                        }
                    }
                }

                // ───── دکمه بزرگ اتصال با هاله؛ اندازه‌اش با فضای خالی تنظیم می‌شه ─────
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    val buttonArea = minOf(maxWidth, maxHeight, 270.dp)
                    ConnectButton(
                        size = buttonArea,
                        ringColor = ringColor,
                        scale = scale,
                        connected = state != ConnectionState.DISCONNECTED,
                        labelColor = if (state == ConnectionState.DISCONNECTED && block == null) c.accentText else ringColor,
                        c = c,
                        onClick = {
                            hapticPress(view)
                            if (state == ConnectionState.DISCONNECTED) {
                                if (block != null) onOpenPlans() else onRequestConnect()
                            } else {
                                onDisconnect()
                            }
                        },
                        connecting = state == ConnectionState.CONNECTING,
                        animate = isForeground,
                        entryPop = buttonPop,
                        entryBurst = buttonBurst,
                        reconnecting = reconnecting,
                        connectBurst = connectBurst.asState(),
                    )
                }

                // ───── پنل پایین: Data remaining (چسبیده به لبه‌ی پایین) ─────
                if (monOn) DataRemainingCard(
                    remainingGb = dataRemainingGb,
                    totalGb = dataTotalGb,
                    unlimited = dataUnlimited,
                    planLabel = planLabel,
                    onPlanClick = onOpenPlans,
                    onCardClick = onOpenAccount,
                    dailyRemainingGb = dailyRemainingGb,
                    dailyTotalGb = dailyTotalGb,
                    daysLeft = daysLeftCard,
                    note = if (useLicense) null else licenseNote,
                    c = c,
                    lowColor = statusColors.connecting,
                    criticalColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp + padding.calculateBottomPadding()).entrance(entranceData),
                    showUpgrade = !isAdmin && license?.plan != "vip",
                    onUpgrade = onOpenPlans,
                )
            }
            fxPlaying?.let { fx -> com.vauth.foxyvpn.ui.components.FxOverlay(fx, onDone = { fxPlaying = null }) }
        }
    }
}

// ───────────────────────── کامپوننت‌ها ─────────────────────────

@Composable
private fun ConnectButton(
    size: Dp,
    ringColor: Color,
    scale: State<Float>,
    connected: Boolean,
    labelColor: Color,
    c: FoxExtras,
    onClick: () -> Unit,
    connecting: Boolean = false,
    animate: Boolean = true,
    entryPop: State<Float>,
    entryBurst: State<Float>,
    reconnecting: Boolean = false,
    connectBurst: State<Float>,
) {
    // همه‌ی اندازه‌ها نسبت به size هستن (نسبت‌ها همون طراحی قبلی با size = 250)
    val buttonSize = size * 0.824f
    val logoTint = c.accent
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                // ورود فنری: از کوچیک و محو شروع می‌شه و کمی بزرگ‌تر از اندازه‌ی نهایی می‌پره و می‌شینه
                val p = entryPop.value
                val sc = 0.55f + 0.45f * p
                scaleX = sc
                scaleY = sc
                alpha = (p * 2f).coerceIn(0f, 1f)
            },
        contentAlignment = Alignment.Center
    ) {
        // حلقه‌های هاله بیرونی
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ringColor.copy(alpha = 0.14f), ringColor.copy(alpha = 0.03f))
                    )
                )
                .border(1.dp, ringColor.copy(alpha = 0.12f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(size * 0.912f)
                .clip(CircleShape)
                .background(ringColor.copy(alpha = 0.07f))
                .border(1.dp, ringColor.copy(alpha = 0.18f), CircleShape)
        )

        Box(
            modifier = Modifier.size(size).graphicsLayer { val k = scale.value; scaleX = k; scaleY = k },
            contentAlignment = Alignment.Center,
        ) {
            // انیمیشن‌های ریز: فقط وقتی لازمه و برنامه جلوی چشمه ساخته می‌شن (مصرف باتری ~صفر در حالت قطع)
            if (animate && connecting) {
                // در حال اتصال: ضربان تندتر و کوتاه‌تر (دوره‌ی ۱ ثانیه، دامنه‌ی کم)
                PulseRing(
                    size = buttonSize,
                    maxScale = 1.12f * size.value / buttonSize.value,
                    color = ringColor,
                    period = 1000,
                    peakAlpha = 0.6f,
                )
            } else if (animate && connected) {
                // وصل: ضربان نرم و آروم و پخش‌تر
                PulseRing(size = buttonSize, maxScale = 1.3f * size.value / buttonSize.value, color = ringColor)
            }

            // حلقه‌ی ورود: فقط یک‌بار موقع باز شدن برنامه از لبه‌ی دکمه پخش می‌شه و محو می‌شه
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .graphicsLayer {
                        val p = entryBurst.value
                        if (p <= 0f || p >= 1f) {
                            alpha = 0f
                        } else {
                            val sc = 1f + 0.9f * p
                            scaleX = sc
                            scaleY = sc
                            alpha = (1f - p) * 0.55f
                        }
                    }
                    .border(2.dp, ringColor, CircleShape)
            )

            // موج وصل شدن: یک بار از لبه‌ی دکمه پخش و محو می‌شه
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .graphicsLayer {
                        val p = connectBurst.value
                        if (p <= 0f || p >= 1f) {
                            alpha = 0f
                        } else {
                            val sc = 1f + 0.45f * p
                            scaleX = sc
                            scaleY = sc
                            alpha = (1f - p) * 0.85f
                        }
                    }
                    .border(3.dp, ringColor, CircleShape)
            )

            // دکمه اصلی
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .softGlow(ringColor, spread = 24f, strength = 0.30f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(c.buttonFillCenter, c.buttonFillEdge))
                    )
                    .border(
                        width = 4.dp,
                        brush = Brush.linearGradient(listOf(c.accentLight, ringColor)),
                        shape = CircleShape
                    )
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // خورشید: خاموش = خاکستری و پایین؛ وصل = طلایی و بالا
                    val lit = animateFloatAsState(
                        targetValue = if (connected && !reconnecting) 1f else if (connecting || reconnecting) 0.55f else 0f,
                        animationSpec = tween(900, easing = FastOutSlowInEasing),
                        label = "sun",
                    )
                    val sunDescription = when {
                        connecting -> tr("Connecting…")
                        connected -> tr("Disconnect")
                        else -> tr("Connect")
                    }
                    Image(
                        // روی تم روشن نسخه‌ی بدون هاله‌ی تیره
                        painter = painterResource(
                            id = if (c.bgTop.luminance() < 0.5f) R.drawable.ic_noor_sun else R.drawable.ic_noor_sun_light,
                        ),
                        contentDescription = sunDescription,
                        colorFilter = sunFilter(lit.value, dim = if (c.bgTop.luminance() < 0.5f) 0.85f else 0.55f),
                        modifier = Modifier
                            .size(width = size * 0.56f, height = size * 0.352f)
                            .graphicsLayer {
                                val l = lit.value
                                alpha = 0.9f + 0.1f * l
                                translationY = (1f - l) * this.size.height * 0.12f
                                val k = 0.86f + 0.14f * l
                                scaleX = k
                                scaleY = k
                            },
                    )
                    Spacer(Modifier.height(size * 0.056f))
                    val label = when {
                        connecting -> tr("CONNECTING…")
                        connected -> tr("DISCONNECT")
                        else -> tr("CONNECT")
                    }
                    // اگر باز هم جا نشد (فونت یا زبان دیگر)، خودش کوچک می‌شود
                    var fit by remember(label) { mutableStateOf(1f) }
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        onTextLayout = { if (it.didOverflowWidth && fit > 0.6f) fit *= 0.92f },
                        modifier = Modifier.width(size * 0.6f),
                        fontSize = with(density) { (size * 0.064f * fit).toSp() },
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else with(density) { (size * 0.006f * fit).toSp() },
                        color = labelColor
                    )
                }
            }

            // قوس چرخان دور دکمه، فقط موقع وصل شدن / وصل شدن دوباره
            if (animate && (connecting || reconnecting)) ConnectingArc(size = size * 0.868f, color = ringColor)
        }
    }
}

/** lit=0 خاکستریِ پررنگ (روی تم روشن تیره‌تر تا محو نشود)، lit=1 رنگ اصلی خورشید. */
private fun sunFilter(lit: Float, dim: Float): androidx.compose.ui.graphics.ColorFilter {
    val m = FloatArray(20)
    val luma = floatArrayOf(0.213f, 0.715f, 0.072f)
    for (row in 0..2) for (col in 0..2) {
        m[row * 5 + col] = (1f - lit) * dim * luma[col] + if (row == col) lit else 0f
    }
    m[18] = 1f
    return androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix(m))
}

@Composable
private fun ConnectingArc(size: Dp, color: Color) {
    val spin = rememberInfiniteTransition(label = "arc").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = androidx.compose.animation.core.LinearEasing), RepeatMode.Restart),
        label = "arc-angle",
    )
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(size).graphicsLayer { rotationZ = spin.value },
    ) {
        drawArc(
            brush = Brush.sweepGradient(0f to Color.Transparent, 0.28f to color, 1f to color),
            startAngle = 0f,
            sweepAngle = 100f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
    }
}

/**
 * موج‌های ضربان: از لبه‌ی دکمه شروع می‌شن، از هاله‌ی بیرونی هم رد می‌شن و آروم محو می‌شن.
 * دو موج با فاصله‌ی نیم‌دوره پشت هم می‌آن تا پیوسته و پخش‌تر دیده بشه.
 */
@Composable
private fun PulseRing(size: Dp, maxScale: Float, color: Color, period: Int = 3200, peakAlpha: Float = 0.5f) {
    val transition = rememberInfiniteTransition(label = "pulse-ring")
    val first = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(period, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "pulse-progress-1",
    )
    val second = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(period, easing = LinearOutSlowInEasing),
            RepeatMode.Restart,
            initialStartOffset = StartOffset(period / 2, StartOffsetType.FastForward),
        ),
        label = "pulse-progress-2",
    )
    listOf(first, second).forEach { p ->
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val t = p.value
                    val sc = 1f + (maxScale - 1f) * t
                    scaleX = sc
                    scaleY = sc
                    alpha = peakAlpha * (1f - t) * (1f - t * 0.3f)
                }
                .border(2.dp, color, CircleShape),
        )
    }
}

/** کلید لایت/دارک: آیکن خورشید و ماه با چرخش و محو/بزرگ‌شدن عوض می‌شن. */
@Composable
private fun ThemeToggleButton(isDark: Boolean, c: FoxExtras, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (isDark) 360f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "theme-toggle-rotation",
    )
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(c.card)
            .border(1.dp, c.cardBorder, CircleShape)
    ) {
        AnimatedContent(
            targetState = isDark,
            transitionSpec = {
                (fadeIn(tween(240, delayMillis = 90)) + scaleIn(tween(240, delayMillis = 90), initialScale = 0.3f)) togetherWith
                    (fadeOut(tween(110)) + scaleOut(tween(110), targetScale = 0.3f))
            },
            label = "theme-toggle-icon",
        ) { dark ->
            Icon(
                imageVector = if (dark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                contentDescription = if (dark) tr("Light") else tr("Dark"),
                tint = c.accentText,
                modifier = Modifier.graphicsLayer { rotationZ = rotation },
            )
        }
    }
}

@Composable
private fun SpeedCard(
    modifier: Modifier,
    colors: FoxExtras,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
) {
    Row(
        modifier = modifier
            .foxCard(colors, 20.dp, color = colors.innerCard.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .border(2.dp, iconColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp,
                color = colors.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun IconBubble(icon: androidx.compose.ui.graphics.vector.ImageVector, c: FoxExtras) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(c.accent.copy(alpha = 0.10f))
            .border(1.dp, c.cardBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.accent,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** میله‌های سیگنال؛ level = تعداد میله‌های روشن (۰ تا ۳). */
@Composable
private fun SignalBars(
    color: Color,
    level: Int = 3,
    heights: List<Dp> = listOf(10.dp, 16.dp, 22.dp),
    barWidth: Dp = 5.dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.forEachIndexed { index, h ->
            Box(
                modifier = Modifier
                    .size(width = barWidth, height = h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < level) color else color.copy(alpha = 0.25f))
            )
        }
    }
}

/** لرزش‌های ریز: فشردن دکمه / اتصال موفق / خطا. اگه کاربر لرزش لمسی سیستم رو خاموش کرده باشه، اتفاقی نمی‌افته. */
private fun hapticPress(view: android.view.View) {
    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
}

private fun hapticSuccess(view: android.view.View) {
    view.performHapticFeedback(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK,
    )
}

private fun hapticError(view: android.view.View) {
    view.performHapticFeedback(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS,
    )
}

/** نوار دلیل خطا / هشدار اتصال زیر کارت اصلی؛ با ضربه روی ✕ بسته می‌شه. */
/** نوار راهنمای «اینترنت گوشی»؛ رنگ نارنجیِ آروم، بدون دکمه‌ی بستن (خودش با درست شدن اینترنت می‌ره). */
@Composable
private fun NetHintBanner(issue: com.vauth.foxyvpn.vpn.NetIssue, connected: Boolean, tone: Color) {
    val c = LocalFoxExtras.current
    val (icon, text) = when (issue) {
        com.vauth.foxyvpn.vpn.NetIssue.AIRPLANE -> Icons.Filled.AirplanemodeActive to tr("Airplane mode is on. Turn it off to connect.")
        com.vauth.foxyvpn.vpn.NetIssue.OFFLINE -> Icons.Filled.WifiOff to
            if (connected) tr("Internet connection lost. Waiting for it to come back…") else tr("No internet connection. Check your mobile data or Wi-Fi.")
        com.vauth.foxyvpn.vpn.NetIssue.NO_INTERNET -> Icons.Filled.WifiOff to tr("Your network is connected but has no internet access. Switch networks or check your data plan.")
        com.vauth.foxyvpn.vpn.NetIssue.WEAK_WIFI -> Icons.Filled.NetworkCheck to tr("Wi-Fi signal is weak. Move closer to the router.")
        com.vauth.foxyvpn.vpn.NetIssue.UNSTABLE -> Icons.Filled.SignalCellularAlt to tr("Your internet keeps dropping — the signal may be weak. Please try again in a few moments.")
        else -> Icons.Filled.NetworkCheck to tr("Connecting is taking longer than usual. Your signal may be weak — please wait a few moments.")
    }
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tone.copy(alpha = 0.12f))
            .border(1.dp, tone.copy(alpha = 0.40f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tone, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ErrorBanner(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier, onDiagnose: (() -> Unit)? = null) {
    val tone = MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(16.dp)
    val c = LocalFoxExtras.current
    val bannerCtx = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable { com.vauth.foxyvpn.data.ConnectTrace.copy(bannerCtx) }
            .background(tone.copy(alpha = 0.12f))
            .border(1.dp, tone.copy(alpha = 0.35f), shape)
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = tone, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = c.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (onDiagnose != null) TextButton(onClick = onDiagnose, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text(tr("Check"), color = c.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.Close, contentDescription = tr("Dismiss"), tint = c.textSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

/** قرص پینگ: عدد + میله‌های سیگنال؛ رنگ مثل لیست سرورها (سبز / نارنجی / قرمز). بدون عدد: خاکستری و "---". */
@Composable
private fun PingPill(
    pingMs: Int?,
    color: Color,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    val level = pingMs?.let { PingUtil.level(it) } ?: 0
    val contentAlpha by animateFloatAsState(targetValue = if (busy) 0.5f else 1f, label = "ping-busy")
    Row(
        modifier = modifier
            .widthIn(min = 104.dp)
            .alpha(contentAlpha)
            .clip(shape)
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.35f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SignalBars(color = color, level = level)
        Spacer(Modifier.width(8.dp))
        if (pingMs != null) {
            Text(
                text = pingMs.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                maxLines = 1
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = "ms",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = color.copy(alpha = 0.85f),
                maxLines = 1
            )
        } else {
            Text(
                text = "---",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp,
                color = color,
                maxLines = 1
            )
        }
    }
}

/** باکس ترافیک: دانلود و آپلود کنار هم؛ هرکدام سرعت لحظه‌ای + مصرف کل از شروع اتصال. */
@Composable
private fun TrafficCard(c: FoxExtras, traffic: State<TrafficState>, connected: Boolean) {
    val t = traffic.value
    // مثل تایمر: وقتی وصل نیست اعداد سرعت کم‌رنگ‌ان و موقع اتصال نرم پررنگ می‌شن
    val numberColor by animateColorAsState(
        targetValue = if (connected) c.textPrimary else c.textPrimary.copy(alpha = 0.45f),
        animationSpec = tween(450),
        label = "traffic-number-color",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .foxCard(c, 20.dp, color = c.innerCard.copy(alpha = 0.6f))
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrafficColumn(
            modifier = Modifier.weight(1f),
            c = c,
            label = tr("DOWNLOAD"),
            icon = Icons.Filled.ArrowDownward,
            tint = c.download,
            speedBytes = t.downloadSpeed.toLong(),
            active = connected && t.downloadSpeed > 0,
            connected = connected,
            down = true,
            numberColor = numberColor,
            total = formatBytes(t.totalDownload),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(54.dp)
                .background(c.cardBorder)
        )
        TrafficColumn(
            modifier = Modifier.weight(1f),
            c = c,
            label = tr("UPLOAD"),
            icon = Icons.Filled.ArrowUpward,
            tint = c.upload,
            speedBytes = t.uploadSpeed.toLong(),
            active = connected && t.uploadSpeed > 0,
            connected = connected,
            down = false,
            numberColor = numberColor,
            total = formatBytes(t.totalUpload),
        )
    }
}

@Composable
private fun TrafficColumn(
    modifier: Modifier,
    c: FoxExtras,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    speedBytes: Long,
    active: Boolean,
    connected: Boolean,
    down: Boolean,
    numberColor: Color,
    total: String,
) {
    Column(modifier = modifier.padding(horizontal = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FlowArrow(icon = icon, tint = tint, down = down, active = active)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 1.sp,
                color = c.textSecondary,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(4.dp))
        SmoothSpeedText(speedBytes = speedBytes, color = numberColor, active = active, tint = tint)
        ActivityMeter(speedBytes = speedBytes, connected = connected, tint = tint, track = c.cardBorder)
        Spacer(Modifier.height(4.dp))
        Text(
            text = trf("Total  %s", total),
            fontSize = 12.sp,
            color = c.textSecondary,
            maxLines = 1
        )
    }
}

/** فلش دانلود/آپلود: وقتی داده در جریانه، فلش از داخل حباب «رد می‌شه» (فقط alpha/translation؛ بدون recompose). */
@Composable
private fun FlowArrow(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, down: Boolean, active: Boolean) {
    Box(
        modifier = Modifier.size(22.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        if (active) {
            val ph by rememberInfiniteTransition(label = "flow").animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(tween(1100, easing = androidx.compose.animation.core.LinearEasing)),
                label = "flow-phase",
            )
            Icon(
                imageVector = icon, contentDescription = null, tint = tint,
                modifier = Modifier.size(14.dp).graphicsLayer {
                    val dir = if (down) 1f else -1f
                    translationY = dir * (ph - 0.5f) * 14.dp.toPx()
                    val k = 1f - (2f * kotlin.math.abs(ph - 0.5f)).let { it * it }
                    alpha = k.coerceIn(0.1f, 1f)
                },
            )
        } else {
            Icon(imageVector = icon, contentDescription = null, tint = tint.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
        }
    }
}

/**
 * نوار نازک فعالیت زیر سرعت (مقیاس لگاریتمی؛ ~۰ تا ۲۰ MB/s).
 * وصل باشی و ترافیک نباشه هم یه ته‌رنگ کم‌رنگ پیداست (خالی دیده نمی‌شه)؛ قطع باشی نوار خیلی کم‌رنگ و خالیه.
 */
@Composable
private fun ActivityMeter(speedBytes: Long, connected: Boolean, tint: Color, track: Color) {
    val live = (kotlin.math.ln(1.0 + speedBytes / 1024.0) / kotlin.math.ln(1.0 + 20480.0)).toFloat().coerceIn(0f, 1f)
    val target = if (connected) maxOf(live, 0.06f) else 0f
    val f by animateFloatAsState(target, tween(450, easing = FastOutSlowInEasing), label = "meter")
    val a by animateFloatAsState(if (connected) 1f else 0.5f, tween(450), label = "meter-a")
    Spacer(Modifier.height(5.dp))
    Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(track.copy(alpha = 0.6f * a))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(f).clip(RoundedCornerShape(2.dp)).background(tint.copy(alpha = if (speedBytes > 0) 1f else 0.45f)))
    }
}

/** دکمه‌ی تغییر سرور کنار سطر کشور. */
@Composable
private fun ChangeServerButton(c: FoxExtras, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .softGlowShape(shape, c.accent, spread = 6f, strength = 0.30f)
            .clip(shape)
            .background(Brush.linearGradient(listOf(c.accent, c.accent.copy(alpha = 0.82f))))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.SwapHoriz,
            contentDescription = tr("Change server"),
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = tr("CHANGE"),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = if (com.vauth.foxyvpn.i18n.Lang.isFa) 0.sp else 0.8.sp,
            color = Color.White,
            maxLines = 1
        )
    }
}

/**
 * پنل «Data remaining»: چسبیده به لبه‌ی پایین صفحه، با درصد، خط پیشرفت و مصرف/کل.
 * خط و متن هم‌رنگ و هماهنگ‌اند: رنگ تم، و با کم شدن دیتا (≤۲۰٪ زرد، ≤۱۰٪ قرمز).
 * [bottomInset] فاصله‌ی نوار ناوبری سیستمه تا پنل زیرش ادامه پیدا کنه و فاصله‌ای نمونه.
 */
@Composable
private fun DataRemainingCard(
    remainingGb: Double?,
    totalGb: Double,
    unlimited: Boolean = false,
    planLabel: String? = null,
    onPlanClick: () -> Unit = {},
    onCardClick: () -> Unit = {},
    dailyRemainingGb: Double? = null,
    dailyTotalGb: Double = 0.0,
    daysLeft: Long? = null,
    note: String? = null,
    c: FoxExtras,
    lowColor: Color,
    criticalColor: Color,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
    showUpgrade: Boolean = false,
    onUpgrade: () -> Unit = {},
) {
    fun toneFor(f: Float, none: Boolean) = when {
        none -> c.accent
        f <= 0.10f -> criticalColor
        f <= 0.20f -> lowColor
        else -> c.accent
    }
    val fraction = if (unlimited) 1f
    else if (remainingGb == null || totalGb <= 0.0) 0f
    else (remainingGb / totalGb).coerceIn(0.0, 1.0).toFloat()
    val animatedFraction by animateFloatAsState(fraction, tween(900, easing = FastOutSlowInEasing), label = "data-fraction")
    val animatedTone by animateColorAsState(toneFor(fraction, unlimited || remainingGb == null), label = "data-tone")

    val dailyFraction = if (dailyRemainingGb != null && dailyTotalGb > 0.0) (dailyRemainingGb / dailyTotalGb).coerceIn(0.0, 1.0).toFloat() else null
    val animatedDaily by animateFloatAsState(dailyFraction ?: 0f, tween(900, easing = FastOutSlowInEasing), label = "daily-fraction")
    val dailyTone by animateColorAsState(toneFor(dailyFraction ?: 1f, dailyFraction == null), label = "daily-tone")

    // عدد هم همراه نوار از صفر بالا می‌ره؛ در حالت پایدار دقیقاً همون remainingGb می‌مونه
    val shownRemaining = remainingGb?.let { r -> if (fraction > 0f) r * (animatedFraction / fraction).coerceIn(0f, 1.5f) else r }
    val valueText = when {
        unlimited -> tr("Unlimited")
        remainingGb == null -> "--"
        else -> trf("%.1f GB left", shownRemaining ?: remainingGb)
    }
    val percentText = when {
        unlimited -> "∞"
        remainingGb == null -> "--%"
        else -> "${(animatedFraction * 100).roundToInt()}%"
    }

    val shape = RoundedCornerShape(28.dp)
    val pillShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .softGlowShape(shape, c.accent, spread = 14f, strength = 0.14f)
            .clip(shape)
            .background(c.card)
            .border(1.dp, c.cardBorder, shape)
            .clickable(onClick = onCardClick)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(Icons.Filled.DataUsage, c)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tr("Data remaining"), style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                Text(text = valueText, fontSize = 20.sp, fontWeight = FontWeight.Black, color = animatedTone, maxLines = 1)
            }
            if (planLabel != null) {
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(c.accent.copy(alpha = 0.14f))
                        .border(1.dp, c.accent.copy(alpha = 0.35f), pillShape)
                        .clickable(onClick = onPlanClick)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        when (planLabel.lowercase()) { "free" -> Icons.Filled.CardGiftcard; "max" -> Icons.Filled.Bolt; "vip" -> Icons.Filled.Diamond; "pro" -> Icons.Filled.Star; else -> Icons.Filled.WorkspacePremium },
                        contentDescription = null, tint = c.accent, modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(text = planLabel, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = c.accent, maxLines = 1)
                }
                Spacer(Modifier.width(8.dp))
            }
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(animatedTone.copy(alpha = 0.14f))
                    .border(1.dp, animatedTone.copy(alpha = 0.35f), pillShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = percentText, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = animatedTone, maxLines = 1)
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(animatedTone.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(animatedTone.copy(alpha = 0.55f), animatedTone)))
            )
        }

        // امروز (سقف روزانه) + روزهای باقی‌مانده؛ جای «کل/مصرف‌شده»ی قبلی
        if (dailyFraction != null || daysLeft != null) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (dailyFraction != null && dailyRemainingGb != null) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trf("Today: %.1f GB left", dailyRemainingGb),
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = dailyTone, maxLines = 1,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.fillMaxWidth(0.92f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(dailyTone.copy(alpha = 0.15f))) {
                            Box(
                                Modifier.fillMaxHeight().fillMaxWidth(animatedDaily).clip(RoundedCornerShape(3.dp))
                                    .background(Brush.horizontalGradient(listOf(dailyTone.copy(alpha = 0.55f), dailyTone)))
                            )
                        }
                    }
                } else Spacer(Modifier.weight(1f))
                if (daysLeft != null) {
                    Spacer(Modifier.width(12.dp))
                    Row(
                        modifier = Modifier.clip(pillShape).background(c.innerCard).padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (daysLeft == 1L) tr("1 day left") else trf("%d days left", daysLeft),
                            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary, maxLines = 1,
                        )
                    }
                }
            }
        }

        val lowData = !unlimited && remainingGb != null && (fraction <= 0.2f || (dailyFraction != null && dailyFraction <= 0.2f))
        AnimatedVisibility(visible = showUpgrade && lowData, enter = fadeIn() + expandVertically()) {
            val ctaShape = RoundedCornerShape(16.dp)
            val onAcc = if (c.accent.luminance() > 0.3f) Color(0xFF3A1F00) else Color.White
            Row(
                modifier = Modifier.fillMaxWidth().clip(ctaShape).background(animatedTone.copy(alpha = 0.12f))
                    .border(1.dp, animatedTone.copy(alpha = 0.4f), ctaShape).padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr("Running low — get more data"), modifier = Modifier.weight(1f),
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary,
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(c.accentLight, c.accent)))
                        .clickable(onClick = onUpgrade).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.WorkspacePremium, null, tint = onAcc, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Upgrade"), fontSize = 14.sp, fontWeight = FontWeight.Black, color = onAcc)
                }
            }
        }
        if (note != null) {
            Text(text = note, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = c.textPrimary)
        }
    }
}

private enum class HeaderMode { UPGRADE, HEART, CUSTOM, CALM, NONE }

/**
 * دکمه‌ی گرد بالای صفحه (کنار تنظیمات):
 *  UPGRADE = تاج + هاله‌ی ضربان‌دار + نقطه‌ی قرمز (+ نشان تخفیف) ← صفحه‌ی پلن‌ها
 *  INVITE  = هدیه ← دعوت دوستان (اگه صاحب برنامه از ربات انتخاب کرده باشه)
 *  DONATE  = قلب ← حمایت/دونیت (اگه صاحب برنامه از ربات انتخاب کرده باشه)
 *  CALM    = تاج ثابت و ساکت ← صفحه‌ی پلن‌ها
 * انیمیشن فقط تو حالت UPGRADE ساخته می‌شه (در بقیه‌ی حالت‌ها مصرف باتری صفر).
 */
@Composable
private fun UpgradeHeaderButton(c: FoxExtras, mode: HeaderMode, discPct: Int, tip: String?, slotEmoji: String = "", iconKey: String = "heart", fillMode: String = "keep", badge: String = "theme", badgeText: String = "", anim: String = "normal", onClick: () -> Unit) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val ctxH = androidx.compose.ui.platform.LocalContext.current
    // حالت «پر/خالی»: خطی و بی‌رنگ؛ با لمس پر و هم‌رنگ تم (keep = می‌مونه · flash = لحظه‌ای)
    val fillId = if (mode == HeaderMode.CUSTOM) slotEmoji else iconKey
    val fprefs = remember { ctxH.getSharedPreferences("foxvpn_hints", android.content.Context.MODE_PRIVATE) }
    var filled by remember(fillId, fillMode) { mutableStateOf(fillMode == "keep" && fprefs.getBoolean("hdr_fill_$fillId", false)) }
    LaunchedEffect(filled, fillMode) { if (filled && fillMode != "keep") { delay(1400); filled = false } }
    val pop by androidx.compose.animation.core.animateFloatAsState(if (filled) 1.12f else 1f, androidx.compose.animation.core.spring(0.7f, 220f), label = "hdr-pop")
    val iconTint by animateColorAsState(if (filled) c.accent else c.textSecondary.copy(alpha = 0.85f), tween(650), label = "hdr-tint")
    // zIndex منفی + دامنه‌ی کوچک: هاله هیچ‌وقت روی دکمه‌های کناری (تنظیمات/تم) نمی‌افته و اگر برسه زیرشان می‌رود
    Box(modifier = Modifier.size(42.dp).zIndex(-1f), contentAlignment = Alignment.Center) {
        if (mode == HeaderMode.UPGRADE && anim != "off") {
            val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "upgrade-halo")
            val p = t.animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(tween(if (anim == "normal") 1800 else 2800, easing = androidx.compose.animation.core.LinearOutSlowInEasing)),
                label = "halo",
            )
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { val k = 1f + (if (anim == "normal") 0.55f else 0.42f) * p.value; scaleX = k; scaleY = k; alpha = (if (anim == "normal") 0.55f else 0.45f) * (1f - p.value) }
                    .border(2.dp, c.accent, CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(c.accentLight.copy(alpha = 0.30f), c.accent.copy(alpha = 0.16f))))
                .border(1.dp, c.accent.copy(alpha = if (filled) 0.7f else 0.45f), CircleShape)
                .clickable {
                    if (mode == HeaderMode.HEART || mode == HeaderMode.CUSTOM) { filled = true; if (fillMode == "keep") fprefs.edit().putBoolean("hdr_fill_$fillId", true).apply() }
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(targetState = mode to slotEmoji, animationSpec = tween(500), label = "hdr-ic") { (m, em) ->
                val key = if (m == HeaderMode.CUSTOM) em else iconKey
                val sz = Modifier.size(28.dp).graphicsLayer { scaleX = pop; scaleY = pop }
                if (m == HeaderMode.UPGRADE || m == HeaderMode.CALM) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.WorkspacePremium,
                        contentDescription = tr("Upgrade"), tint = c.accent, modifier = Modifier.size(28.dp),
                    )
                } else if (key.equals("logo", true)) {
                    Icon(painter = painterResource(id = R.drawable.ic_fox_mono), contentDescription = null, tint = iconTint, modifier = sz)
                } else {
                    val vec = com.vauth.foxyvpn.ui.components.HeaderIcons.vector(key, filled)
                    if (vec != null) Icon(imageVector = vec, contentDescription = tr("Support the project"), tint = iconTint, modifier = sz)
                    else Text(key, fontSize = 20.sp, modifier = Modifier.graphicsLayer { scaleX = pop; scaleY = pop; alpha = if (filled) 1f else 0.7f }) // ایموجی دلخواه
                }
            }
        }
        // نشان روی تاج (از ربات): نقطه‌ی قرمز · نقطه هم‌رنگ تم · درخشش · متن کوتاه · هیچ
        if (mode == HeaderMode.UPGRADE && discPct <= 0) {
            val tr = Modifier.align(Alignment.TopEnd).offset(x = 1.dp, y = (-1).dp)
            when (badge) {
                "none" -> {}
                "spark" -> Icon(
                    androidx.compose.material.icons.Icons.Filled.AutoAwesome, null, tint = c.accent,
                    modifier = tr.size(14.dp),
                )
                "text" -> Box(
                    tr.offset(x = 4.dp).clip(RoundedCornerShape(7.dp)).background(c.accent).border(1.dp, c.card, RoundedCornerShape(7.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) { Text(badgeText.ifBlank { "NEW" }, fontSize = 9.sp, fontWeight = FontWeight.Black, color = if (c.accent.luminance() > 0.3f) Color(0xFF3A1F00) else Color.White, maxLines = 1) }
                else -> Box(
                    tr.size(11.dp).clip(CircleShape)
                        .background(if (badge == "dot") MaterialTheme.colorScheme.error else c.accent)
                        .border(1.5.dp, c.card, CircleShape),
                )
            }
        }
        // نشان تخفیف
        if (mode == HeaderMode.UPGRADE && discPct > 0) {
            Box(
                Modifier.align(Alignment.BottomCenter).offset(y = 9.dp)
                    .clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.error)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) { Text("-$discPct%", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1) }
        }
        // راهنمای یک‌باره
        if (tip != null) {
            val dy = with(androidx.compose.ui.platform.LocalDensity.current) { 52.dp.roundToPx() }
            // dismissOnClickOutside=false: وگرنه پنجره‌ی پاپ‌آپ اولین لمسِ بیرون از خودش (از جمله خودِ دکمه) را می‌بلعد
            androidx.compose.ui.window.Popup(
                alignment = Alignment.TopEnd,
                offset = androidx.compose.ui.unit.IntOffset(0, dy),
                properties = androidx.compose.ui.window.PopupProperties(focusable = false, dismissOnClickOutside = false),
            ) {
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(c.accent).padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(tip, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (c.accent.luminance() > 0.3f) Color(0xFF3A1F00) else Color.White)
                }
            }
        }
    }
}

/** یک پیام وضعیت روی صفحه‌ی اصلی؛ [onClick] خالی یعنی فقط اطلاع‌رسانی. */
private class HomeBanner(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val text: String,
    val tone: androidx.compose.ui.graphics.Color,
    val onClick: (() -> Unit)?,
) {
    /** اگه > 0 باشه این نوار «آفر محدود» با شمارش معکوسه (epoch ثانیه‌ی پایان). */
    var offerEnd: Long = 0L
    /** عنوان کوچک نوار تایمردار (پیش‌فرض «آفر محدود»). */
    var promoLabel: String? = null
}

/** چند نوار به‌نوبت: هر ۵٫۵ ثانیه با اسلاید+محو عوض می‌شه؛ با کشیدن انگشت هم دستی عوض می‌شه؛ نقطه‌ها جای فعلی رو نشون می‌دن. */
@Composable
private fun BannerCarousel(items: List<HomeBanner>, c: FoxExtras) {
    if (items.isEmpty()) return
    var index by remember { mutableStateOf(0) }
    var touchTick by remember { mutableStateOf(0) }
    val cur = index.coerceIn(0, items.lastIndex)
    if (items.size > 1) {
        LaunchedEffect(items.size, touchTick, cur) {
            delay(5500)
            index = (cur + 1) % items.size
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = cur,
            transitionSpec = {
                val dir = if (targetState >= initialState) 1 else -1
                (androidx.compose.animation.slideInHorizontally(tween(380)) { it / 3 * dir } + fadeIn(tween(380))) togetherWith
                    (androidx.compose.animation.slideOutHorizontally(tween(280)) { -it / 3 * dir } + fadeOut(tween(240)))
            },
            // کلید pointerInput باید cur هم باشد؛ وگرنه lambda قدیمی با index کهنه کار می‌کرد (فقط یک جهت جواب می‌داد)
            modifier = Modifier.pointerInput(items.size, cur) {
                var acc = 0f
                detectHorizontalDragGestures(
                    onDragStart = { acc = 0f },
                    onDragCancel = { acc = 0f },
                    onDragEnd = {
                        if (items.size > 1) {
                            if (acc < -50f) index = (cur + 1) % items.size
                            else if (acc > 50f) index = (cur - 1 + items.size) % items.size
                        }
                        touchTick++
                    },
                    onHorizontalDrag = { change, d -> change.consume(); acc += d },
                )
            },
            label = "banner-carousel",
        ) { i -> StatusBannerBar(items[i.coerceIn(0, items.lastIndex)], c) }
        if (items.size > 1) {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                items.indices.forEach { i ->
                    Box(
                        Modifier.size(if (i == cur) 14.dp else 6.dp, 6.dp).clip(CircleShape)
                            .background(if (i == cur) c.accent else c.textSecondary.copy(alpha = 0.35f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBannerBar(b: HomeBanner, c: FoxExtras) {
    if (b.offerEnd > 0L) {
        val now = rememberNowSec(true)
        PromoStrip(c, b.text, now, b.offerEnd, label = b.promoLabel) { b.onClick?.invoke() }
        return
    }
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(b.tone.copy(alpha = 0.14f))
            .border(1.dp, b.tone.copy(alpha = 0.45f), shape)
            .then(if (b.onClick != null) Modifier.clickable(onClick = b.onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(b.tone.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) { Icon(b.icon, contentDescription = null, tint = b.tone, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(10.dp))
        Text(
            text = com.vauth.foxyvpn.i18n.bidi(b.text),
            modifier = Modifier.weight(1f),
            color = c.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
        if (b.onClick != null) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.ArrowForwardIos, contentDescription = null, tint = b.tone, modifier = Modifier.size(14.dp))
        }
    }
}
