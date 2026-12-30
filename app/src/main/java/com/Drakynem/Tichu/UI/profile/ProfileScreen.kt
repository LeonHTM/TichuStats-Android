//
//ProfileScreen.kt
//TichuStats
//
//Created by Leon on 30.12.2026
//


@file:JvmName("ProfileScreenKt")

package com.Drakynem.Tichu.UI.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import android.R.attr.background
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.Drakynem.Tichu.Logic.SortBy
import androidx.compose.runtime.mutableStateOf
import com.Drakynem.Tichu.Services.NetworkService
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.merge

@Composable
fun ProfileScreen() {
    val navController = rememberNavController()

    val defaultTarget by NetworkService.defaultTarget.collectAsStateWithLifecycle()
    val showPingus by NetworkService.showPingus.collectAsStateWithLifecycle()
    val dragMode by NetworkService.defaultDragMode.collectAsStateWithLifecycle()
    val showPlayers by NetworkService.showAllPlayers.collectAsStateWithLifecycle()
    val sortPlayers by NetworkService.sortbyPlayers.collectAsStateWithLifecycle()
    val sortStatistics by NetworkService.sortbyStats.collectAsStateWithLifecycle()
    var chosenName by remember { mutableStateOf("Unknown") }
    var showLoginSheet by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        merge(
            NetworkService.defaultTarget.drop(1),
            NetworkService.showPingus.drop(1),
            NetworkService.defaultDragMode.drop(1),
            NetworkService.showAllPlayers.drop(1),
            NetworkService.sortbyPlayers.drop(1),
            NetworkService.sortbyStats.drop(1)
        ).collect {
            NetworkService.launchNetwork {
                NetworkService.updateProfileSettings(
                    profileId = NetworkService.storage.userId.get(),
                    target = NetworkService.defaultTarget.value,
                    showPingu = NetworkService.showPingus.value,
                    dragMode = NetworkService.defaultDragMode.value,
                    showAllPlayers = NetworkService.showAllPlayers.value,
                    sortByProfiles = NetworkService.sortbyPlayers.value,
                    sortByStats = NetworkService.sortbyStats.value
                )
            }
        }
    }

    val back: () -> Unit = {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "profile",
        // opening a page
        enterTransition = {
            slideInHorizontally(tween(450)) { it / 4 } +
                    fadeIn(tween(300, delayMillis = 80))
        },
        exitTransition = {
            slideOutHorizontally(tween(450)) { -it / 4 } +
                    fadeOut(tween(100))
        },
        // going back
        popEnterTransition = {
            slideInHorizontally(tween(450)) { -it / 4 } +
                    fadeIn(tween(300, delayMillis = 80))
        },
        popExitTransition = {
            slideOutHorizontally(tween(450)) { it / 4 } +
                    fadeOut(tween(100))
        }
    ) {
        composable("profile") {
            ProfileList(onNavigate = { route ->
                navController.navigate(route) { launchSingleTop = true }
            })
        }
        composable("general") {
            SubPage("General", back) {
                generalScreen(
                    defaultTarget = defaultTarget,
                    showPingus = showPingus,
                    onShowPingusChange = { NetworkService.showPingus.value = it },
                    dragMode = dragMode,
                    onDragModeChange = { NetworkService.defaultDragMode.value = it },
                    showPlayers = showPlayers,
                    onShowPlayersChange = { NetworkService.showAllPlayers.value = it},
                    sortPlayers = sortPlayers,
                    sortStatistics = sortStatistics,
                    onNavigate = { route ->
                        navController.navigate(route) { launchSingleTop = true }
                    }
                )
            }
        }
        composable("defaultTarget") {
            SubPage("Default Target", back) {
                DefaultTargetScreen(
                    defaultTarget = defaultTarget,
                    onSelect = {
                        NetworkService.defaultTarget.value = it
                        back()
                    }
                )
            }
        }
        composable("sortPlayers") {
            SubPage("Sort Players by", back) {
                sortPlayersScreen(
                    sortPlayers = sortPlayers,
                    onSelect = {
                        NetworkService.sortbyPlayers.value = it
                        back()
                    }
                )
            }
        }
        composable("sortStatistics") {
            SubPage("Sort Statistics by", back) {
                sortStatisticsScreen(
                    sortStatisics = sortStatistics,
                    onSelect = {
                        NetworkService.sortbyStats.value = it
                        back()
                    }
                )
            }
        }
        composable("howTo") { SubPage("Tichu Rules", back) { Text("Tichu Rules pdf") } }
        composable("username") { SubPage("Username", back) { EditNameScreen(
            editMode = true,
            chosenName = chosenName,
            onChosenNameChange = { chosenName = it },
            onShowLoginSheetChange = { showLoginSheet = it },
            onSignInChange = { isSigningIn = it },
            onDismiss = {
                // Close the bottom sheet
            }
        ) } }
        composable("friends") { SubPage("Friends", back) { Text("Friends") } }
        composable("security") { SubPage("Security & Privacy", back) { Text("Security") } }
        composable("export") { SubPage("Export & Source Code", back) { Text("Export") } }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SubPage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }

    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            content = content
        )
    }
}