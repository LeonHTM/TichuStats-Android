//
//MainActivity.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//


package com.Drakynem.Tichu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.Drakynem.Tichu.UI.play.PlayScreen
import com.Drakynem.Tichu.UI.history.HistoryScreen
import com.Drakynem.Tichu.UI.stats.StatsScreen
import com.Drakynem.Tichu.UI.profile.ProfileScreen
import androidx.compose.foundation.layout.consumeWindowInsets
import com.Drakynem.Tichu.Services.NetworkService
import com.Drakynem.Tichu.UI.login.LoginScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.layout


@Composable
fun AppRoot() {
    LaunchedEffect(Unit) {
        NetworkService.fetch(load = true)
    }
    var selected by rememberSaveable { mutableIntStateOf(0) }

    val tabs = listOf(
        "Play" to ImageVector.vectorResource(id = R.drawable.play_arrow),
        "History" to ImageVector.vectorResource(id = R.drawable.schedule),
        "Stats" to ImageVector.vectorResource(id = R.drawable.bar_chart),
        "Profile" to Icons.Filled.Person
    )

    val userId by NetworkService.storage.userId.flow.collectAsState(initial = null)

    when (userId) {
        null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        -69420 -> {
            Scaffold { padding ->
                Box(
                    Modifier
                        .padding(padding)
                        .consumeWindowInsets(padding)
                ) {
                    LoginScreen()
                }
            }
        }

        else -> {
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { index, (label, icon) ->
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { selected = index },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.tertiary
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                Box(
                    Modifier
                        .padding(padding)
                        .consumeWindowInsets(padding)
                ) {
                    tabs.forEachIndexed { index, _ ->
                        key(index) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .layout { measurable, constraints ->
                                        val placeable = measurable.measure(constraints)
                                        layout(placeable.width, placeable.height) {
                                            if (selected == index) placeable.place(0, 0)
                                        }
                                    }
                            ) {
                                when (index) {
                                    0 -> PlayScreen()
                                    1 -> HistoryScreen()
                                    2 -> StatsScreen()
                                    3 -> ProfileScreen()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}