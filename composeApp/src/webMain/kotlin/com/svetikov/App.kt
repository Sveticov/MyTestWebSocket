package com.svetikov

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.WebSockets
import kotlinx.coroutines.launch

fun createClient()= HttpClient{
    install(WebSockets)
}

@Composable
fun App() {
    MaterialTheme {
        val socket = remember {
            ChatSocket(createClient())
        }
        var scope = rememberCoroutineScope()
        val messages = socket.messages.collectAsState(initial = "")
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Server: ${messages.value}")
            Button(onClick = {
                scope.launch {
                    socket.connect()
                }
            }) { Text("Connect") }
            Button(onClick = {
                scope.launch {
                    socket.send("Hello server")
                }
            }) { Text("Send") }
        }
    }
}