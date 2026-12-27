//
//StatsScreen
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.ui.stats

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Stats") })
        }
    ) { padding ->
        Text("StatsScreen", Modifier.padding(padding))
    }
}