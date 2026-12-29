//
//TichuStats.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//
package com.Drakynem.Tichu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.Drakynem.Tichu.UI.theme.TichuStatsTheme
import com.Drakynem.Tichu.Services.NetworkService

class TichuStats : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NetworkService.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            TichuStatsTheme {
               AppRoot()
            }
        }
    }
}

