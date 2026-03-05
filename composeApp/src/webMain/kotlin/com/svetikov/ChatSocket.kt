package com.svetikov

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.http.URLProtocol
import io.ktor.http.path
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class ChatSocket(private val client: HttpClient) {
    private val _messages = MutableSharedFlow<String>()
    val messages = _messages.asSharedFlow()

    private var session: DefaultWebSocketSession? = null

    suspend fun connect() {
        session = client.webSocketSession {
            url{
                protocol = URLProtocol.WS
                host = "192.168.0.110"
                port = 8099
                path("chat")
            }
        }
        listen()
    }


    private fun listen() {
        CoroutineScope(Dispatchers.Default).launch {
            session?.incoming?.consumeEach { frame ->
                if (frame is Frame.Text) {
                    _messages.emit(frame.readText())
                }
            }
        }
    }

    suspend fun send(message: String) {
        session?.send(Frame.Text(message))
    }

    suspend fun disconnect() {
        session?.close()
    }
}