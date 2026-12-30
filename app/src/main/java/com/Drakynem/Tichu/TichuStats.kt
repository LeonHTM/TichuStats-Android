package com.Drakynem.Tichu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.LifecycleStartEffect
import coil3.SingletonImageLoader
import com.Drakynem.Tichu.Services.NetworkService
import com.Drakynem.Tichu.Services.SocketService
import com.Drakynem.Tichu.UI.theme.TichuStatsTheme

class TichuStats : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SingletonImageLoader.get(this).diskCache?.clear()
        NetworkService.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            TichuStatsTheme {
                LifecycleStartEffect(Unit) {
                    // App came to the foreground
                    if (SocketService.reconnectIfNeeded()) {
                        NetworkService.launchNetwork {
                            NetworkService.fetch(load = false)
                        }
                    }

                    onStopOrDispose {
                        // App went to the background
                        SocketService.disconnect()
                    }
                }
                AppRoot()
            }
        }
    }
}