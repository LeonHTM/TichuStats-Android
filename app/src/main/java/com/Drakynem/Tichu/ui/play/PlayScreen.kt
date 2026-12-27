//
//PlayScreen
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.ui.play

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Play") })
        }
    ) { padding ->
        Text("PlayScreen", Modifier.padding(padding))
    }
}