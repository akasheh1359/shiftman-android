package com.example.core.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.VisibleForTesting
import com.example.BuildConfig
import com.example.core.licensing.StoreType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.InetAddress
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.HttpsURLConnection

/**
 * Unified, resilient, offline-safe manager for automatic and manual app update checks,
 * independent per-store source resolution (Cafe Bazaar / Myket), session/cooldown state,
 * and developer support email.
 *
 * Independent update sources:
 * - **Cafe Bazaar (`StoreType.CAFE_BAZAAR`)**:
 *   No undocumented Cafe Bazaar REST API is called. Remote automatic update checks for
 *   Cafe Bazaar use a self-hosted static HTTPS JSON file matching `updates/bazaar.json`
 *   (configured via [DEFAULT_BAZAAR_UPDATE_CHECK_URL] / [bazaarUpdateCheckUrlProvider]).
 *   When no HTTPS JSON URL is configured yet, automatic checks stay silent and manual
 *   checks report [UpdateCheckStatus.NO_SOURCE_CONFIGURED] while still letting the user
 *   open the official Cafe Bazaar store page directly.
 * - **Myket (`StoreType.MYKET`)**:
 *   Queries the official live HTTPS app page ([MYKET_APP_PAGE_BASE_URL]`<packageName>`),
 *   extracts the embedded Schema.org `SoftwareApplication` JSON-LD `softwareVersion` and
 *   release notes from `whats-new`, and compares semantic version numbers strictly against
 *   [installedVersionName] (without fabricating a `versionCode`, since Myket's public page
 *   does not expose numeric `versionCode`).
 * - **Optional custom HTTPS JSON override**:
 *   [bazaarUpdateCheckUrlProvider], [myketUpdateCheckUrlProvider], or the legacy global
 *   [updateCheckUrlProvider] can be pointed at separate hosted HTTPS JSON files
 *   (see `updates/bazaar.json` and `updates/myket.json` in the repository root).
 *   Expected schema:
 *   ```json
 *   {
 *     "packageName": "com.shahab.shiftneghar.app",
 *     "versionCode": 109,
 *     "versionName": "1.0.8",
 *     "releaseNotes": "...",
 *     "storeUrl": "https://cafebazaar.ir/app/com.shahab.shiftneghar.app"
 *   }
 *   ```
 */
object AppUpdateManager {

    private const val TAG = "AppUpdateManager"

    /** Official Developer Support Email */
    const val SUPPORT_EMAIL = "itlearn1359@gmail.com"

    /** Official published application package ID on Cafe Bazaar & Myket */
    const val PUBLISHED_PACKAGE_NAME = "com.shahab.shiftneghar.app"

    /** Official live Myket HTTPS app page base URL (contains Schema.org JSON-LD softwareVersion) */
    const val MYKET_APP_PAGE_BASE_URL = "https://myket.ir/app/"

    /**
     * Hosted HTTPS JSON endpoint for the Cafe Bazaar flavor/store (`updates/bazaar.json`).
     * Intentionally left blank until the final self-hosted HTTPS URL is provided.
     * Does NOT fall back to any undocumented Cafe Bazaar internal API.
     */
    const val DEFAULT_BAZAAR_UPDATE_CHECK_URL = ""

    /** Default independent HTTPS endpoint for the Myket flavor/store */
    const val DEFAULT_MYKET_UPDATE_CHECK_URL = "${MYKET_APP_PAGE_BASE_URL}$PUBLISHED_PACKAGE_NAME"

    /**
     * Optional global custom HTTPS JSON override URL.
     * Kept blank by default so each store independently uses its own HTTPS source.
     */
    const val DEFAULT_UPDATE_CHECK_URL = ""

    /** SharedPreferences file for update metadata */
    private const val PREFS_NAME = "app_update_prefs"
    private const val KEY_LAST_CHECK_TIME_MS = "last_check_time_ms"
    private const val KEY_LAST_NOTIFIED_VERSION_CODE = "last_notified_version_code"
    private const val KEY_LAST_NOTIFIED_KEY = "last_notified_key"
    private const val KEY_LAST_NOTIFIED_TIME_MS = "last_notified_time_ms"
    private const val KEY_DISMISSED_VERSION_CODE = "dismissed_version_code"
    private const val KEY_DISMISSED_KEY = "dismissed_key"
    private const val KEY_DISMISSED_TIME_MS = "dismissed_time_ms"

    /** Cooldown between automatic background/foreground update checks (6 hours) */
    const val AUTO_CHECK_COOLDOWN_MS = 6L * 60L * 60L * 1000L

    /** Strict HTTP timeouts and bounded response cap */
    private const val HTTP_CONNECT_TIMEOUT_MS = 5_000
    private const val HTTP_READ_TIMEOUT_MS = 5_000
    private const val MAX_RESPONSE_BYTES = 512 * 1024
    private const val MAX_RELEASE_NOTES_LENGTH = 1_200

    private val BAZAAR_ALLOWED_HOSTS = setOf("cafebazaar.ir", "www.cafebazaar.ir")
    private val MYKET_ALLOWED_HOSTS = setOf("myket.ir", "www.myket.ir")
    private val NUMERIC_VERSION_REGEX = Regex("^[0-9]+(?:\\.[0-9]+){0,4}$")
    private val LD_JSON_SCRIPT_REGEX = Regex(
        """<script\b[^>]*type\s*=\s*["']application/ld\+json["'][^>]*>(.*?)</script>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val MYKET_WHATS_NEW_REGEX = Regex(
        """<div\b[^>]*class\s*=\s*["'][^"']*\bwhats-new\b[^"']*["'][^>]*>(.*?)</div>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val HTML_LINE_BREAK_REGEX = Regex(
        """<\s*(?:br\s*/?|/\s*p|/\s*div|/\s*li)\s*>""",
        RegexOption.IGNORE_CASE
    )
    private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
    private val NUMERIC_HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")
    private val NUMERIC_DEC_ENTITY_REGEX = Regex("""&#([0-9]+);""")
    private val MULTI_SPACE_REGEX = Regex("""[ \t]{2,}""")
    private val MULTI_NEWLINE_REGEX = Regex("""\n{3,}""")

    private val checkMutex = Mutex()
    private val isCheckInFlight = AtomicBoolean(false)

    @Volatile
    private var sessionDismissedVersionCode: Int? = null

    @Volatile
    private var sessionDismissedKey: String? = null

    @Volatile
    private var hasCompletedOnlineCheckThisSession: Boolean = false

    @VisibleForTesting
    internal var updateCheckUrlProvider: () -> String = { DEFAULT_UPDATE_CHECK_URL }

    @VisibleForTesting
    internal var bazaarUpdateCheckUrlProvider: () -> String = { DEFAULT_BAZAAR_UPDATE_CHECK_URL }

    @VisibleForTesting
    internal var myketUpdateCheckUrlProvider: () -> String = { DEFAULT_MYKET_UPDATE_CHECK_URL }

    @VisibleForTesting
    internal var remotePayloadFetcher: (suspend (url: String) -> String?)? = null

    @VisibleForTesting
    internal var installedVersionCodeProvider: () -> Int = { BuildConfig.VERSION_CODE }

    @VisibleForTesting
    internal var installedVersionNameProvider: () -> String = { BuildConfig.VERSION_NAME }

    @VisibleForTesting
    internal var buildFlavorProvider: () -> String = { BuildConfig.FLAVOR }

    @VisibleForTesting
    internal var clockMsProvider: () -> Long = { System.currentTimeMillis() }

    /**
     * Source protocol used to fetch and parse the latest version metadata.
     */
    internal enum class SourceKind {
        CUSTOM_JSON,
        MYKET_APP_PAGE
    }

    internal data class ResolvedEndpoint(
        val url: String,
        val sourceKind: SourceKind
    )

    /**
     * Outcome status of an update check invocation.
     */
    enum class UpdateCheckStatus {
        UPDATE_AVAILABLE,
        UP_TO_DATE,
        NO_SOURCE_CONFIGURED,
        OFFLINE,
        ERROR,
        SKIPPED_COOLDOWN
    }

    /**
     * Data class holding update status and metadata.
     *
     * Note: [latestVersionCode] is `0` when the remote source does not expose numeric
     * `versionCode` (such as Myket's public web page); in that case comparisons and
     * session dismissals use normalized [latestVersionName] via [updateKey].
     */
    data class UpdateInfo(
        val isUpdateAvailable: Boolean,
        val latestVersionName: String,
        val latestVersionCode: Int,
        val releaseNotes: String = "",
        val storeUrl: String = "",
        val storeType: StoreType? = null,
        val status: UpdateCheckStatus = if (isUpdateAvailable) {
            UpdateCheckStatus.UPDATE_AVAILABLE
        } else {
            UpdateCheckStatus.UP_TO_DATE
        },
        val isEndpointConfigured: Boolean = true,
        val sourceUrl: String = ""
    ) {
        /** Stable identifier for prompt/dismiss tracking across versionCode & versionName sources */
        val updateKey: String
            get() = if (latestVersionCode > 0) {
                "code:$latestVersionCode"
            } else {
                "ver:${normalizeVersionName(latestVersionName)}"
            }
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun installedVersionCode(): Int = installedVersionCodeProvider()

    fun installedVersionName(): String = installedVersionNameProvider()

    /**
     * Resolves the independent HTTPS endpoint for the detected [storeType].
     * Never mixes Cafe Bazaar and Myket sources.
     */
    internal fun resolveEndpoint(storeType: StoreType?): ResolvedEndpoint? {
        val globalOverride = updateCheckUrlProvider().trim()
        if (globalOverride.isNotEmpty()) {
            return ResolvedEndpoint(globalOverride, SourceKind.CUSTOM_JSON)
        }

        return when (storeType) {
            StoreType.CAFE_BAZAAR -> {
                val url = bazaarUpdateCheckUrlProvider().trim()
                if (url.isBlank()) {
                    null
                } else {
                    ResolvedEndpoint(url, SourceKind.CUSTOM_JSON)
                }
            }
            StoreType.MYKET -> {
                val url = myketUpdateCheckUrlProvider().trim()
                if (url.isBlank()) {
                    null
                } else if (isMyketAppPageUrl(url)) {
                    ResolvedEndpoint(url, SourceKind.MYKET_APP_PAGE)
                } else {
                    ResolvedEndpoint(url, SourceKind.CUSTOM_JSON)
                }
            }
            StoreType.LOCAL_KEY, null -> null
        }
    }

    fun isRemoteSourceConfigured(storeType: StoreType? = null): Boolean {
        if (remotePayloadFetcher != null) return true
        val resolved = resolveEndpoint(storeType)
        if (resolved != null) return isValidHttpsRemoteUrl(resolved.url)
        // When storeType is not yet known, report whether at least one default store source exists.
        return storeType == null &&
            (isValidHttpsRemoteUrl(bazaarUpdateCheckUrlProvider().trim()) ||
                isValidHttpsRemoteUrl(myketUpdateCheckUrlProvider().trim()))
    }

    /**
     * Validates that [urlString] is a strict `https://` URL pointing to a public host
     * (no userinfo, no HTTP downgrade, no loopback/private/link-local addresses).
     */
    internal fun isValidHttpsRemoteUrl(urlString: String): Boolean {
        if (urlString.isBlank() || urlString.any { it.isWhitespace() }) return false
        return try {
            val parsed = URL(urlString)
            if (!parsed.protocol.equals("https", ignoreCase = true)) return false
            if (!parsed.userInfo.isNullOrEmpty()) return false
            val host = parsed.host?.lowercase()?.trimEnd('.') ?: return false
            if (host.isBlank()) return false
            if (host == "localhost" || host.endsWith(".local")) return false
            if (isDisallowedIpLiteral(host)) return false
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun isDisallowedIpLiteral(host: String): Boolean {
        val unwrapped = host.removePrefix("[").removeSuffix("]")
        val looksLikeIpv4 = unwrapped.all { it.isDigit() || it == '.' }
        val looksLikeIpv6 = unwrapped.contains(':')
        if (!looksLikeIpv4 && !looksLikeIpv6) return false
        return try {
            val addr = InetAddress.getByName(unwrapped)
            addr.isLoopbackAddress ||
                addr.isAnyLocalAddress ||
                addr.isLinkLocalAddress ||
                addr.isSiteLocalAddress ||
                addr.isMulticastAddress
        } catch (_: Exception) {
            true
        }
    }

    private fun isMyketAppPageUrl(urlString: String): Boolean {
        return try {
            val parsed = URL(urlString)
            parsed.protocol.equals("https", ignoreCase = true) &&
                parsed.host.lowercase() in MYKET_ALLOWED_HOSTS &&
                parsed.path.startsWith("/app/")
        } catch (_: Exception) {
            false
        }
    }

    private fun isAllowedStoreUrl(urlString: String, storeType: StoreType?): Boolean {
        if (!isValidHttpsRemoteUrl(urlString)) return false
        return try {
            val host = URL(urlString).host.lowercase().trimEnd('.')
            when (storeType) {
                StoreType.CAFE_BAZAAR -> host in BAZAAR_ALLOWED_HOSTS
                StoreType.MYKET -> host in MYKET_ALLOWED_HOSTS
                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks whether device currently has active internet connectivity.
     */
    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
        } catch (e: SecurityException) {
            Log.w(TAG, "Missing ACCESS_NETWORK_STATE permission for connectivity check", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking network connectivity", e)
            false
        }
    }

    /**
     * Registers a lifecycle-safe listener that invokes [onReconnected] only on an actual
     * offline -> online transition (never double-fires when the device is already online).
     *
     * Returns an unregister lambda to be invoked in DisposableEffect / onDestroy.
     */
    fun registerNetworkReconnectListener(
        context: Context,
        onReconnected: () -> Unit
    ): () -> Unit {
        val appContext = context.applicationContext
        val cm = try {
            appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        } catch (e: Exception) {
            Log.w(TAG, "ConnectivityManager unavailable", e)
            return {}
        } ?: return {}

        val wasOffline = AtomicBoolean(!isNetworkAvailable(appContext))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (wasOffline.compareAndSet(true, false)) {
                    onReconnected()
                }
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                if (hasInternet && wasOffline.compareAndSet(true, false)) {
                    onReconnected()
                }
            }

            override fun onLost(network: Network) {
                if (!isNetworkAvailable(appContext)) {
                    wasOffline.set(true)
                }
            }
        }

        return try {
            cm.registerDefaultNetworkCallback(callback)
            var unregistered = false
            {
                if (!unregistered) {
                    unregistered = true
                    try {
                        cm.unregisterNetworkCallback(callback)
                    } catch (e: Exception) {
                        Log.d(TAG, "NetworkCallback already unregistered", e)
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Cannot register network callback without ACCESS_NETWORK_STATE", e)
            return {}
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register network reconnect listener", e)
            return {}
        }
    }

    /**
     * Checks whether the app should run an automatic check right now, respecting cooldown.
     */
    fun shouldRunAutoCheck(context: Context, isColdStart: Boolean = false): Boolean {
        if (!isNetworkAvailable(context)) return false
        if (isCheckInFlight.get()) return false
        if (isColdStart && !hasCompletedOnlineCheckThisSession) return true
        val lastCheck = getLastCheckTimeMs(context)
        if (lastCheck <= 0L) return true
        return (clockMsProvider() - lastCheck) >= AUTO_CHECK_COOLDOWN_MS
    }

    /**
     * Unified update check for both automatic (startup/resume/reconnect) and manual (Settings) triggers.
     *
     * - Guaranteed single-flight: concurrent calls will not send duplicate network requests.
     * - Queries ONLY the endpoint matching the detected store (Cafe Bazaar or Myket).
     * - Background thread (`Dispatchers.IO`) with strict HTTPS, timeouts, and bounded response reads.
     * - Silent on offline/errors when [force] is `false`.
     * - Returns detailed [UpdateInfo] (with [UpdateCheckStatus]) when [force] is `true`.
     */
    suspend fun checkForUpdate(
        context: Context,
        force: Boolean = false,
        isColdStart: Boolean = false
    ): UpdateInfo? = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val storeType = detectStoreSource(appContext)
        val currentCode = installedVersionCode()
        val currentName = installedVersionName()
        val defaultStoreUrl = getStoreUrl(appContext, storeType)
        val resolved = resolveEndpoint(storeType)
        val fetcher = remotePayloadFetcher
        val endpointValid = fetcher != null || (resolved != null && isValidHttpsRemoteUrl(resolved.url))

        if (!isNetworkAvailable(appContext)) {
            Log.d(TAG, "Offline: skipping update check silently.")
            return@withContext if (force) {
                UpdateInfo(
                    isUpdateAvailable = false,
                    latestVersionName = currentName,
                    latestVersionCode = currentCode,
                    storeUrl = defaultStoreUrl,
                    storeType = storeType,
                    status = UpdateCheckStatus.OFFLINE,
                    isEndpointConfigured = endpointValid,
                    sourceUrl = resolved?.url.orEmpty()
                )
            } else {
                null
            }
        }

        if (!force && !shouldRunAutoCheck(appContext, isColdStart = isColdStart)) {
            return@withContext null
        }

        if (!checkMutex.tryLock()) {
            Log.d(TAG, "Update check already in progress; skipping duplicate request.")
            return@withContext null
        }

        isCheckInFlight.set(true)
        try {
            val now = clockMsProvider()

            // Honest behavior when no matching store source or valid HTTPS endpoint exists
            if (resolved == null || !endpointValid) {
                recordCheckTimestamp(appContext, now)
                hasCompletedOnlineCheckThisSession = true
                return@withContext if (force) {
                    UpdateInfo(
                        isUpdateAvailable = false,
                        latestVersionName = currentName,
                        latestVersionCode = currentCode,
                        releaseNotes = "",
                        storeUrl = defaultStoreUrl,
                        storeType = storeType,
                        status = UpdateCheckStatus.NO_SOURCE_CONFIGURED,
                        isEndpointConfigured = false
                    )
                } else {
                    null
                }
            }

            val targetPackage = resolveTargetPackageName(appContext)
            val rawPayload = try {
                fetcher?.invoke(resolved.url) ?: fetchRemotePayload(resolved, targetPackage)
            } catch (e: Exception) {
                Log.w(TAG, "Network error while checking for updates", e)
                null
            }

            if (rawPayload.isNullOrBlank()) {
                return@withContext if (force) {
                    UpdateInfo(
                        isUpdateAvailable = false,
                        latestVersionName = currentName,
                        latestVersionCode = currentCode,
                        storeUrl = defaultStoreUrl,
                        storeType = storeType,
                        status = UpdateCheckStatus.ERROR,
                        isEndpointConfigured = true,
                        sourceUrl = resolved.url
                    )
                } else {
                    null
                }
            }

            val parsed = parseRemotePayload(
                rawPayload = rawPayload,
                resolved = resolved,
                context = appContext,
                storeType = storeType,
                targetPackage = targetPackage,
                allowTestFlatJsonFallback = fetcher != null
            )

            if (parsed == null) {
                return@withContext if (force) {
                    UpdateInfo(
                        isUpdateAvailable = false,
                        latestVersionName = currentName,
                        latestVersionCode = currentCode,
                        storeUrl = defaultStoreUrl,
                        storeType = storeType,
                        status = UpdateCheckStatus.ERROR,
                        isEndpointConfigured = true,
                        sourceUrl = resolved.url
                    )
                } else {
                    null
                }
            }

            recordCheckTimestamp(appContext, now)
            hasCompletedOnlineCheckThisSession = true
            return@withContext parsed
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected exception during update check", e)
            return@withContext if (force) {
                UpdateInfo(
                    isUpdateAvailable = false,
                    latestVersionName = currentName,
                    latestVersionCode = currentCode,
                    storeUrl = defaultStoreUrl,
                    storeType = storeType,
                    status = UpdateCheckStatus.ERROR,
                    isEndpointConfigured = endpointValid,
                    sourceUrl = resolved?.url.orEmpty()
                )
            } else {
                null
            }
        } finally {
            isCheckInFlight.set(false)
            checkMutex.unlock()
        }
    }

    private fun resolveTargetPackageName(context: Context): String {
        val pkg = context.packageName.trim()
        return if (pkg.isNotEmpty() && pkg != "com.example") pkg else PUBLISHED_PACKAGE_NAME
    }

    private fun parseRemotePayload(
        rawPayload: String,
        resolved: ResolvedEndpoint,
        context: Context,
        storeType: StoreType?,
        targetPackage: String,
        allowTestFlatJsonFallback: Boolean
    ): UpdateInfo? {
        val parsed = when (resolved.sourceKind) {
            SourceKind.MYKET_APP_PAGE -> {
                parseMyketAppPageHtml(rawPayload, context, targetPackage, resolved.url)
                    ?: if (allowTestFlatJsonFallback) {
                        parseUpdateJson(rawPayload, context, storeType, resolved.url)
                    } else {
                        null
                    }
            }
            SourceKind.CUSTOM_JSON -> parseUpdateJson(rawPayload, context, storeType, resolved.url)
        }
        return parsed
    }

    /**
     * Parses a custom per-store HTTPS JSON payload into [UpdateInfo].
     *
     * Supports:
     * - `store` (required String: `"bazaar"` for Cafe Bazaar, `"myket"` for Myket; must match [storeType])
     * - `versionCode` (Int > 0) compared strictly against [installedVersionCode]
     * - `versionName` (String, normalized) compared strictly if `versionCode` is omitted
     * - `releaseNotes` (optional plain-text string)
     * - `storeUrl` (optional HTTPS URL restricted to the matching store domain)
     * - `packageName` (optional; if present, must match the app's package ID)
     */
    internal fun parseUpdateJson(
        rawJson: String,
        context: Context,
        storeType: StoreType? = detectStoreSource(context),
        sourceUrl: String = ""
    ): UpdateInfo? {
        return try {
            val expectedStore = when (storeType) {
                StoreType.CAFE_BAZAAR -> "bazaar"
                StoreType.MYKET -> "myket"
                StoreType.LOCAL_KEY, null -> return null
            }

            val json = JSONObject(rawJson)
            val rawStore = json.opt("store")
            val payloadStore = (rawStore as? String)?.trim()?.lowercase().orEmpty()
            if (payloadStore != expectedStore) {
                Log.w(
                    TAG,
                    "Ignoring update payload with missing or mismatched store: '$payloadStore' (expected '$expectedStore')"
                )
                return null
            }

            val targetPackage = resolveTargetPackageName(context)
            val payloadPackage = json.optString("packageName", "").trim()
            if (payloadPackage.isNotEmpty() && payloadPackage != targetPackage) {
                Log.w(TAG, "Ignoring update payload for mismatched package: $payloadPackage")
                return null
            }

            val hasVersionCode = json.has("versionCode") || json.has("latestVersionCode")
            val latestCode = when {
                json.has("versionCode") -> {
                    val rawVal = json.opt("versionCode")
                    if (rawVal is Number) rawVal.toInt() else -1
                }
                json.has("latestVersionCode") -> {
                    val rawVal = json.opt("latestVersionCode")
                    if (rawVal is Number) rawVal.toInt() else -1
                }
                else -> 0
            }
            if (hasVersionCode && latestCode <= 0) return null

            val rawName = when {
                json.has("versionName") -> json.optString("versionName", "")
                json.has("latestVersionName") -> json.optString("latestVersionName", "")
                else -> ""
            }
            val latestName = normalizeVersionName(rawName).ifBlank {
                if (hasVersionCode) installedVersionName() else return null
            }

            val isNewer = if (latestCode > 0) {
                latestCode > installedVersionCode()
            } else {
                val cmp = compareVersionNames(latestName, installedVersionName()) ?: return null
                cmp > 0
            }

            val releaseNotes = sanitizeHtmlToPlainText(json.optString("releaseNotes", ""))
            val payloadStoreUrl = json.optString("storeUrl", "").trim()
            val resolvedStoreUrl = if (isAllowedStoreUrl(payloadStoreUrl, storeType)) {
                payloadStoreUrl
            } else {
                getStoreUrl(context, storeType)
            }

            UpdateInfo(
                isUpdateAvailable = isNewer,
                latestVersionName = latestName,
                latestVersionCode = latestCode,
                releaseNotes = releaseNotes,
                storeUrl = resolvedStoreUrl,
                storeType = storeType,
                status = if (isNewer) {
                    UpdateCheckStatus.UPDATE_AVAILABLE
                } else {
                    UpdateCheckStatus.UP_TO_DATE
                },
                isEndpointConfigured = true,
                sourceUrl = sourceUrl
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse update JSON payload", e)
            null
        }
    }

    /**
     * Parses the official Myket app web page by extracting the embedded Schema.org JSON-LD
     * `SoftwareApplication.softwareVersion` and the `whats-new` release notes block.
     *
     * Does NOT invent a `versionCode`; sets `latestVersionCode = 0` and compares normalized
     * semantic version numbers strictly against [installedVersionName].
     */
    internal fun parseMyketAppPageHtml(
        html: String,
        context: Context,
        targetPackage: String = resolveTargetPackageName(context),
        sourceUrl: String = "$MYKET_APP_PAGE_BASE_URL$targetPackage"
    ): UpdateInfo? {
        return try {
            var matchedVersion: String? = null
            val expectedPrefix = "https://myket.ir/app/$targetPackage"

            for (match in LD_JSON_SCRIPT_REGEX.findAll(html)) {
                val jsonText = match.groupValues.getOrNull(1)?.trim() ?: continue
                val obj = try {
                    JSONObject(jsonText)
                } catch (_: Exception) {
                    continue
                }
                if (!obj.optString("@type", "").equals("SoftwareApplication", ignoreCase = true)) {
                    continue
                }
                val appUrl = obj.optString("url", "").trim()
                if (appUrl != expectedPrefix && !appUrl.startsWith("$expectedPrefix/")) {
                    continue
                }
                val normalized = normalizeVersionName(obj.optString("softwareVersion", ""))
                if (NUMERIC_VERSION_REGEX.matches(normalized)) {
                    matchedVersion = normalized
                    break
                }
            }

            val latestName = matchedVersion ?: return null
            val cmp = compareVersionNames(latestName, installedVersionName()) ?: return null
            val isNewer = cmp > 0

            val releaseNotesRaw = MYKET_WHATS_NEW_REGEX.find(html)?.groupValues?.getOrNull(1).orEmpty()
            val releaseNotes = sanitizeHtmlToPlainText(releaseNotesRaw)

            UpdateInfo(
                isUpdateAvailable = isNewer,
                latestVersionName = latestName,
                latestVersionCode = 0,
                releaseNotes = releaseNotes,
                storeUrl = getStoreUrl(context, StoreType.MYKET),
                storeType = StoreType.MYKET,
                status = if (isNewer) {
                    UpdateCheckStatus.UPDATE_AVAILABLE
                } else {
                    UpdateCheckStatus.UP_TO_DATE
                },
                isEndpointConfigured = true,
                sourceUrl = sourceUrl
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse Myket app page metadata", e)
            null
        }
    }

    /**
     * Executes a strict HTTPS request (no automatic redirects, system default TLS verification,
     * short timeouts, and bounded response reading).
     */
    internal fun fetchRemotePayload(
        endpoint: ResolvedEndpoint,
        targetPackage: String
    ): String? {
        if (!isValidHttpsRemoteUrl(endpoint.url)) {
            Log.w(TAG, "Blocked non-HTTPS or disallowed update URL")
            return null
        }

        var connection: HttpsURLConnection? = null
        return try {
            val url = URL(endpoint.url)
            connection = (url.openConnection() as? HttpsURLConnection)?.apply {
                connectTimeout = HTTP_CONNECT_TIMEOUT_MS
                readTimeout = HTTP_READ_TIMEOUT_MS
                useCaches = false
                instanceFollowRedirects = false
                setRequestProperty(
                    "User-Agent",
                    "ShiftNeghar/${installedVersionName()} (Android ${Build.VERSION.RELEASE})"
                )

                when (endpoint.sourceKind) {
                    SourceKind.MYKET_APP_PAGE -> {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "text/html,application/xhtml+xml")
                        setRequestProperty("Accept-Language", "fa-IR,fa;q=0.9")
                    }
                    SourceKind.CUSTOM_JSON -> {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "application/json")
                    }
                }
            } ?: return null

            val code = connection.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "Update check (${endpoint.sourceKind}) returned HTTP $code")
                return null
            }

            val contentType = connection.contentType?.lowercase().orEmpty()
            if (endpoint.sourceKind != SourceKind.MYKET_APP_PAGE && contentType.contains("text/html")) {
                Log.w(TAG, "Unexpected HTML response for JSON update source")
                return null
            }

            readBoundedUtf8(connection.inputStream, MAX_RESPONSE_BYTES)
        } catch (e: Exception) {
            Log.w(TAG, "HTTPS request failed for update check (${endpoint.sourceKind})", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun readBoundedUtf8(inputStream: InputStream, maxBytes: Int): String? {
        inputStream.use { stream ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxBytes) {
                    Log.w(TAG, "Update response exceeded $maxBytes byte limit; aborting read")
                    return null
                }
                out.write(buffer, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }

    /**
     * Converts Persian/Arabic-Indic digits to ASCII digits, trims whitespace, and strips leading `v`.
     */
    internal fun normalizeVersionName(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.trim()) {
            val mapped = when (ch) {
                in '۰'..'۹' -> ('0' + (ch - '۰'))
                in '٠'..'٩' -> ('0' + (ch - '٠'))
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
            .removePrefix("v")
            .removePrefix("V")
            .trim()
    }

    /**
     * Compares two dot-separated numeric version strings (e.g., `"1.0.6"` vs `"1.0.5"`).
     * Returns positive if [remoteVersion] > [localVersion], 0 if equal, negative if older,
     * or `null` if either string is malformed.
     */
    internal fun compareVersionNames(remoteVersion: String, localVersion: String): Int? {
        val a = normalizeVersionName(remoteVersion)
        val b = normalizeVersionName(localVersion)
        if (!NUMERIC_VERSION_REGEX.matches(a) || !NUMERIC_VERSION_REGEX.matches(b)) return null
        val aParts = a.split('.').map { it.toIntOrNull() ?: return null }
        val bParts = b.split('.').map { it.toIntOrNull() ?: return null }
        val maxLen = maxOf(aParts.size, bParts.size)
        for (i in 0 until maxLen) {
            val av = aParts.getOrElse(i) { 0 }
            val bv = bParts.getOrElse(i) { 0 }
            if (av != bv) return av.compareTo(bv)
        }
        return 0
    }

    /**
     * Safely converts HTML changelog snippets into clean plain text with no raw tags.
     */
    internal fun sanitizeHtmlToPlainText(raw: String): String {
        if (raw.isBlank()) return ""
        var text = raw.replace(HTML_LINE_BREAK_REGEX, "\n")
        text = text.replace(HTML_TAG_REGEX, " ")
        text = decodeHtmlEntities(text)
        text = text.lines()
            .map { it.replace(MULTI_SPACE_REGEX, " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
        text = text.replace(MULTI_NEWLINE_REGEX, "\n\n").trim()
        return if (text.length > MAX_RELEASE_NOTES_LENGTH) {
            text.take(MAX_RELEASE_NOTES_LENGTH).trimEnd() + "…"
        } else {
            text
        }
    }

    private fun decodeHtmlEntities(input: String): String {
        var out = input
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&zwnj;", "\u200C")
        out = NUMERIC_HEX_ENTITY_REGEX.replace(out) { m ->
            val cp = m.groupValues[1].toIntOrNull(16) ?: return@replace m.value
            if (cp in 0x20..0x10FFFF) String(Character.toChars(cp)) else ""
        }
        out = NUMERIC_DEC_ENTITY_REGEX.replace(out) { m ->
            val cp = m.groupValues[1].toIntOrNull(10) ?: return@replace m.value
            if (cp in 0x20..0x10FFFF) String(Character.toChars(cp)) else ""
        }
        return out
    }

    /**
     * Determines whether the automatic update dialog should be displayed to the user.
     * - Never displays if no newer version exists or if the user already updated.
     * - Supports both `versionCode` (Cafe Bazaar / custom JSON) and `versionName` (Myket web).
     * - Suppresses repeated prompts during the same app session after selecting «بعداً».
     */
    fun shouldShowAutoPrompt(context: Context, info: UpdateInfo?): Boolean {
        if (info == null || !info.isUpdateAvailable) return false
        val isStillNewer = if (info.latestVersionCode > 0) {
            info.latestVersionCode > installedVersionCode()
        } else {
            (compareVersionNames(info.latestVersionName, installedVersionName()) ?: 0) > 0
        }
        if (!isStillNewer) return false
        if (sessionDismissedKey == info.updateKey) return false
        if (info.latestVersionCode > 0 && sessionDismissedVersionCode == info.latestVersionCode) return false
        return true
    }

    /**
     * Records that the update dialog was displayed for [info].
     */
    fun recordPromptShown(context: Context, info: UpdateInfo) {
        prefs(context).edit()
            .putInt(KEY_LAST_NOTIFIED_VERSION_CODE, info.latestVersionCode)
            .putString(KEY_LAST_NOTIFIED_KEY, info.updateKey)
            .putLong(KEY_LAST_NOTIFIED_TIME_MS, clockMsProvider())
            .apply()
    }

    /**
     * Records that the update dialog was displayed for [versionCode].
     */
    fun recordPromptShown(context: Context, versionCode: Int) {
        prefs(context).edit()
            .putInt(KEY_LAST_NOTIFIED_VERSION_CODE, versionCode)
            .putString(KEY_LAST_NOTIFIED_KEY, "code:$versionCode")
            .putLong(KEY_LAST_NOTIFIED_TIME_MS, clockMsProvider())
            .apply()
    }

    /**
     * Suppresses update prompts for [info] for the remainder of the current session
     * while persisting dismissal metadata cleanly.
     */
    fun recordLaterClicked(context: Context, info: UpdateInfo) {
        sessionDismissedKey = info.updateKey
        if (info.latestVersionCode > 0) {
            sessionDismissedVersionCode = info.latestVersionCode
        }
        prefs(context).edit()
            .putInt(KEY_DISMISSED_VERSION_CODE, info.latestVersionCode)
            .putString(KEY_DISMISSED_KEY, info.updateKey)
            .putLong(KEY_DISMISSED_TIME_MS, clockMsProvider())
            .apply()
    }

    /**
     * Suppresses update prompts for [versionCode] for the remainder of the current session
     * while persisting dismissal metadata so future launches can handle re-notification cleanly.
     */
    fun recordLaterClicked(context: Context, versionCode: Int) {
        sessionDismissedVersionCode = versionCode
        sessionDismissedKey = "code:$versionCode"
        prefs(context).edit()
            .putInt(KEY_DISMISSED_VERSION_CODE, versionCode)
            .putString(KEY_DISMISSED_KEY, "code:$versionCode")
            .putLong(KEY_DISMISSED_TIME_MS, clockMsProvider())
            .apply()
    }

    fun getLastCheckTimeMs(context: Context): Long =
        prefs(context).getLong(KEY_LAST_CHECK_TIME_MS, 0L)

    fun getLastNotifiedVersionCode(context: Context): Int =
        prefs(context).getInt(KEY_LAST_NOTIFIED_VERSION_CODE, 0)

    fun getDismissedVersionCode(context: Context): Int =
        prefs(context).getInt(KEY_DISMISSED_VERSION_CODE, 0)

    fun getDismissedKey(context: Context): String =
        prefs(context).getString(KEY_DISMISSED_KEY, "").orEmpty()

    private fun recordCheckTimestamp(context: Context, timestampMs: Long) {
        prefs(context).edit()
            .putLong(KEY_LAST_CHECK_TIME_MS, timestampMs)
            .apply()
    }

    /**
     * Detects the official installation store in priority order:
     * 1. Real Android installer package (`getInstallSourceInfo` on API 30+, `getInstallerPackageName` below).
     * 2. Build product flavor (`bazaar` / `myket`).
     * 3. Installed store app fallback on the device.
     * Returns `null` if neither Cafe Bazaar nor Myket can be reliably identified.
     */
    fun detectStoreSource(context: Context): StoreType? {
        val installerPackage = getInstallerPackage(context)
        when (installerPackage) {
            StoreType.CAFE_BAZAAR.packageName -> return StoreType.CAFE_BAZAAR
            StoreType.MYKET.packageName -> return StoreType.MYKET
        }

        when (buildFlavorProvider().lowercase()) {
            "bazaar" -> return StoreType.CAFE_BAZAAR
            "myket" -> return StoreType.MYKET
        }

        return when {
            isAppInstalled(context, StoreType.CAFE_BAZAAR.packageName) -> StoreType.CAFE_BAZAAR
            isAppInstalled(context, StoreType.MYKET.packageName) -> StoreType.MYKET
            else -> null
        }
    }

    private fun getInstallerPackage(context: Context): String? {
        return try {
            val pm = context.packageManager
            val pkg = context.packageName
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(pkg).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(pkg)
            }
        } catch (e: Exception) {
            Log.d(TAG, "Unable to read installer package info", e)
            null
        }
    }

    /**
     * Opens the matching official store page (Cafe Bazaar or Myket) using direct store Intent first,
     * then matching web fallback URL. Never blindly redirects to an unmatched store.
     */
    fun openStoreUpdatePage(
        context: Context,
        preferredStore: StoreType? = null
    ): Boolean {
        val packageName = context.packageName
        val store = preferredStore ?: detectStoreSource(context)

        if (store == null) {
            Toast.makeText(
                context,
                "فروشگاه معتبری برای دریافت بروزرسانی شناسایی نشد.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        val (deepLink, targetPackage, webUrl) = when (store) {
            StoreType.CAFE_BAZAAR -> Triple(
                "bazaar://details?id=$packageName",
                StoreType.CAFE_BAZAAR.packageName,
                "https://cafebazaar.ir/app/$packageName"
            )
            StoreType.MYKET -> Triple(
                "myket://details?id=$packageName",
                StoreType.MYKET.packageName,
                "https://myket.ir/app/$packageName"
            )
            StoreType.LOCAL_KEY -> return false
        }

        if (isAppInstalled(context, targetPackage)) {
            val directIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                setPackage(targetPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(directIntent)
                return true
            } catch (e: Exception) {
                Log.w(TAG, "Direct store intent failed for ${store.displayName}; falling back to web", e)
            }
        }

        return try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
            true
        } catch (fallbackError: Exception) {
            Log.e(TAG, "Failed to open browser fallback for update", fallbackError)
            Toast.makeText(
                context,
                "امکان باز کردن صفحه فروشگاه وجود ندارد.",
                Toast.LENGTH_SHORT
            ).show()
            false
        }
    }

    /**
     * Resolves the matching official store web URL for the detected or provided [StoreType].
     * Returns empty string when no store source is known.
     */
    fun getStoreUrl(
        context: Context,
        store: StoreType? = detectStoreSource(context)
    ): String {
        val packageName = context.packageName
        return when (store) {
            StoreType.CAFE_BAZAAR -> "https://cafebazaar.ir/app/$packageName"
            StoreType.MYKET -> "https://myket.ir/app/$packageName"
            else -> ""
        }
    }

    /**
     * Prepares and opens the Android Email Chooser with recipient, subject, and the exact user message prefilled.
     * Passes the user's typed message directly to Gmail or other email apps without requiring retyping.
     */
    fun openSupportEmailComposer(context: Context, userMessage: String): Boolean {
        val trimmed = userMessage.trim()
        if (trimmed.isEmpty()) {
            Toast.makeText(context, "لطفاً مشکل، پیشنهاد یا نظر خود را بنویسید.", Toast.LENGTH_SHORT).show()
            return false
        }

        val subject = "پیام پشتیبانی شیفت‌نگار"
        val mailtoUri = Uri.parse(
            "mailto:${Uri.encode(SUPPORT_EMAIL)}?subject=${Uri.encode(subject)}&body=${Uri.encode(trimmed)}"
        )

        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = mailtoUri
            putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, trimmed)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            val chooserIntent = Intent.createChooser(emailIntent, "انتخاب برنامه ایمیل (Gmail و...)")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
            Toast.makeText(context, "پیام برای ارسال آماده شد.", Toast.LENGTH_SHORT).show()
            true
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No email client found on device", e)
            Toast.makeText(context, "هیچ برنامه ایمیلی روی گوشی شما یافت نشد.", Toast.LENGTH_LONG).show()
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error launching email intent", e)
            Toast.makeText(context, "خطا در اجرای برنامه ایمیل: ${e.message}", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private fun isAppInstalled(context: Context, targetPackage: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(targetPackage, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    @VisibleForTesting
    internal fun resetStateForTesting(context: Context? = null) {
        sessionDismissedVersionCode = null
        sessionDismissedKey = null
        hasCompletedOnlineCheckThisSession = false
        isCheckInFlight.set(false)
        updateCheckUrlProvider = { DEFAULT_UPDATE_CHECK_URL }
        bazaarUpdateCheckUrlProvider = { DEFAULT_BAZAAR_UPDATE_CHECK_URL }
        myketUpdateCheckUrlProvider = { DEFAULT_MYKET_UPDATE_CHECK_URL }
        remotePayloadFetcher = null
        installedVersionCodeProvider = { BuildConfig.VERSION_CODE }
        installedVersionNameProvider = { BuildConfig.VERSION_NAME }
        buildFlavorProvider = { BuildConfig.FLAVOR }
        clockMsProvider = { System.currentTimeMillis() }
        context?.let {
            prefs(it).edit().clear().commit()
        }
    }
}
