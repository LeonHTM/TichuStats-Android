@file:OptIn(ExperimentalMaterial3Api::class)
//
//LoginScreen.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.UI.login

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import com.Drakynem.Tichu.Services.NetworkService
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.Drakynem.Tichu.R
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.*
import com.Drakynem.Tichu.Helpers.VerificationField
import com.Drakynem.Tichu.Helpers.CodeType
import com.Drakynem.Tichu.Helpers.TypingState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.animation.core.tween
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.Drakynem.Tichu.UI.profile.SubPage
import com.Drakynem.Tichu.UI.profile.EditNameScreen


@Composable
fun LoginScreen() {
    val navController = rememberNavController()
    var showSheet by remember { mutableStateOf(false) }
    var signIn by remember { mutableStateOf(false) }
    var chosenName by rememberSaveable { mutableStateOf("") }
    val back: () -> Unit = {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }

    NavHost(
        navController = navController,
        startDestination = "welcome",
        enterTransition = {
            slideInHorizontally(tween(450)) { it / 4 } + fadeIn(tween(300, delayMillis = 80))
        },
        exitTransition = {
            slideOutHorizontally(tween(450)) { -it / 4 } + fadeOut(tween(100))
        },
        popEnterTransition = {
            slideInHorizontally(tween(450)) { -it / 4 } + fadeIn(tween(300, delayMillis = 80))
        },
        popExitTransition = {
            slideOutHorizontally(tween(450)) { it / 4 } + fadeOut(tween(100))
        }
    ) {
        composable("welcome") {
            LoginBox(
                chosenName = chosenName,
                onShowLoginSheetChange = {
                    showSheet = true
                    signIn = true
                },
                onGetStarted = {
                    navController.navigate("username") { launchSingleTop = true }
                }
            )
        }
        composable("username") {
            SubPage("Username", back) {
                EditNameScreen(
                    editMode = false,
                    chosenName = chosenName,
                    onChosenNameChange = { chosenName = it },
                    onShowLoginSheetChange = {
                        if (it) {
                            //back()
                            showSheet= true
                            signIn = false
                        }
                    },
                    onSignInChange = {},
                    onDismiss = back
                )
            }
        }
    }
    if (showSheet) {
        LoginSheet(chosenName = chosenName,signIn = signIn, onDismiss = { showSheet = false })
    }

}

private fun isValidEmail(email: String): Boolean {
    val pattern = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    return pattern.matches(email)
}

@Composable
fun LoginBox(
    chosenName: String,
    onShowLoginSheetChange: () -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var showCodeEnterer by remember { mutableStateOf(false) }
    var mail by remember { mutableStateOf("") }
    var showRedMail by remember { mutableStateOf(false) }
    var focusMail by remember { mutableStateOf(false) }



    Column(
        modifier = modifier
            .padding(horizontal = 10.dp)
            .padding(bottom = 50.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)

    ) {
        Spacer(modifier = Modifier.weight(1f))

        Text(
            "Welcome to",
            modifier = Modifier.offset(y = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
        )

        Text(
            "TichuStats",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )

        Text(
            "Play tichu with your friends!",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(bottom = 20.dp)
                .padding(top = 10.dp)
        )

        Button(
            onClick =  onGetStarted
        ) {
            Text(
                "Get Started",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = {
                onShowLoginSheetChange()
                mail = ""
                showRedMail = false
                showCodeEnterer = false
                focusMail = false

            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) Color.White else Color.Black,
                contentColor = if (isDark) Color.Black else Color.White
            ),
        ) {
            Text(
                "I Already have an account",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun VerficationBox(
    mail: String,
    onResendMail: () -> Unit,
    onChangeMail: () -> Unit
) {
    var otpValue by remember { mutableStateOf("") }

    var verificationState by remember {
        mutableStateOf(TypingState.Typing)
    }

    var isVerifying by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VerificationField(
            modifier = Modifier
                .padding(bottom = 18.35.dp),
            type = CodeType.Six,
            value = otpValue,

            onValueChange = { newValue ->
                otpValue = newValue

                if (newValue.length < 6) {
                    verificationState = TypingState.Typing
                    isVerifying = false
                } else if (!isVerifying) {
                    isVerifying = true

                    NetworkService.launchNetwork {
                        val success = NetworkService.verifyLoginCode(
                            mail = mail,
                            code = newValue,
                            name = "Brakka5000"
                        )

                        withContext(Dispatchers.Main) {
                            verificationState = if (success) {
                                TypingState.Valid
                            } else {
                                TypingState.Invalid
                            }

                            isVerifying = false
                        }
                    }
                }
            },

            onChange = {
                verificationState
            }
        )

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 80.dp),
            onClick = onResendMail
        ) {
            Text("Resend Mail")
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 80.dp),
            onClick = onChangeMail
        ) {
            Text("Change Mail")
        }
    }
}

@Composable
fun LoginSheet(chosenName: String,signIn: Boolean, onDismiss: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    var showCodeEnterer by remember { mutableStateOf(false) }
    var mail by remember { mutableStateOf("") }
    var showRedMail by remember { mutableStateOf(false) }
    var showNotExistMail by remember {  mutableStateOf(false) }
    var isMailChecking by remember {  mutableStateOf(false) }
    var focusMail by remember { mutableStateOf(false) }


        ModalBottomSheet(
            onDismissRequest = onDismiss
        ) {
            AnimatedContent(
                targetState = showCodeEnterer,
                transitionSpec = {
                    if (targetState) {
                        slideInHorizontally { width -> width } togetherWith
                                slideOutHorizontally { width -> -width }
                    } else {
                        slideInHorizontally { width -> -width } togetherWith
                                slideOutHorizontally { width -> width }
                    }
                },
                label = "loginStep"
            ) { showCode ->

                if (showCode) {
                    VerficationBox(
                        mail = mail,
                        onResendMail = {
                            NetworkService.launchNetwork {
                                val success = NetworkService.sendMail(mail = mail)

                                if (!success) {
                                    Log.e(
                                        "LoginScreen",
                                        "Failed to resend verification email"
                                    )
                                }
                            }
                        },
                        onChangeMail = {
                            focusMail = true
                            showCodeEnterer = false
                        }
                    )

                } else {
                    val mailFocus = remember { FocusRequester() }
                    val keyboard = LocalSoftwareKeyboardController.current

                    LaunchedEffect(Unit) {
                        if (focusMail) {
                            delay(300.milliseconds)
                            mailFocus.requestFocus()
                            keyboard?.show()
                            focusMail = false
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color.White else Color.Black,
                                contentColor = if (isDark) Color.Black else Color.White
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    ImageVector.vectorResource(id = R.drawable.passkey),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(25.dp)
                                        .offset(y = (-4).dp)
                                        .padding(end = 5.dp)
                                )

                                Text(
                                    "Sign in with Passkey",
                                    modifier = Modifier,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Text(
                            "or",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Button(
                            onClick = {
                                showNotExistMail = false
                                showRedMail = !isValidEmail(mail)

                                if (!showRedMail && !isMailChecking) {
                                    isMailChecking = true
                                    val email = mail

                                    NetworkService.launchNetwork {
                                        try {
                                            if (signIn && !NetworkService.checkEmail(email = email)) {
                                                withContext(Dispatchers.Main) { showNotExistMail = true }
                                            } else {
                                                withContext(Dispatchers.Main) { showCodeEnterer = true }

                                                if (!NetworkService.sendMail(mail = email)) {
                                                    Log.e("LoginScreen", "Failed to send verification email")
                                                }
                                            }
                                        } finally {
                                            withContext(Dispatchers.Main) { isMailChecking = false }
                                        }
                                    }
                                }
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color.Black else Color.White,
                                contentColor = if (isDark) Color.Black else Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                            ) {
                                Icon(
                                    ImageVector.vectorResource(id = R.drawable.mail),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(25.dp)
                                        .padding(end = 5.dp),
                                    tint = if (showRedMail || showNotExistMail)
                                        MaterialTheme.colorScheme.primary
                                    else Color.Gray,
                                )

                                BasicTextField(
                                    modifier = Modifier
                                        .focusRequester(mailFocus)
                                        .offset(y = 2.5.dp)
                                        .offset(x = 2.dp),
                                    value = mail,
                                    onValueChange = { mail = it },
                                    singleLine = true,
                                    decorationBox = { innerTextField ->
                                        Box {
                                            if (mail.isEmpty()) {
                                                Text(
                                                    text = "me@tichuplayer.com",
                                                    color = Color.Gray
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )

                                Spacer(modifier = Modifier.weight(1f))
                                if (isMailChecking){
                                    CircularProgressIndicator(
                                        Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                }else {
                                    Icon(
                                        ImageVector.vectorResource(id = R.drawable.arrow_circle_right),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .padding(start = 5.dp)
                                            .offset(x = 15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.padding(start = 25.dp)
                        ) {
                            if (showRedMail) {
                                Text(
                                    "Please enter valid mail",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (showNotExistMail){
                                    Text(
                                        "Incorrect Email",
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }else {
                                Text(" ")
                            }

                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
