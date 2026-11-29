package com.example.studmate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.studmate.data.prefs.AppSettings
import com.example.studmate.data.prefs.SessionStore
import com.example.studmate.ui.MainScreen
import com.example.studmate.ui.theme.StudMateTheme
import com.example.studmate.util.LocalNetworkAccess
import com.example.studmate.data.repo.SyncRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val sessionStore: SessionStore by inject()
    private var currentDeepLink by mutableStateOf<Uri?>(null)

    private val syncRepository: SyncRepository by inject()

    private val localNetworkPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        LocalNetworkAccess.refresh(this)
        // The launch-time sync already failed while blocked; retry now that the server is reachable.
        if (granted) lifecycleScope.launch { syncRepository.sync() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Android 17: without this runtime grant every call to a local dev server times out.
        if (LocalNetworkAccess.refresh(this)) localNetworkPermission.launch(LocalNetworkAccess.PERMISSION)

        currentDeepLink = intent?.data

        setContent {
            val settings by sessionStore.settings.collectAsState(initial = AppSettings())

            StudMateTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
            ) {
                MainScreen(initialDeepLink = currentDeepLink)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        LocalNetworkAccess.refresh(this) // the user may have granted it in Settings meanwhile
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentDeepLink = intent.data
    }
}
