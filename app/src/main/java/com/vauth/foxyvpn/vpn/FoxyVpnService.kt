package com.vauth.foxyvpn.vpn

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.VpnService
import android.net.wifi.WifiManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.vauth.foxyvpn.FoxyVpnApp
import com.vauth.foxyvpn.R
import com.vauth.foxyvpn.MainActivity
import com.vauth.foxyvpn.data.AppLogger
import com.vauth.foxyvpn.i18n.tr
import com.vauth.foxyvpn.i18n.trf
import com.vauth.foxyvpn.data.ControlPlaneHttp
import com.vauth.foxyvpn.data.CountryUtil
import com.vauth.foxyvpn.data.FxaAuthRepository
import com.vauth.foxyvpn.data.GUARDIAN_ENDPOINT_DEFAULT
import com.vauth.foxyvpn.data.GuardianClient
import com.vauth.foxyvpn.data.ProxyPass
import com.vauth.foxyvpn.data.ProxyStateStore
import com.vauth.foxyvpn.data.QuotaExceededError
import com.vauth.foxyvpn.data.RECOMMENDED_COUNTRY_CODE
import com.vauth.foxyvpn.data.ServerListClient
import com.vauth.foxyvpn.data.SettingsStore
import com.vauth.foxyvpn.data.TokenInvalidError
import com.vauth.foxyvpn.data.GuardianHttpError
import com.vauth.foxyvpn.data.SessionRecovery
import com.vauth.foxyvpn.data.TokenStore
import com.vauth.foxyvpn.data.model.ConnectionState
import com.vauth.foxyvpn.data.model.ProxyCandidate
import com.vauth.foxyvpn.data.model.RuntimeAuth
import com.vauth.foxyvpn.vpn.socks.LocalHttpProxyServer
import com.vauth.foxyvpn.vpn.socks.AdBlocklist
import com.vauth.foxyvpn.vpn.socks.LocalSocks5Server
import com.vauth.foxyvpn.data.LicenseState
import com.vauth.foxyvpn.data.UsageReporter
import com.vauth.foxyvpn.vpn.tun.HevSocks5Tunnel
import com.vauth.foxyvpn.vpn.tun.HevSocks5TunnelConfig
import com.vauth.foxyvpn.vpn.upstream.EdgeAddressResolver
import com.vauth.foxyvpn.vpn.upstream.H2UpstreamSession
import com.vauth.foxyvpn.vpn.upstream.UpstreamProxyConfig
import com.vauth.foxyvpn.vpn.upstream.UpstreamSession
import com.vauth.foxyvpn.widget.QuickConnectWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "FoxyVpnService"
private const val CONNECT_TIMEOUT_MS = 20_000L

/** سقف کل تازه‌سازی توکن؛ مستقل از تایم‌اوت وصل‌شدن. */
private const val TOKEN_REFRESH_TOTAL_TIMEOUT_MS = 60_000L
private const val SERVER_LIST_FETCH_TIMEOUT_MS = 15_000L

private const val UPSTREAM_WATCHDOG_INTERVAL_MS = 2_000L

private const val RECONNECT_FAILURES_BEFORE_WARNING = 5
private const val RECONNECT_BACKOFF_BASE_MS = 3_000L
private const val RECONNECT_BACKOFF_CAP_MS = 60_000L

private const val RECONNECT_FAILURES_BEFORE_EDGE_ROTATION = 2

private const val MAX_ALTERNATE_EDGES = 3
private const val LOCK_GUARD_INTERVAL_MS = 15_000L

/** اتصال به هیچ سروری ممکن نشد؛ message همون متن ساده‌ی قابل‌نمایش به کاربره. */
private class ConnectUnreachable(message: String) : IllegalStateException(message)

private const val UNHEALTHY_REDIAL_COOLDOWN_MS = 30_000L

private const val PROXY_PASS_RENEWAL_FRACTION = 0.75
private const val PROXY_PASS_NUDGE_THRESHOLD_MS = 150_000L
/** برای دوباره‌وصل‌شدن با همان پاس، باید حداقل این‌قدر از عمرش مونده باشه. */
private const val PROXY_PASS_REUSE_MIN_LEFT_MS = 90_000L
/** بعد از یک بار استفاده‌ی دوباره، تا این مدت پاس تازه گرفته می‌شه (اگه پاس مشکل داشت حلقه نشه). */
private const val PROXY_PASS_REUSE_COOLDOWN_MS = 60_000L
private const val PROXY_PASS_RENEWAL_SAFETY_MARGIN_MS = 30_000L

private const val PROXY_PASS_RENEWAL_FLOOR_MS = 15_000L

private const val PROXY_PASS_RENEWAL_CEILING_MS = 30 * 60_000L

private const val PROXY_PASS_RENEWAL_FALLBACK_MS = 4 * 60_000L

private const val PROXY_PASS_RENEWAL_RETRY_MS = 30_000L

private const val POST_TUN_SETTLE_MS = 80L

private const val INITIAL_DIAL_SETTLE_MS = 250L

private const val INITIAL_DIAL_MAX_ATTEMPTS = MAX_ALTERNATE_EDGES + 1
private const val INITIAL_DIAL_BACKOFF_BASE_MS = 2_000L
private const val INITIAL_DIAL_BACKOFF_CAP_MS = 8_000L

private const val SPEED_UPDATE_INTERVAL_MS = 2_000L

private const val TUN_ADDRESS_IPV6 = "fd00:1:fd00:1:fd00:1:fd00:1"
private const val TUN_PREFIX_LENGTH_IPV6 = 128

private const val WAKE_LOCK_TAG = "com.vauth.foxyvpn:vpn"
private const val WIFI_LOCK_TAG = "com.vauth.foxyvpn:vpn-wifi"

private fun fullJitterBackoffMs(attempt: Int, baseMs: Long, capMs: Long): Long {
    val exponential = baseMs * (1L shl attempt.coerceIn(0, 10))
    val upperBound = exponential.coerceAtMost(capMs)
    return (upperBound.toDouble() * Math.random()).toLong().coerceAtLeast(baseMs / 4)
}

private fun proxyPassRenewalDelayMs(expiresAtEpochSeconds: Long?): Long {
    if (expiresAtEpochSeconds == null) return PROXY_PASS_RENEWAL_FALLBACK_MS
    val remainingMs = expiresAtEpochSeconds * 1_000L - System.currentTimeMillis()
    if (remainingMs <= 0L) return PROXY_PASS_RENEWAL_FLOOR_MS
    val atHalfLife = (remainingMs * PROXY_PASS_RENEWAL_FRACTION).toLong()
    val beforeExpiry = remainingMs - PROXY_PASS_RENEWAL_SAFETY_MARGIN_MS
    return minOf(atHalfLife, beforeExpiry)
        .coerceAtMost(PROXY_PASS_RENEWAL_CEILING_MS)
        .coerceAtLeast(PROXY_PASS_RENEWAL_FLOOR_MS)
}

class FoxyVpnService : VpnService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val opMutex = Mutex()

    private var tunFd: ParcelFileDescriptor? = null
    private var socksServer: LocalSocks5Server? = null
    private var httpProxyServer: LocalHttpProxyServer? = null
    private var upstreamSession: UpstreamSession? = null
    private var connectJob: Job? = null
    private var watchdogJob: Job? = null
    private var speedJob: Job? = null

    private var tokenRenewalJob: Job? = null

    /**
     * delay() در خواب عمیق (Doze) جلو نمی‌ره و پاس می‌تونست قبل از تمدید منقضی بشه (۴۰۱ از edge).
     * با روشن‌شدن صفحه یا برگشت شبکه این سیگنال می‌رسه و اگه پاس منقضی/نزدیک انقضاست همان لحظه تمدید می‌شه.
     */
    private val renewalNudge = Channel<Unit>(Channel.CONFLATED)

    /** شبکه برگشت/صفحه روشن شد: صبر بین تلاش‌های وصل‌شدنِ دوباره را قطع کن و همین حالا امتحان کن. */
    private val reconnectNudge = Channel<Unit>(Channel.CONFLATED)

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null

    @Volatile private var tunnelInterfaceActive = false

    @Volatile private var boundNetwork: Network? = null

    @Volatile private var reportedUnderlying: Network? = null

    @Volatile private var lastUnhealthyRedialAt = 0L

    // سرورِ رایگانی که نگهبان قفل پیشنهاد داده؛ نگهبان واچ‌داگ (داخل connect) برمی‌داره و بدون قطع کامل روش سوییچ می‌کنه
    @Volatile private var forcedSwitch: ProxyCandidate? = null
    private var lockGuardJob: Job? = null

    @Volatile private var statusLabel: String = tr("Connecting\u2026")
    // کشور واقعیِ خروجی (برای «Recommended» که کدش REC هست)
    @Volatile private var exitCountryCode: String? = null

    @Volatile private var foregroundActive = false

    @Volatile private var lastNotificationText: String? = null

    private class SessionResources(
        val tunFd: ParcelFileDescriptor?,
        val socksServer: LocalSocks5Server?,
        val httpProxyServer: LocalHttpProxyServer?,
        val upstreamSession: UpstreamSession?,
    ) {
        val isEmpty: Boolean get() = tunFd == null && socksServer == null && httpProxyServer == null && upstreamSession == null
    }

    @Volatile
    private var connectionGeneration = 0

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            reportUnderlyingNetwork(network)
            renewalNudge.trySend(Unit)
            reconnectNudge.trySend(Unit)
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            reportUnderlyingNetwork(network, capabilities)
            if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                reconnectNudge.trySend(Unit)
            }
        }

        override fun onLost(network: Network) {
            if (boundNetwork != network) return
            boundNetwork = null
            reportedUnderlying = null

            if (tunnelInterfaceActive) {
                runCatching { setUnderlyingNetworks(null) }
            }
        }
    }

    private fun reportUnderlyingNetwork(
        network: Network,
        capabilities: NetworkCapabilities? = null,
    ) {
        val caps = capabilities
            ?: getSystemService(ConnectivityManager::class.java)?.getNetworkCapabilities(network)

        if (caps == null) return

        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return

        if (tunnelInterfaceActive && reportedUnderlying != network) {
            reportedUnderlying = network
            runCatching { setUnderlyingNetworks(arrayOf(network)) }
                .onFailure {

                    reportedUnderlying = null
                    AppLogger.w(TAG, "failed to report the underlying network to the platform", it)
                }
        }

        val previous = boundNetwork
        if (previous == network) return

        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) && previous != null) return
        boundNetwork = network
        runCatching { ControlPlaneHttp.client.connectionPool.evictAll() }
        if (previous == null) return

        if (_state.value != ConnectionState.CONNECTED) return
        val session = upstreamSession ?: return

        AppLogger.i(
            TAG,
            "underlying network changed; closing the upstream session bound to the old one so it is redialed now " +
                "(its socket would otherwise stay ESTABLISHED and look healthy for minutes)",
        )
        runCatching { session.close() }
    }

    private fun onUpstreamSessionUnhealthy() {
        if (_state.value != ConnectionState.CONNECTED) return
        val session = upstreamSession ?: return
        val now = System.currentTimeMillis()
        val sinceLast = now - lastUnhealthyRedialAt
        if (lastUnhealthyRedialAt != 0L && sinceLast < UNHEALTHY_REDIAL_COOLDOWN_MS) {
            AppLogger.d(
                TAG,
                "ignoring an unhealthy-session verdict ${sinceLast}ms after the last rebuild " +
                    "(cooldown ${UNHEALTHY_REDIAL_COOLDOWN_MS}ms)",
            )
            return
        }
        lastUnhealthyRedialAt = now
        AppLogger.w(
            TAG,
            "the local proxy reports the upstream session is failing as a whole rather than for one destination; " +
                "closing it so the watchdog redials",
        )
        runCatching { session.close() }
    }

    private val screenReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (_state.value == ConnectionState.CONNECTED) {
                upstreamSession?.probeNow()
                renewalNudge.trySend(Unit)
            }
            reconnectNudge.trySend(Unit)
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        runCatching {
            // روشن‌شدن صفحه بعد از خواب: اتصال TCP ممکنه بی‌صدا مرده باشه؛ همان لحظه بررسی کن
            registerReceiver(
                screenReceiver,
                android.content.IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_ON)
                    addAction(Intent.ACTION_USER_PRESENT)
                },
            )
        }
        runCatching {

            val underlyingNetworks = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                .build()
            getSystemService(ConnectivityManager::class.java)
                ?.registerNetworkCallback(underlyingNetworks, networkCallback)
        }.onFailure { AppLogger.w(TAG, "could not register a network callback; handovers will be slower to detect", it) }

        scope.launch {
            _state.collect { state ->
                QuickConnectWidgetProvider.updateAll(this@FoxyVpnService, state)
            }
        }
    }

    override fun onDestroy() {
        UsageReporter.finish(this)
        if (instance === this) instance = null
        runCatching { getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID) }
        ControlPlaneHttp.socketProtector = null
        runCatching {
            getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(networkCallback)
        }
        runCatching { unregisterReceiver(screenReceiver) }
        connectJob?.cancel()
        connectJob = null
        watchdogJob?.cancel()
        watchdogJob = null
        lockGuardJob?.cancel()
        lockGuardJob = null
        connectionGeneration++
        releaseResources(detachResources(), stopNativeTunnel = true)
        releaseWakeLocks()
        foregroundActive = false
        lastNotificationText = null
        boundNetwork = null
        reportedUnderlying = null
        scope.cancel()
        _state.value = ConnectionState.DISCONNECTED
        QuickConnectWidgetProvider.updateAll(this, ConnectionState.DISCONNECTED)
        super.onDestroy()
    }

    private fun acquireWakeLocks() {
        if (wifiLock == null) {
            runCatching {
                val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                    ?: error("WifiManager unavailable")
                @Suppress("DEPRECATION")
                wifiLock = wifi.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, WIFI_LOCK_TAG).apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }.onFailure { AppLogger.d(TAG, "Wi-Fi high-performance lock unavailable: ${it.message}") }
        }
    }

    private fun releaseWakeLocks() {
        runCatching { wifiLock?.takeIf { it.isHeld }?.release() }
            .onFailure { AppLogger.d(TAG, "error releasing the Wi-Fi lock: ${it.message}") }
        wifiLock = null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        val action = intent?.action ?: ACTION_CONNECT
        if (action == ACTION_CONNECT || action == VpnService.SERVICE_INTERFACE) {

            if (_state.value != ConnectionState.DISCONNECTED) {
                AppLogger.d(TAG, "ignoring duplicate connect request while ${_state.value}")

                enterForeground(statusLabel)
                return START_STICKY
            }
            if (intent == null) {
                AppLogger.i(TAG, "the service was restarted by the system; bringing the tunnel back up")
            }
            // آپدیت اجباری منتشر شده و هنوز نصب نشده: وصل نمی‌شیم (قبل از باز شدن هم صفحه‌ی آپدیت جلوی همه‌چیزه)
            if (com.vauth.foxyvpn.notice.NoticeClient.forcePending(this)) {
                AppLogger.i(TAG, "connect refused: forced update pending")
                _lastError.value = tr("You need to install this update to keep using the app.")
                enterForeground(tr("Update required"))
                exitForeground()
                stopSelf()
                return START_NOT_STICKY
            }
            // سقف روزانه/کل پر شده یا کد منقضی/لغو شده: وصل نمی‌شیم
            LicenseState.blockNow(this)?.let { block ->
                AppLogger.i(TAG, "connect refused: ${block.name}")
                _lastError.value = block.message
                enterForeground(block.message) // startForegroundService باید startForeground بزنه، وگرنه کرش می‌کنه
                exitForeground()
                stopSelf()
                return START_NOT_STICKY
            }
            _reconnecting.value = false
            _state.value = ConnectionState.CONNECTING
            runCatching {
                com.vauth.foxyvpn.data.AppliedConfig.fingerprint =
                    SettingsStore(applicationContext).connectionFingerprint()
                if (Build.VERSION.SDK_INT >= 29) {
                    com.vauth.foxyvpn.data.SystemVpnState.reported =
                        com.vauth.foxyvpn.data.SystemVpnState.Snapshot(isAlwaysOn, isLockdownEnabled)
                }
            }
            _lastError.value = null
            statusLabel = tr("Connecting\u2026")
            exitCountryCode = null
            enterForeground(statusLabel)

            acquireWakeLocks()
            connectJob = scope.launch { opMutex.withLock { connect() } }
            startLockGuard()

            return START_STICKY
        } else if (action == ACTION_DISCONNECT) {
            requestDisconnect("requested by the user")
        }
        return START_NOT_STICKY
    }

    /** هر ۱۵ ثانیه (وقتی وصله): آفر/قفل موقت تموم شده یا کشور حذف شده؟ پس برو روی سرور رایگان. */
    private fun startLockGuard() {
        lockGuardJob?.cancel()
        lockGuardJob = scope.launch {
            while (isActive) {
                delay(LOCK_GUARD_INTERVAL_MS)
                if (_state.value != ConnectionState.CONNECTED) continue
                val picked = runCatching { LockGuard.refreshAndFix(applicationContext, exitCountryCode ?: ProxyStateStore(applicationContext).load()?.countryCode) }.getOrNull() ?: continue
                forcedSwitch = picked
                val msg = tr("This server is no longer available for your plan. Switched to a free server.")
                android.os.Handler(android.os.Looper.getMainLooper()).post { runCatching { android.widget.Toast.makeText(applicationContext, msg, android.widget.Toast.LENGTH_LONG).show() } }
            }
        }
    }

    private fun requestDisconnect(reason: String) {
        val idle = _state.value == ConnectionState.DISCONNECTED &&
            connectJob == null &&
            watchdogJob == null
        if (idle) {
            releaseWakeLocks()
            stopSelf()
            return
        }
        AppLogger.i(TAG, "disconnect: $reason")
        UsageReporter.finish(this)

        val endedGeneration = ++connectionGeneration
        _state.value = ConnectionState.DISCONNECTED
        connectJob?.cancel()
        connectJob = null
        watchdogJob?.cancel()
        watchdogJob = null
        lockGuardJob?.cancel()
        lockGuardJob = null
        forcedSwitch = null
        exitForeground()

        releaseWakeLocks()

        val doomed = detachResources()
        // پورت‌های محلی همین حالا آزاد شوند: وقتی VPN دیگری وصل می‌شود سرویس فوراً نابود می‌شود
        // و اگر منتظر کوروتین بمانیم، پورت ۱۰۸۰ باز می‌ماند و اتصال بعدی EADDRINUSE می‌دهد
        runBlocking(Dispatchers.IO) { stopLocalServers(doomed) }
        val rest = SessionResources(doomed.tunFd, null, null, doomed.upstreamSession)

        // NonCancellable: scope.cancel() در onDestroy نباید آزادسازی منابع را لغو کند
        scope.launch(NonCancellable) {
            opMutex.withLock {

                val stillOurs = connectionGeneration == endedGeneration
                // اگر سرویس تازه‌ای ساخته شده، تونل نِیتیوِ او را متوقف نکن
                val noNewer = instance == null || instance === this@FoxyVpnService
                releaseResources(rest, stopNativeTunnel = stillOurs && noNewer)

                if (stillOurs && _state.value == ConnectionState.DISCONNECTED) {
                    stopSelf()
                }
            }
        }
    }

    private fun ensureGenerationCurrent(myGeneration: Int) {
        if (myGeneration != connectionGeneration) {
            throw CancellationException("connect was superseded by a newer request")
        }
    }

    private fun firstUsableNetwork(): Network? {
        val manager = getSystemService(ConnectivityManager::class.java) ?: return null
        @Suppress("DEPRECATION")
        val networks = runCatching { manager.allNetworks }.getOrDefault(emptyArray())
        var unvalidated: Network? = null
        for (network in networks) {
            val capabilities = manager.getNetworkCapabilities(network) ?: continue

            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue
            if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) continue
            if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) return network
            if (unvalidated == null) unvalidated = network
        }
        return unvalidated
    }

    private fun hasUsableNetwork(): Boolean {

        getSystemService(ConnectivityManager::class.java) ?: return true
        return firstUsableNetwork() != null
    }

    private fun isFatalUpstreamError(error: Throwable): Boolean =
        error is TokenInvalidError || error is QuotaExceededError

    private fun startProxyPassRenewal(
        myGeneration: Int,
        initialExpiry: Long?,
        mintProxyPass: suspend () -> ProxyPass,
    ) {
        tokenRenewalJob?.cancel()
        tokenRenewalJob = scope.launch {
            var expiry = initialExpiry
            AppLogger.i(
                TAG,
                "proxy pass renewal scheduled in ${proxyPassRenewalDelayMs(expiry) / 1_000}s " +
                    (if (expiry == null) "(pass lifetime unknown; using a fixed interval)" else "(at half of its remaining life)"),
            )
            while (isActive) {
                val nudged = withTimeoutOrNull(proxyPassRenewalDelayMs(expiry)) { renewalNudge.receive() } != null
                if (myGeneration != connectionGeneration) return@launch
                if (nudged) {
                    // بیدارشدن از خواب: فقط اگه پاس منقضی شده یا کمتر از ۲٫۵ دقیقه مونده تمدید کن
                    val left = expiry?.let { it * 1_000L - System.currentTimeMillis() }
                    if (left != null && left > PROXY_PASS_NUDGE_THRESHOLD_MS) continue
                    AppLogger.i(TAG, "waking up: proxy pass " + (if (left == null) "lifetime unknown" else if (left <= 0) "already expired" else "expires in ${left / 1_000}s") + "; renewing now")
                }

                val session = upstreamSession
                if (session == null || !session.isConnected) {
                    AppLogger.d(TAG, "skipping proxy pass renewal: no live session (the watchdog's redial mints its own)")
                    continue
                }

                val attempt = runCatching { mintProxyPass() }
                val pass = attempt.getOrNull()
                if (pass == null) {
                    val error = attempt.exceptionOrNull()
                    if (error is CancellationException) throw error
                    if (error != null && isFatalUpstreamError(error)) {
                        AppLogger.e(
                            TAG,
                            "proxy pass renewal failed for a reason retrying cannot fix; leaving the session to the watchdog",
                            error,
                        )
                        return@launch
                    }
                    AppLogger.w(TAG, "proxy pass renewal failed; retrying shortly: ${error?.message}")

                    expiry = null
                    delay(PROXY_PASS_RENEWAL_RETRY_MS)
                    continue
                }

                if (myGeneration != connectionGeneration) return@launch

                val live = upstreamSession
                if (live == null || !live.isConnected) {

                    AppLogger.d(
                        TAG,
                        "minted a fresh proxy pass but the session went down meanwhile; the watchdog's redial " +
                            "will mint its own",
                    )
                    expiry = pass.expiresAtEpochSeconds
                    continue
                }

                val lifetimeNote = pass.expiresAtEpochSeconds?.let { expiresAt ->
                    val seconds = (expiresAt * 1_000L - System.currentTimeMillis()) / 1_000L
                    " (valid for ${seconds}s)"
                } ?: " (lifetime not stated)"
                live.updateBearerToken(pass.token)
                AppLogger.i(TAG, "proxy pass renewed in place$lifetimeNote; the tunnel was not rebuilt")

                expiry = pass.expiresAtEpochSeconds
            }
        }
    }

    private suspend fun connect() {

        val myGeneration = ++connectionGeneration

        lastUnhealthyRedialAt = 0L

        boundNetwork = null

        EdgeAddressResolver.invalidate()
        runCatching {
            AppLogger.i(TAG, "connect: starting")
            com.vauth.foxyvpn.data.ConnectTrace.begin(applicationContext)
            val tokenStore = TokenStore(applicationContext)
            if (tokenStore.loadAuth() == null) error(tr("Not signed in"))
            val proxyStateStore = ProxyStateStore(applicationContext)
            val settingsStore = SettingsStore(applicationContext)

            val primaryCandidate = resolveConnectCandidate(proxyStateStore)
            ensureGenerationCurrent(myGeneration)

            var candidates = listOf(primaryCandidate)
            var candidateIndex = 0
            var alternatesDiscovered = false

            fun activeCandidate(): ProxyCandidate = candidates[candidateIndex.coerceIn(0, candidates.lastIndex)]

            suspend fun rotateCandidate(): Boolean {
                if (candidateIndex + 1 >= candidates.size && !alternatesDiscovered) {
                    alternatesDiscovered = true
                    val fresh = discoverAlternateCandidates(primaryCandidate)
                        .filter { discovered -> candidates.none { known -> known.authority == discovered.authority } }
                        .take(MAX_ALTERNATE_EDGES)
                    if (fresh.isNotEmpty()) {
                        candidates = candidates + fresh
                        AppLogger.i(
                            TAG,
                            "found ${fresh.size} alternate edge(s) in ${primaryCandidate.countryCode} to fail over to",
                        )
                    }
                }
                if (candidateIndex + 1 >= candidates.size) return false
                candidateIndex++
                AppLogger.i(
                    TAG,
                    "failing over to edge ${activeCandidate().authority} " +
                        "(${candidateIndex + 1} of ${candidates.size})",
                )
                return true
            }

            val upstreamProxyConfig = if (settingsStore.upstreamProxyEnabled && settingsStore.upstreamProxyHost.isNotBlank()) {
                UpstreamProxyConfig(
                    type = when (settingsStore.upstreamProxyType) {
                        SettingsStore.UpstreamProxyType.SOCKS5 -> UpstreamProxyConfig.Type.SOCKS5
                        SettingsStore.UpstreamProxyType.HTTP -> UpstreamProxyConfig.Type.HTTP
                    },
                    host = settingsStore.upstreamProxyHost,
                    port = settingsStore.upstreamProxyPort,
                    username = settingsStore.upstreamProxyUsername.ifBlank { null },
                    password = settingsStore.upstreamProxyPassword.ifBlank { null },
                )
            } else {
                null
            }
            val chainSuffix = if (upstreamProxyConfig != null) {
                " via ${upstreamProxyConfig.type} proxy ${upstreamProxyConfig.host}:${upstreamProxyConfig.port}"
            } else {
                ""
            }

            val customEdgeAddress = settingsStore.effectiveCustomEdgeAddress
            val edgeSuffix = if (customEdgeAddress != null) {
                " via pinned edge $customEdgeAddress:${primaryCandidate.port}"
            } else {
                ""
            }

            val dohEndpointAddresses = settingsStore.dohProvider.addresses

            AppLogger.i(
                TAG,
                "connect: target=${primaryCandidate.authority} country=${primaryCandidate.countryCode}$chainSuffix$edgeSuffix",
            )

            val socksPort = settingsStore.socksPort
            val socksBindAddress = settingsStore.socksBindAddress
            val httpProxyPort = settingsStore.httpProxyPort
            val httpProxyEnabled = settingsStore.httpProxyEnabled
            val proxyOnlyMode = settingsStore.proxyOnlyMode
            val excludedApps = settingsStore.excludedApps

            val customDnsServer = settingsStore.effectiveCustomDnsServer

            fun connectedLabel(): String = if (proxyOnlyMode) {
                if (httpProxyEnabled) {
                    trf("Proxy active \u2022 SOCKS %s, HTTP %s", socksPort, httpProxyPort)
                } else {
                    trf("Proxy active \u2022 %s:%s", socksBindAddress, socksPort)
                }
            } else {
                val target = activeCandidate()
                val code = if (target.countryCode.equals(RECOMMENDED_COUNTRY_CODE, ignoreCase = true)) {
                    exitCountryCode
                } else {
                    target.countryCode
                }
                val flag = CountryUtil.flagEmoji(code)
                val name = CountryUtil.countryName(code)
                    ?: target.countryName.takeIf { it.isNotBlank() && code == null && !it.contains("Recomm", true) }
                    ?: tr("Recommended")
                (if (flag.isEmpty()) "" else "$flag ") + trf("Connected \u2022 %s", name)
            }

            if (proxyOnlyMode) {
                ControlPlaneHttp.socketProtector = null
            } else {
                ControlPlaneHttp.socketProtector = { socket -> protect(socket) }
            }

            val mapdnsActive = !proxyOnlyMode && customDnsServer == null
            if (settingsStore.adBlockEnabled) AdBlocklist.load(applicationContext)
            val socks = LocalSocks5Server(
                socksBindAddress,
                socksPort,
                mapdnsActive,
                { upstreamSession },
                { onUpstreamSessionUnhealthy() },
                { upstreamSession?.probeNow() },
                {
                    val on = settingsStore.adBlockEnabled
                    if (on) AdBlocklist.load(applicationContext)
                    on
                },
            )
            startWithBindRetry { socks.start() }
            socksServer = socks

            if (httpProxyEnabled) {
                val http = LocalHttpProxyServer(
                    socksBindAddress,
                    httpProxyPort,
                    { upstreamSession },
                ) {
                    onUpstreamSessionUnhealthy()
                }
                startWithBindRetry { http.start() }
                httpProxyServer = http
            }
            ensureGenerationCurrent(myGeneration)

            if (proxyOnlyMode) {

                tunnelInterfaceActive = false
                AppLogger.i(
                    TAG,
                    "connect: proxy-only mode enabled, skipping TUN interface and tun2socks; " +
                        "local proxy at $socksBindAddress:$socksPort",
                )
            } else {
                // وقتی VPN دیگری فعال بوده، اندروید چند لحظه طول می‌کشه تا اجازه رو از اون بگیره؛ چند بار دوباره تلاش می‌کنیم
                var fd = establishTun(excludedApps, customDnsServer)
                var tries = 0
                while (fd == null && tries < 4) {
                    tries++
                    AppLogger.w(TAG, "establishTun returned null (another VPN may still hold the tunnel); retry $tries/4")
                    delay(700L)
                    ensureGenerationCurrent(myGeneration)
                    fd = establishTun(excludedApps, customDnsServer)
                }
                if (fd == null) {
                    val other = runCatching { VpnService.prepare(this) != null }.getOrDefault(false)
                    error(if (other) tr("Another VPN is active. Tap Connect again and allow the VPN request.") else tr("Failed to establish TUN interface"))
                }
                tunFd = fd
                tunnelInterfaceActive = true

                reportedUnderlying = null
                runCatching {

                    firstUsableNetwork()?.let { underlying -> reportUnderlyingNetwork(underlying) }
                }

                val tunnelConfigPath = HevSocks5TunnelConfig.write(
                    applicationContext,
                    socksPort,
                    customDnsServer,
                    SettingsStore(applicationContext).customMtu,
                )
                val tunnelStarted = HevSocks5Tunnel.start(tunnelConfigPath, fd.fd)
                if (!tunnelStarted) error(tr("Failed to start the tun2socks tunnel (hev-socks5-tunnel)"))
                AppLogger.i(TAG, "connect: TUN interface up, hev-socks5-tunnel started")
                delay(POST_TUN_SETTLE_MS)
            }
            ensureGenerationCurrent(myGeneration)

            var sessionRecoveryTried = false

            suspend fun mintProxyPassFresh(): ProxyPass {
                var auth = tokenStore.loadAuth() ?: throw TokenInvalidError(tr("Not signed in"))

                if (!tokenStore.hasValidSession()) {
                    com.vauth.foxyvpn.data.ConnectTrace.step("access token expired; refreshing it with the refresh token")
                    val renewed = renewAccessToken(tokenStore)
                    if (renewed != null) {
                        auth = renewed
                        AppLogger.i(TAG, "the account's access token had expired and was renewed")
                    } else {

                        AppLogger.w(
                            TAG,
                            "the account's access token is past its expiry and could not be renewed automatically; " +
                                "you may need to sign in again",
                        )
                    }
                }
                val guardian = GuardianClient()
                com.vauth.foxyvpn.data.ConnectTrace.step("requesting Guardian proxy pass (token expires in " + (auth.expiresAtEpochSeconds - System.currentTimeMillis() / 1000) + "s)")

                suspend fun passWith(token: String): ProxyPass = try {
                    guardian.fetchProxyPass(GUARDIAN_ENDPOINT_DEFAULT, token)
                } catch (invalid: TokenInvalidError) {
                    AppLogger.w(TAG, "proxy pass rejected, activating Guardian entitlement and retrying", invalid)
                    guardian.activateGuardian(GUARDIAN_ENDPOINT_DEFAULT, token)
                    guardian.fetchProxyPass(GUARDIAN_ENDPOINT_DEFAULT, token)
                }

                return try {
                    passWith(auth.accessToken)
                } catch (e: Exception) {
                    // 401/403 از موزیلا = حساب این دستگاه خرابه: یک بار از سرور حساب سالم دیگه می‌گیریم و دوباره امتحان می‌کنیم
                    val rejected = e is TokenInvalidError || (e is GuardianHttpError && (e.statusCode == 401 || e.statusCode == 403))
                    if (!rejected || sessionRecoveryTried) throw e
                    sessionRecoveryTried = true
                    AppLogger.w(TAG, "Guardian rejected this account; asking the server for a healthy one", e)
                    val ok = SessionRecovery.recover(applicationContext, (application as FoxyVpnApp).authRepository, rotate = true)
                    if (!ok) throw e
                    val fresh = tokenStore.loadAuth() ?: throw e
                    passWith(fresh.accessToken)
                }
            }

            // آخرین پاسی که گرفته شد (تمدیدها هم این‌جا ثبت می‌شن)؛ برای redial بعد از قطعی اتصال
            var latestPass: ProxyPass? = null
            var passReuseBlockedUntilMs = 0L
            suspend fun mintProxyPass(): ProxyPass = mintProxyPassFresh().also { latestPass = it }

            var currentPassExpiry: Long? = null

            suspend fun dialUpstream(): Pair<com.vauth.foxyvpn.vpn.upstream.H2UpstreamSession, Long?> {
                val target = activeCandidate()
                // اگه فقط خود اتصال مرده و پاس هنوز اعتبار داره، همان پاس رو دوباره استفاده می‌کنیم
                // (بدون درخواست به Guardian: سریع‌تر و کم‌فشارتر روی موزیلا). بعد از ۴۰۱ یا بار دوم، پاس تازه می‌گیریم.
                val now = System.currentTimeMillis()
                val cached = latestPass
                val cachedLeftMs = cached?.expiresAtEpochSeconds?.let { it * 1_000L - now }
                val pass = if (cached != null && cachedLeftMs != null && cachedLeftMs > PROXY_PASS_REUSE_MIN_LEFT_MS && now >= passReuseBlockedUntilMs) {
                    passReuseBlockedUntilMs = now + PROXY_PASS_REUSE_COOLDOWN_MS
                    AppLogger.i(TAG, "redial: reusing the current proxy pass (${cachedLeftMs / 1_000}s left) instead of asking Guardian for a new one")
                    cached
                } else {
                    mintProxyPass()
                }
                currentPassExpiry = pass.expiresAtEpochSeconds
                val lifetimeNote = pass.expiresAtEpochSeconds?.let { expiresAt ->
                    val seconds = (expiresAt * 1_000L - System.currentTimeMillis()) / 1_000L
                    " (valid for ${seconds}s)"
                } ?: " (lifetime not stated)"
                AppLogger.i(TAG, "connect: acquired Guardian proxy pass$lifetimeNote")

                val edgeAddress = customEdgeAddress
                    ?: resolveEdgeAddress(target.host, upstreamProxyConfig, dohEndpointAddresses)
                com.vauth.foxyvpn.data.ConnectTrace.step("dialing ${target.host}:${target.port} edge=${edgeAddress ?: "system DNS"}")

                val session = com.vauth.foxyvpn.vpn.upstream.H2UpstreamSession(
                    target.host,
                    target.port,
                    pass.token,
                    upstreamProxyConfig,
                    edgeAddress,
                )
                try {
                    session.connect()
                } catch (failure: Throwable) {

                    runCatching { session.close() }
                    throw failure
                }
                AppLogger.i(TAG, "connect: upstream HTTP/2 tunnel established to ${target.authority}")
                return session to pass.expiresAtEpochSeconds
            }

            var dialAttempt = 0
            var lastDialFailure: Throwable? = null
            while (true) {
                dialAttempt++
                ensureGenerationCurrent(myGeneration)
                val target = activeCandidate()

                val dialResult = try {
                    withTimeout(CONNECT_TIMEOUT_MS) { dialUpstream() }
                } catch (cancellation: CancellationException) {

                    if (cancellation !is TimeoutCancellationException) throw cancellation
                    lastDialFailure = cancellation
                    AppLogger.w(TAG, "dial to ${target.authority} timed out (attempt $dialAttempt)")
                    null
                } catch (error: Throwable) {

                    if (isFatalUpstreamError(error)) throw error
                    lastDialFailure = error
                    AppLogger.w(TAG, "dial to ${target.authority} failed (attempt $dialAttempt): ${error.message}")
                    null
                }

                val session = dialResult?.first

                if (session != null) {
                    if (myGeneration != connectionGeneration) {

                        runCatching { session.close() }
                        ensureGenerationCurrent(myGeneration)
                    }
                    upstreamSession = session
                    delay(INITIAL_DIAL_SETTLE_MS)
                    if (upstreamSession?.isConnected == true) break
                    AppLogger.w(
                        TAG,
                        "upstream tunnel to ${target.authority} died immediately after connecting " +
                            "(attempt $dialAttempt/$INITIAL_DIAL_MAX_ATTEMPTS)",
                    )
                    runCatching { upstreamSession?.close() }
                    upstreamSession = null

                    lastDialFailure = null
                }

                if (dialAttempt >= INITIAL_DIAL_MAX_ATTEMPTS) {

                    val (failures, cleared) = proxyStateStore.recordFailure()
                    if (cleared) {
                        AppLogger.w(
                            TAG,
                            "the saved location failed $failures connects in a row; clearing it so the next " +
                                "connect auto-selects a location",
                        )
                    }
                    val failure = lastDialFailure
                    // جزئیات فنیِ خطا فقط تو لاگ می‌ره؛ به کاربر پیام ساده و راهنما نشون داده می‌شه
                    AppLogger.w(
                        TAG,
                        "could not reach a VPN server after $dialAttempt attempts across ${candidates.size} server(s): " +
                            (failure?.let { friendlyErrorMessage(it) } ?: "closed immediately"),
                    )
                    val certProblem = failure != null && generateSequence(failure) { it.cause }.take(8).any {
                        it is java.security.cert.CertPathValidatorException || it is java.security.cert.CertificateException
                    }
                    throw ConnectUnreachable(
                        when {
                            !hasUsableNetwork() -> tr("No internet connection. Check your mobile data or Wi-Fi.")
                            certProblem -> tr("This device does not trust the server's certificate. Check the date and time on your phone.")
                            else -> tr("Could not connect. The server may be busy or your signal weak. Try again in a moment, or pick another location.")
                        },
                    )
                }

                rotateCandidate()
                delay(fullJitterBackoffMs(dialAttempt - 1, INITIAL_DIAL_BACKOFF_BASE_MS, INITIAL_DIAL_BACKOFF_CAP_MS))
            }

            ensureGenerationCurrent(myGeneration)

            val establishedCandidate = activeCandidate()

            if (establishedCandidate.authority == primaryCandidate.authority) {
                proxyStateStore.save(primaryCandidate)
            } else if (!establishedCandidate.countryCode.equals(primaryCandidate.countryCode, ignoreCase = true)) {
                // به کشور دیگه‌ای منتقل شدیم؛ کاربر باید بدونه (فقط یک پیام کوتاه، نه خطا)
                val nm = CountryUtil.countryName(establishedCandidate.countryCode) ?: establishedCandidate.countryCode
                val msg = trf("Switched to %s for a more reliable connection", nm)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    runCatching { android.widget.Toast.makeText(applicationContext, msg, android.widget.Toast.LENGTH_LONG).show() }
                }
            }

            val connectedText = connectedLabel()
            _state.value = ConnectionState.CONNECTED
            statusLabel = connectedText
            updateNotification(connectedText)
            AppLogger.i(TAG, "connect: CONNECTED via ${establishedCandidate.authority}")
            // تشخیص «VPN permission revoked»: ۲ دقیقه‌ی اول هر ۳ ثانیه نگاه می‌کنیم آیا شبکه‌ی VPN دیگری (مال برنامه‌ی دیگر) ظاهر شد
            scope.launch {
                var last = ""
                repeat(40) {
                    delay(3000)
                    val now = describeVpnHolders()
                    if (now != last) { AppLogger.i(TAG, "vpn-holders: $now"); last = now }
                }
            }

            startProxyPassRenewal(myGeneration, currentPassExpiry) { mintProxyPass() }

            if (settingsStore.exitCheckEnabled) {
                scope.launch {
                    ExitCheck().verifyExitCountry(socksPort, establishedCandidate.countryCode)
                        .onSuccess { observed ->
                            if (myGeneration == connectionGeneration) {
                                AppLogger.i(TAG, "exit check: observed country=$observed")
                                exitCountryCode = observed.countryCode.takeIf { it.length == 2 }
                                if (_state.value == ConnectionState.CONNECTED && !proxyOnlyMode) {
                                    statusLabel = connectedLabel()
                                    updateNotification(statusLabel)
                                }
                            }
                        }
                        .onFailure { AppLogger.w(TAG, "exit check failed (non-fatal)", it) }
                }
            }

            if (!proxyOnlyMode) {
                startSpeedUpdates()
                UsageReporter.start(this@FoxyVpnService)
            }

            watchdogJob = scope.launch {
                var consecutiveFailures = 0
                var waitingForNetwork = false

                suspend fun stopWithFatalError(message: String) {
                    AppLogger.e(TAG, "unrecoverable upstream failure; disconnecting: $message")
                    UsageReporter.finish(this@FoxyVpnService)
                    _lastError.value = message
                    connectionGeneration++
                    watchdogJob = null
                    _state.value = ConnectionState.DISCONNECTED
                    exitForeground()
                    releaseWakeLocks()
                    val doomed = detachResources()
                    opMutex.withLock { releaseResources(doomed, stopNativeTunnel = true) }
                    stopSelf()
                }

                while (isActive) {
                    delay(UPSTREAM_WATCHDOG_INTERVAL_MS)
                    // آفر تموم شد/کشور قفل شد: همین حالا روی سرور رایگانِ جدید می‌ریم (سشن فعلی بسته می‌شه و پایین دوباره وصل می‌شه)
                    forcedSwitch?.let { sw ->
                        forcedSwitch = null
                        candidates = listOf(sw); candidateIndex = 0; alternatesDiscovered = true
                        exitCountryCode = null
                        AppLogger.i(TAG, "switching the live tunnel to free server ${sw.authority} (${sw.countryCode})")
                        runCatching { upstreamSession?.close() }
                    }
                    val current = upstreamSession
                    if (current != null && current.isConnected) {
                        _reconnecting.value = false
                        if (consecutiveFailures > 0 || waitingForNetwork) {
                            AppLogger.i(TAG, "upstream tunnel is healthy again")
                            _lastError.value = null
                            statusLabel = connectedLabel()
                            updateNotification(statusLabel)
                        }
                        consecutiveFailures = 0
                        waitingForNetwork = false
                        continue
                    }

                    if (!hasUsableNetwork()) {
                        _reconnecting.value = true
                        if (!waitingForNetwork) {
                            AppLogger.i(TAG, "no usable network; holding the session and waiting for connectivity")
                            waitingForNetwork = true
                            statusLabel = tr("Waiting for network\u2026")
                            updateNotification(statusLabel)
                        }
                        consecutiveFailures = 0
                        continue
                    }
                    if (waitingForNetwork) {
                        AppLogger.i(TAG, "network is back; redialing the upstream tunnel")
                        waitingForNetwork = false
                    }

                    AppLogger.w(TAG, "upstream tunnel is down; attempting to reconnect")
                    // فقط نشانه‌هایی که «در حین صبرِ بعدی» برسند حساب می‌شوند، نه نشانه‌های کهنه
                    while (reconnectNudge.tryReceive().isSuccess) { /* drain */ }
                    runCatching { current?.close() }
                    _reconnecting.value = true
                    statusLabel = tr("Reconnecting\u2026")
                    updateNotification(statusLabel)

                    val dialResult = try {
                        withTimeout(CONNECT_TIMEOUT_MS) { dialUpstream() }
                    } catch (cancellation: CancellationException) {
                        if (cancellation !is TimeoutCancellationException) throw cancellation
                        consecutiveFailures++
                        AppLogger.w(TAG, "upstream reconnect attempt $consecutiveFailures timed out")
                        null
                    } catch (error: Throwable) {
                        if (isFatalUpstreamError(error)) {
                            stopWithFatalError(friendlyErrorMessage(error))
                            return@launch
                        }
                        consecutiveFailures++
                        AppLogger.w(TAG, "upstream reconnect attempt $consecutiveFailures failed: ${error.message}")
                        null
                    }
                    val fresh = dialResult?.first

                    if (fresh == null) {

                        if (consecutiveFailures % RECONNECT_FAILURES_BEFORE_EDGE_ROTATION == 0) {
                            rotateCandidate()
                        }

                        if (consecutiveFailures == RECONNECT_FAILURES_BEFORE_WARNING) {
                            _lastError.value =
                                tr("Still trying to reconnect to the VPN server. Tap Disconnect to stop.")
                            AppLogger.e(
                                TAG,
                                "$consecutiveFailures consecutive reconnect failures; continuing to retry with backoff " +
                                    "(capped at ${RECONNECT_BACKOFF_CAP_MS / 1_000}s between attempts)",
                            )
                        }
                        val backoffMs = fullJitterBackoffMs(consecutiveFailures - 1, RECONNECT_BACKOFF_BASE_MS, RECONNECT_BACKOFF_CAP_MS)
                        val nudged = withTimeoutOrNull(backoffMs) { reconnectNudge.receive() } != null
                        if (nudged) AppLogger.i(TAG, "network or screen event during reconnect backoff; retrying now")
                        continue
                    }

                    if (myGeneration != connectionGeneration) {

                        AppLogger.i(TAG, "discarding stale reconnect from a torn-down session generation")
                        runCatching { fresh.close() }
                        return@launch
                    }
                    upstreamSession = fresh
                    _reconnecting.value = false
                    consecutiveFailures = 0
                    _lastError.value = null

                    statusLabel = connectedLabel()
                    updateNotification(statusLabel)
                    AppLogger.i(TAG, "upstream tunnel reconnected via ${activeCandidate().authority}")

                    startProxyPassRenewal(myGeneration, currentPassExpiry) { mintProxyPass() }
                }
            }
        }.onFailure { failure ->

            if (failure is CancellationException) {
                AppLogger.i(TAG, "connect: aborted because the connection was cancelled")
                releaseResources(detachResources(), stopNativeTunnel = true)
                return@onFailure
            }
            val message = if (failure is TimeoutCancellationException) {
                tr("Connection timed out. Check your network and try again.")
            } else {
                friendlyErrorMessage(failure)
            }
            AppLogger.e(TAG, "connect failed", failure)
            com.vauth.foxyvpn.data.ConnectTrace.step("FAILED: " + com.vauth.foxyvpn.data.ConnectTrace.chain(failure))
            _lastError.value = message
            teardown()
            exitForeground()
            releaseWakeLocks()
            stopSelf()
        }
        connectJob = null
    }

    private suspend fun resolveConnectCandidate(proxyStateStore: ProxyStateStore): ProxyCandidate {
        proxyStateStore.load()?.let { return it }
        AppLogger.i(TAG, "connect: no server previously selected; auto-selecting recommended location")
        val countries = withTimeout(SERVER_LIST_FETCH_TIMEOUT_MS) { ServerListClient().fetchCountries() }
        // پیش‌فرضِ اولین اتصال: از بین کشورهای رایگان (تا کاربر رایگان ناخواسته به سرور VIP وصل نشه)؛ اگه نبود، پیشنهادی
        val freePick = countries.filter { com.vauth.foxyvpn.ui.components.Perks.isFreeCountry(it.code) }
            .flatMap { ServerListClient.candidatesForCountry(countries, it.code) }.randomOrNull()
        val recommended = freePick ?: ServerListClient.candidatesForCountry(countries, RECOMMENDED_COUNTRY_CODE).randomOrNull()
        val chosen = recommended ?: countries.firstOrNull { it.code.isNotBlank() }?.let { country ->
            ServerListClient.candidatesForCountry(countries, country.code).randomOrNull()
        } ?: error(tr("No server selected and no servers are available. Choose a location first."))
        proxyStateStore.save(chosen)
        AppLogger.i(TAG, "connect: auto-selected ${chosen.authority} country=${chosen.countryCode}")
        return chosen
    }

    private suspend fun discoverAlternateCandidates(primary: ProxyCandidate): List<ProxyCandidate> {
        val attempt = runCatching {
            val countries = withTimeout(SERVER_LIST_FETCH_TIMEOUT_MS) { ServerListClient().fetchCountries() }
            val sameCity = ServerListClient.candidatesForCity(countries, primary.countryCode, primary.cityCode)
            val sameCountry = ServerListClient.candidatesForCountry(countries, primary.countryCode)
            val local = (sameCity + sameCountry)
                .distinctBy { it.authority }
                .filter { it.authority != primary.authority }
            // اتصال خودکار هوشمند: اگه کل اون کشور جواب نداد، به کشورهای دیگه‌ای که برای این کاربر مجازه برو
            // (اول رایگان‌ها؛ از هر کشور یک سرور) تا کاربر دستی دنبال سرور نگرده
            val abroad = countries
                .filter { it.code.isNotBlank() && it.code != RECOMMENDED_COUNTRY_CODE && !it.code.equals(primary.countryCode, true) &&
                    com.vauth.foxyvpn.ui.components.Perks.canUseCountry(this, it.code) }
                .sortedByDescending { com.vauth.foxyvpn.ui.components.Perks.isFreeCountry(it.code) }
                .mapNotNull { ServerListClient.candidatesForCountry(countries, it.code).randomOrNull() }
            // سقف کل MAX_ALTERNATE_EDGES: اول یکی از همون کشور، بعد کشورهای دیگه
            local.take(1) + abroad.take(MAX_ALTERNATE_EDGES - 1) + local.drop(1)
        }
        val failure = attempt.exceptionOrNull()
        if (failure is CancellationException && failure !is TimeoutCancellationException) throw failure
        if (failure != null) {
            AppLogger.w(TAG, "could not fetch alternate edges; staying with ${primary.authority}", failure)
            return emptyList()
        }
        return attempt.getOrDefault(emptyList())
    }

    private suspend fun resolveEdgeAddress(
        host: String,
        upstreamProxy: UpstreamProxyConfig?,
        dohEndpointAddresses: List<String>,
    ): String? {
        if (upstreamProxy != null) return null
        if (dohEndpointAddresses.isEmpty()) return null
        return EdgeAddressResolver.resolve(host, dohEndpointAddresses)
    }

    // تازه‌سازی توکن مستقل از تایم‌اوتِ وصل‌شدن اجرا می‌شود: اگر کند بود و تلاشِ وصل‌شدن لغو شد، همین کار ادامه می‌دهد
    // و تلاش بعدی به همان کار می‌پیوندد (قبلاً هر بار از صفر شروع و دوباره لغو می‌شد).
    private val tokenRefreshScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tokenRefreshJob: Deferred<RuntimeAuth?>? = null

    private suspend fun renewAccessToken(tokenStore: TokenStore): RuntimeAuth? {
        val job = synchronized(this) {
            tokenRefreshJob?.takeIf { it.isActive } ?: tokenRefreshScope.async {
                val attempt = runCatching {
                    withTimeout(TOKEN_REFRESH_TOTAL_TIMEOUT_MS) { FxaAuthRepository(tokenStore).refreshAccessToken() }
                }
                val failure = attempt.exceptionOrNull()
                if (failure != null) {
                    AppLogger.w(TAG, "renewing the account's access token failed", failure)
                    null
                } else {
                    attempt.getOrNull()
                }
            }.also { tokenRefreshJob = it }
        }
        return job.await()
    }

    private fun friendlyErrorMessage(error: Throwable): String = when (error) {
        is QuotaExceededError -> tr("Your VPN quota is exhausted. Try again later.")
        is TokenInvalidError -> tr("Your session was rejected. Please sign in again.")
        is TimeoutCancellationException -> tr("the connection timed out")
        else -> {
            val untrusted = generateSequence(error) { it.cause }.take(8).any {
                it is java.security.cert.CertPathValidatorException || it is java.security.cert.CertificateException
            }
            val base = error.message ?: (error::class.simpleName ?: tr("Connection failed"))
            if (untrusted) {
                trf("%s (this device does not trust the VPN server's certificate; updating Android or the device's date/time may help)", base)
            } else {
                base
            }
        }
    }

    private fun establishTun(excludedApps: Set<String>, customDnsServer: String?): ParcelFileDescriptor? {
        val dnsServer = customDnsServer ?: HevSocks5TunnelConfig.MAPDNS_ADDRESS
        if (customDnsServer != null) {
            AppLogger.i(TAG, "establishTun: dns=$customDnsServer (user-selected, resolved over the tunnel)")
        } else {
            AppLogger.i(TAG, "establishTun: dns=mapdns (${HevSocks5TunnelConfig.MAPDNS_ADDRESS}), resolved on-device")
        }
        return Builder()
            .setSession("Noor VPN")
            .addAddress(HevSocks5TunnelConfig.TUN_ADDRESS, 32)
            .addRoute("0.0.0.0", 0)
            .apply {

                val ipv6Address = runCatching {
                    addAddress(TUN_ADDRESS_IPV6, TUN_PREFIX_LENGTH_IPV6)
                }.onFailure {
                    AppLogger.w(
                        TAG,
                        "could not add an IPv6 address to the TUN interface; IPv6 will be captured by the " +
                            "tunnel's default route and dropped rather than sent in the clear",
                        it,
                    )
                }

                runCatching { addRoute("::", 0) }.onFailure {
                    AppLogger.e(
                        TAG,
                        "could not claim the IPv6 default route; IPv6 traffic may bypass the tunnel and leak " +
                            "the device's real address",
                        it,
                    )
                }
                if (ipv6Address.isFailure) {
                    AppLogger.i(TAG, "establishTun: IPv6 is routed into the tunnel and blackholed (no IPv6 address)")
                }
            }
            .addDnsServer(dnsServer)

            .setMtu(SettingsStore(applicationContext).customMtu)
            .setBlocking(true)
            .apply {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    runCatching { setMetered(false) }
                        .onFailure { AppLogger.d(TAG, "could not mark the tunnel as unmetered: ${it.message}") }
                }
            }
            .apply {
                runCatching { addDisallowedApplication(packageName) }
                    .onFailure { AppLogger.w(TAG, "failed to exclude own app from the VPN tunnel", it) }
                for (excludedPackage in excludedApps) {
                    runCatching { addDisallowedApplication(excludedPackage) }
                        .onFailure { AppLogger.w(TAG, "failed to exclude $excludedPackage from the VPN tunnel (app may be uninstalled)", it) }
                }
            }
            .establish()
    }

    private fun teardown() {
        connectionGeneration++
        watchdogJob?.cancel()
        watchdogJob = null
        releaseResources(detachResources(), stopNativeTunnel = true)
        _state.value = ConnectionState.DISCONNECTED
    }

    private fun detachResources(): SessionResources {
        speedJob?.cancel()
        speedJob = null

        tokenRenewalJob?.cancel()
        tokenRenewalJob = null
        val detached = SessionResources(tunFd, socksServer, httpProxyServer, upstreamSession)
        tunFd = null
        tunnelInterfaceActive = false
        socksServer = null
        httpProxyServer = null
        upstreamSession = null
        return detached
    }

    private fun releaseResources(resources: SessionResources, stopNativeTunnel: Boolean) {
        if (resources.isEmpty && !stopNativeTunnel) return
        if (stopNativeTunnel) {
            // توقف هم‌زمان از دو ترد می‌تواند کد نِیتیو را کرش دهد
            synchronized(HevSocks5Tunnel) {
                runCatching { HevSocks5Tunnel.stop() }.onFailure { AppLogger.w(TAG, "error stopping tun2socks tunnel", it) }
            }
        }
        stopLocalServers(resources)
        runCatching { resources.upstreamSession?.close() }.onFailure { AppLogger.w(TAG, "error closing upstream session", it) }
        runCatching { resources.tunFd?.close() }.onFailure { AppLogger.w(TAG, "error closing TUN interface", it) }
    }

    private fun stopLocalServers(resources: SessionResources) {
        runCatching { resources.socksServer?.stop() }.onFailure { AppLogger.w(TAG, "error stopping local SOCKS5 server", it) }
        runCatching { resources.httpProxyServer?.stop() }.onFailure { AppLogger.w(TAG, "error stopping local HTTP proxy server", it) }
    }

    /** پورت محلی ممکن است چند لحظه هنوز اشغال باشد؛ قبل از خطا دادن چند بار دوباره امتحان می‌کنیم. */
    private suspend fun startWithBindRetry(start: () -> Unit) {
        repeat(5) {
            try {
                start()
                return
            } catch (e: java.net.BindException) {
                AppLogger.w(TAG, "local proxy port still busy; retrying: ${e.message}")
                delay(600L)
            }
        }
        start()
    }

    /** شبکه‌های VPN فعال و صاحبشان (uid/نام بسته)؛ برای پیدا کردن برنامه‌ای که اجازه‌ی VPN را می‌گیرد. */
    private fun describeVpnHolders(): String = runCatching {
        val cm = getSystemService(ConnectivityManager::class.java)
        val out = mutableListOf<String>()
        for (n in cm.allNetworks) {
            val caps = cm.getNetworkCapabilities(n) ?: continue
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue
            val uid = if (Build.VERSION.SDK_INT >= 31) caps.ownerUid else -1
            val pk = if (uid >= 0) packageManager.getPackagesForUid(uid)?.joinToString("+") else null
            out += "uid=$uid pkg=${pk ?: "?"}${if (uid == android.os.Process.myUid()) " (ours)" else ""}"
        }
        if (out.isEmpty()) "none" else out.joinToString(" | ")
    }.getOrElse { "n/a (${it.javaClass.simpleName})" }

    override fun onRevoke() {
        AppLogger.w(TAG, "onRevoke: vpn-holders now = ${describeVpnHolders()} | ours uid=${android.os.Process.myUid()}")
        AppLogger.w(TAG, "onRevoke: " + com.vauth.foxyvpn.data.SystemWatch.snapshotAtRevoke(this))
        // اگر اجازه‌ی VPN هنوز مال ماست (برنامه‌ی دیگری نگرفته؛ مثلاً بعد از ری‌استارت گوشی سیستم/Google Play Services بی‌دلیل قطعش می‌کنه)
        // خودمان دوباره وصل می‌شیم؛ حداکثر ۳ بار در ۱۰ دقیقه؛ با تأخیر کم تا کاربر قطعی حس نکنه
        val stillOurs = runCatching { VpnService.prepare(this) == null }.getOrDefault(false)
        val nowMs = System.currentTimeMillis()
        revokeRetries.removeAll { nowMs - it > 10 * 60_000L }
        val retry = stillOurs && revokeRetries.size < 3
        requestDisconnect("VPN permission was revoked by the system" + if (retry) " (permission still ours → auto-reconnect)" else "")
        if (retry) {
            revokeRetries.add(nowMs)
            val appCtx = applicationContext
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching { start(appCtx) }.onFailure { AppLogger.w(TAG, "auto-reconnect after revoke failed", it) }
            }, 800L)
        }
        super.onRevoke()
    }

    private fun startSpeedUpdates() {
        speedJob?.cancel()
        speedJob = scope.launch {
            while (isActive) {
                delay(SPEED_UPDATE_INTERVAL_MS)
                if (_state.value != ConnectionState.CONNECTED) continue
                // مجموع دیتای مصرف‌شده از اول اتصال (نه سرعت لحظه‌ای که اغلب صفر می‌شد)
                val stats = HevSocks5Tunnel.stats()
                updateNotification(
                    statusLabel,
                    "\u2193 ${formatTotalBytes(stats[3])}  \u2191 ${formatTotalBytes(stats[1])}",
                )
            }
        }
    }

    /** حجم کل با واحد مناسب، مثل 12.3 MB (بدون کلمه‌ی Total). */
    private fun formatTotalBytes(bytes: Long): String {
        val value = bytes.coerceAtLeast(0).toDouble()
        return when {
            value < 1_024.0 -> "${value.toLong()} B"
            value < 1_024.0 * 1_024.0 -> String.format(java.util.Locale.US, "%.1f KB", value / 1_024.0)
            value < 1_024.0 * 1_024.0 * 1_024.0 -> String.format(java.util.Locale.US, "%.1f MB", value / (1_024.0 * 1_024.0))
            else -> String.format(java.util.Locale.US, "%.2f GB", value / (1_024.0 * 1_024.0 * 1_024.0))
        }
    }

    private fun buildNotification(text: String, subText: String? = null): Notification {
        val openIntent = PendingIntent.getActivity(
            this, REQUEST_CODE_OPEN, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val disconnectIntent = PendingIntent.getService(
            this, REQUEST_CODE_DISCONNECT, Intent(this, FoxyVpnService::class.java).setAction(ACTION_DISCONNECT),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val builder = NotificationCompat.Builder(this, FoxyVpnApp.VPN_NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Noor VPN")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_fox_mono)
            .setContentIntent(openIntent)
            .setOngoing(true)

            .setOnlyAlertOnce(true)

            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

            .setLocalOnly(true)

            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, tr("Disconnect"), disconnectIntent)
        if (subText != null) {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText("$text\n$subText"))
        }
        return builder.build()
    }

    private fun enterForeground(text: String) {
        foregroundActive = true
        lastNotificationText = text
        startForeground(NOTIFICATION_ID, buildNotification(text))
    }

    private fun exitForeground() {
        foregroundActive = false
        lastNotificationText = null
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
    }

    private fun updateNotification(text: String, subText: String? = null) {
        if (!foregroundActive) return
        val key = if (subText == null) text else "$text\n$subText"
        if (key == lastNotificationText) return
        lastNotificationText = key
        val manager = getSystemService(NotificationManager::class.java) ?: return
        runCatching { manager.notify(NOTIFICATION_ID, buildNotification(text, subText)) }
    }

    companion object {
        const val ACTION_CONNECT = "com.vauth.foxyvpn.action.CONNECT"
        const val ACTION_DISCONNECT = "com.vauth.foxyvpn.action.DISCONNECT"
        private const val NOTIFICATION_ID = 1
        private const val REQUEST_CODE_OPEN = 0
        private const val REQUEST_CODE_DISCONNECT = 1

        private val _state = MutableStateFlow(ConnectionState.DISCONNECTED)
        val state: StateFlow<ConnectionState> = _state

        /** تونل وسط کار قطع شده و داره دوباره وصل می‌شه (state همچنان CONNECTED می‌مونه). فقط برای نمایش. */
        private val _reconnecting = MutableStateFlow(false)
        val reconnecting: StateFlow<Boolean> = _reconnecting

        private val _lastError = MutableStateFlow<String?>(null)
        val lastError: StateFlow<String?> = _lastError

        @Volatile
        private var instance: FoxyVpnService? = null

        /** وضعیت زنده‌ی Always-on / Block از خود سیستم؛ فقط وقتی سرویس در حال اجراست. */
        fun liveSystemFlags(): com.vauth.foxyvpn.data.SystemVpnState.Snapshot? {
            val svc = instance ?: return null
            if (Build.VERSION.SDK_INT < 29) return null
            return runCatching {
                com.vauth.foxyvpn.data.SystemVpnState.Snapshot(svc.isAlwaysOn, svc.isLockdownEnabled)
            }.getOrNull()
        }

        /** نوتیف جامانده از پروسه‌ی قبلیِ کشته‌شده را پاک می‌کند (وقتی VPN وصل نیست). */
        fun clearStaleNotification(context: Context) {
            if (state.value != ConnectionState.DISCONNECTED || instance != null) return
            runCatching {
                context.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
            }
        }

        private val revokeRetries = java.util.Collections.synchronizedList(mutableListOf<Long>())

        fun start(context: Context) {
            context.startForegroundService(Intent(context, FoxyVpnService::class.java).setAction(ACTION_CONNECT))
        }

        /** قطع اتصال با پیام قابل‌نمایش (مثلاً وقتی سقف حجم پر شد). */
        fun disconnectWithMessage(context: Context, message: String) {
            _lastError.value = message
            stop(context)
        }

        fun stop(context: Context) {

            val intent = Intent(context, FoxyVpnService::class.java).setAction(ACTION_DISCONNECT)
            runCatching { context.startService(intent) }
                .onFailure {
                    AppLogger.w(TAG, "could not deliver the disconnect intent; the service is not running", it)
                }
        }
    }
}
