//
//HistoryScreen.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.UI.history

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen() {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val background = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = background,
        topBar = {
            TopAppBar(
                title = { Text("History") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = background,
                    scrolledContainerColor = background
                )
            )
        }
    ) { padding ->

        sendMail(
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