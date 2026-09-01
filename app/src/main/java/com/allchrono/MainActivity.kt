package com.allchrono

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.allchrono.domain.model.Watch
import com.allchrono.presentation.splash.SplashRoute
import com.allchrono.presentation.theme.AllChronoTheme
import com.allchrono.presentation.watches.WatchDetailScreen
import com.allchrono.presentation.watches.WatchListRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // The system splash (branded icon) stays up until our Compose splash reports ready;
        // the Compose screen underneath does the connectivity check and branded animation.
        installSplashScreen().setKeepOnScreenCondition { false }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AllChronoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AllChronoApp()
                }
            }
        }
    }
}

private data class SelectedWatch(val watch: Watch, val isOffline: Boolean)

@Composable
private fun AllChronoApp() {
    var isReady by remember { mutableStateOf(false) }
    var selectedWatch by remember { mutableStateOf<SelectedWatch?>(null) }

    when {
        !isReady -> SplashRoute(onReady = { isReady = true })
        selectedWatch != null -> {
            BackHandler { selectedWatch = null }
            WatchDetailScreen(
                watch = selectedWatch!!.watch,
                isOffline = selectedWatch!!.isOffline,
                onBack = { selectedWatch = null },
            )
        }
        else -> WatchListRoute(
            onWatchClick = { watch, isOffline -> selectedWatch = SelectedWatch(watch, isOffline) },
        )
    }
}
