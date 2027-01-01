//
// EditNameScreen.kt
// TichuStats
//
// Created on 30.12.2026
//


package com.Drakynem.Tichu.UI.profile

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.Drakynem.Tichu.R
import com.Drakynem.Tichu.Services.NetworkService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val usernameRegex = Regex("^[\\p{L}\\p{N}_]+$")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNameScreen(
    editMode: Boolean,
    chosenName: String,
    onChosenNameChange: (String) -> Unit,
    onShowLoginSheetChange: (Boolean) -> Unit,
    onSignInChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("username", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    val profiles by NetworkService.profiles.collectAsStateWithLifecycle()
    var userId by remember { mutableIntStateOf(-69420) }
    var isAvailable by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val nextChangeAt = remember { prefs.getLong("userNameTiming", 0L) }

    val unknown = "Unknown"
    val currentName = profiles.firstOrNull { it.id == userId }?.name ?: unknown

    val downTime = (nextChangeAt - now) / 1000
    val isLengthValid = chosenName.length in 2..20
    val isCharsetValid = usernameRegex.matches(chosenName)
    val isNotGuest = chosenName.trim().lowercase() != "guest"
    val isAllValid = isLengthValid && isCharsetValid && isAvailable && isNotGuest
    val canSubmit = if (editMode) isAllValid /*&& downTime <= 0*/ else isAllValid

    LaunchedEffect(Unit) {
        userId = NetworkService.storage.userId.get()
        if (editMode) {
            val name = NetworkService.profiles.value.firstOrNull { it.id == userId }?.name
            onChosenNameChange(name ?: unknown)
        }
    }

    LaunchedEffect(Unit) {
        delay(350)
        focusRequester.requestFocus()
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    LaunchedEffect(chosenName) {
        isAvailable = false
        isChecking = false
        if (!isLengthValid || !isCharsetValid) return@LaunchedEffect

        isChecking = true
        delay(250)
        NetworkService.launchNetwork {
            isAvailable = NetworkService.checkUsername(userName=chosenName)
        }
        isChecking = false
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Button(
                    enabled = canSubmit,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val name = chosenName.trim()

                        if (editMode) {
                            scope.launch {
                                NetworkService.launchNetwork {
                                    NetworkService.updateUsername(userName=chosenName)
                                }
                                prefs.edit()
                                    .putLong(
                                        "userNameTiming",
                                        System.currentTimeMillis() + 24 * 60 * 60 * 1000L
                                    )
                                    .apply()

                                onDismiss()
                            }
                        } else {
                            onChosenNameChange(name)
                            onSignInChange(false)
                            onShowLoginSheetChange(true)
                        }
                    }
                ) {
                    Text(if (editMode) "Save" else "Continue")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Pick a unique username. This is required so you can be added to Tichu games.",
                modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = chosenName,
                onValueChange = onChosenNameChange,
                label = { Text("Enter username") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .focusRequester(focusRequester)
            )

            Text(
                text = "Requirements",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 35.dp, start = 25.dp, bottom = 10.dp)
            )
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                ListItem(
                    headlineContent = {
                        RequirementRow("2 to 20 characters", isLengthValid)
                    }
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
                ListItem(
                    headlineContent = {
                        RequirementRow("Only letters, numbers and underscores", isCharsetValid)
                    }
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
                ListItem(
                    headlineContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RequirementRow(
                                if (chosenName == currentName) "Your current name"
                                else "Username is available",
                                isAvailable
                            )

                            if (isChecking) {
                                Spacer(Modifier.weight(1f))
                                CircularProgressIndicator(
                                    Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                )
            }

            if (editMode && downTime > 0) {
                val time = "%02d:%02d:%02d".format(
                    downTime / 3600,
                    (downTime % 3600) / 60,
                    downTime % 60
                )

                Text(
                    "You can change your name again in $time",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun RequirementRow(text: String, isValid: Boolean) {
    val color = if (isValid) Color.Green
    else MaterialTheme.colorScheme.primary

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (isValid) Icons.Filled.CheckCircle
            else ImageVector.vectorResource(id = R.drawable.cancel),
            contentDescription = if (isValid) "Met" else "Not met",
            tint = color,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))
        Text(text, color = color)
    }
}