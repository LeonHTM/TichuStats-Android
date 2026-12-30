//
// SocketService.kt
// TichuStats
//
// Created by Leon on 30.12.2026
//

package com.Drakynem.Tichu.Services

import io.socket.client.IO
import io.socket.client.Manager
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object SocketService {
    private var socket: Socket? = null
    private var reconnectAttempts = 0

    private val _connected = MutableStateFlow(false)
    val connected = _connected.asStateFlow()

    init {
        setupSocket()
    }

    private fun setupSocket() {
        val token = NetworkService.authToken
        val options = IO.Options().apply {
            forceNew = true
            reconnectionDelay = 1000 // retries are unlimited by default
            if (token.isNotEmpty()) auth = mapOf("token" to token)
        }

        socket = IO.socket(NetworkService.apiURL.value, options).also {
            setupHandlers(it)
            it.connect()
        }
    }
    fun disconnect() {
        socket?.disconnect()
    }
    private fun setupHandlers(socket: Socket) {
        socket.on(Socket.EVENT_CONNECT) {
            println("Socket connected")
            _connected.value = true
            reconnectAttempts = 0
            NetworkService.isOnline.value = true
        }
        socket.on(Socket.EVENT_DISCONNECT) {
            println("Socket disconnected")
            _connected.value = false
        }
        socket.on(Socket.EVENT_CONNECT_ERROR) { args ->
            println("Socket error: ${args.firstOrNull()}")
            _connected.value = false
        }
        // reconnect events come from the Manager, not the Socket
        socket.io().on(Manager.EVENT_RECONNECT_ATTEMPT) { countAttempt() }
        socket.io().on(Manager.EVENT_RECONNECT) { countAttempt() }

        socket.on("settings_updated"){
            NetworkService.launchNetwork {
                NetworkService.fetchProfileSettings(profileId = NetworkService.storage.userId.get())
            }
        }
    }

    private fun countAttempt() {
        reconnectAttempts++
        if (reconnectAttempts >= 5) {
            NetworkService.isOnline.value = false
            reconnectAttempts = 0
        }
    }

    private fun tearDown() {
        socket?.let {
            it.off()
            it.io().off()
            it.disconnect()
        }
        socket = null
        _connected.value = false
    }

    fun refreshAuth() {
        tearDown()
        setupSocket()
    }

    fun reconnect() {
        refreshAuth()
        NetworkService.launchNetwork {
            val userId = NetworkService.storage.userId.get()
            NetworkService.fetchProfiles()
            //NetworkService.fetchFriends(profileId = userId)
            //NetworkService.fetchFriendRequests(profileId = userId)
        }
    }

    fun reconnectIfNeeded(): Boolean {
        val current = socket ?: return false
        if (current.connected() || current.isActive) return false
        current.connect()
        return true
    }


}