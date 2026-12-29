@file:OptIn(ExperimentalMaterial3Api::class)
//
//LoginScreen.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.Login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.TextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.Drakynem.Tichu.Services.NetworkService
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen() {
    val background = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
    ) { padding ->

        LoginBox(
            modifier = Modifier.padding(padding)
        )


    }
}

@Composable
fun sendMail(modifier: Modifier = Modifier){

    var mail by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()


    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        //verticalArrangement = Arrangement.spacedBy(30.dp)



    ) {
        TextField(
            value = mail,
            onValueChange = { mail = it },
            label = { Text("Enter text") },
            placeholder = { Text("Type here...") }
        )
        Button(onClick = {
            if (mail.isNotBlank()){
                scope.launch { NetworkService.sendMail(mail=mail) }}}
        ){
            Text("Send Code")
        }
    }
}


private fun isValidEmail(email: String): Boolean {
    val pattern = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    return pattern.matches(email)
}
@Composable
fun LoginBox(modifier: Modifier = Modifier){
    val isDark = isSystemInDarkTheme()
    var showCodeEnterer by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var mail by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var showRedMail by remember { mutableStateOf(false) }

    if (showSheet == false){
        mail = ""
        showRedMail = false
    }


    Column(
        modifier = modifier
            .padding(horizontal = 10.dp)
            .padding(bottom = 50.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)

    ){
        Spacer(modifier = Modifier.weight(1f))
        Text(
            "Welcome to",
            modifier = Modifier
                .offset(y=8.dp),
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
            onClick = {}
        ){
            Text("Get Started",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical=5.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center


            )
        }
        Button(
            onClick = {showSheet = true},
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) Color.White else Color.Black,
                contentColor = if (isDark) Color.Black else Color.White
            ),
        ){
            Text(
                "I Already have an account",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical=5.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false }
            ) {
                if (showCodeEnterer) {
                    Text("Code Entere")
                    Button(onClick = {showCodeEnterer = false}) {
                        Text("Change Mail")
                    }
                } else{
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Button(
                            onClick = { showSheet = false },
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
                                if (isValidEmail(mail)) {
                                    showCodeEnterer = true
                                }else{
                                    showRedMail = true
                                }
                                if (mail.isNotBlank()) {
                                    scope.launch { NetworkService.sendMail(mail = mail) }
                                }
                            },
                            //enabled = isValidEmail(mail),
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
                                    tint = if (showRedMail) MaterialTheme.colorScheme.primary else Color.Gray,

                                )
                                BasicTextField(
                                    modifier = Modifier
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
                        Row(
                            modifier = Modifier.padding(start=25.dp)
                        ) {
                            if (showRedMail) {
                                Text(
                                    "No valid Mail",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }else{
                                Text(" ")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        /*Button(onClick = { showSheet = false }) {
                        Text(
                            "I Already have an account",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical=5.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }*/


                    }
                }
            }
        }
    }
}