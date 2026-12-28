//
//TichuStats.tk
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

class TichuStats : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TichuStatsTheme {
               AppRoot()
            }
        }
    }
}

