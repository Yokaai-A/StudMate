package com.example.studmate.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.studmate.BuildConfig
import java.net.URI

/**
 * Android 17 (API 37) blocks connections to private/LAN addresses unless the user grants the runtime
 * permission ACCESS_LOCAL_NETWORK. Declaring it in the manifest is not enough (see CHANGELOG Fix #5).
 * Only matters when the API server is local (emulator host 10.0.2.2, laptop IP on Wi-Fi, localhost).
 */
object LocalNetworkAccess {
    const val PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
    private const val API_LOCAL_NETWORK_PROTECTION = 37

    /** True while the server is local and the permission is missing; read by [com.example.studmate.data.remote.apiCall]. */
    @Volatile
    var blocked: Boolean = false
        private set

    val serverIsLocal: Boolean by lazy {
        val host = runCatching { URI(BuildConfig.API_BASE_URL).host }.getOrNull()?.lowercase() ?: return@lazy false
        host == "localhost" || host.endsWith(".local") || host.startsWith("127.") || host.startsWith("10.") ||
            host.startsWith("192.168.") || Regex("""^172\.(1[6-9]|2\d|3[01])\.""").containsMatchIn(host)
    }

    fun isRequired(context: Context): Boolean =
        Build.VERSION.SDK_INT >= API_LOCAL_NETWORK_PROTECTION && serverIsLocal &&
            ContextCompat.checkSelfPermission(context, PERMISSION) != PackageManager.PERMISSION_GRANTED

    fun refresh(context: Context): Boolean = isRequired(context).also { blocked = it }
}
