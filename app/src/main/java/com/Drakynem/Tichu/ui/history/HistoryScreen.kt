//
//HistoryScreen
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.ui.history

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("History") })
        }
    ) { padding ->
        Text("HistoryScreen", Modifier.padding(padding))
    }
}