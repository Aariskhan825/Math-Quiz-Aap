package com.mathquiz.rewards.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.mathquiz.rewards.data.local.TokenManager
import com.mathquiz.rewards.data.model.AppSettingsDto
import com.mathquiz.rewards.data.model.LeaderboardEntryDto
import com.mathquiz.rewards.data.model.RedeemTierDto
import com.mathquiz.rewards.data.model.RedemptionRequestDto
import com.mathquiz.rewards.data.model.WalletUpdateEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

sealed interface RealtimeEvent {
    data class WalletUpdated(val payload: WalletUpdateEvent) : RealtimeEvent
    data class LeaderboardUpdated(val entries: List<LeaderboardEntryDto>) : RealtimeEvent
    data class SettingsUpdated(val settings: AppSettingsDto) : RealtimeEvent
    data class RedeemTiersUpdated(val tiers: List<RedeemTierDto>) : RealtimeEvent
    data class RedemptionChanged(val request: RedemptionRequestDto) : RealtimeEvent
}

class RealtimeClient(
    private val client: OkHttpClient,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()
    private var webSocket: WebSocket? = null

    private val _events = MutableSharedFlow<RealtimeEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<RealtimeEvent> = _events.asSharedFlow()

    fun connect(token: String?) {
        disconnect()
        val base = tokenManager.serverUrl
            .replaceFirst("https://", "wss://")
            .replaceFirst("http://", "ws://")
            .trimEnd('/')
        val wsUrl = if (!token.isNullOrBlank()) "$base/ws?token=$token" else "$base/ws"
        val request = Request.Builder().url(wsUrl).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                parseAndEmit(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                // Silent fallback; REST calls remain active and reconnect occurs on next session/refresh
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "Closing")
        webSocket = null
    }

    private fun parseAndEmit(raw: String) {
        try {
            val obj = gson.fromJson(raw, JsonObject::class.java) ?: return
            val type = obj.get("type")?.asString ?: return
            val data = obj.get("data") ?: return

            when (type) {
                "wallet_updated" -> {
                    val wallet = gson.fromJson(data, WalletUpdateEvent::class.java)
                    _events.tryEmit(RealtimeEvent.WalletUpdated(wallet))
                }
                "leaderboard_updated" -> {
                    val listType = object : TypeToken<List<LeaderboardEntryDto>>() {}.type
                    val entries: List<LeaderboardEntryDto> = gson.fromJson(data, listType)
                    _events.tryEmit(RealtimeEvent.LeaderboardUpdated(entries))
                }
                "settings_updated" -> {
                    val settings = gson.fromJson(data, AppSettingsDto::class.java)
                    _events.tryEmit(RealtimeEvent.SettingsUpdated(settings))
                }
                "redeem_tiers_updated" -> {
                    val listType = object : TypeToken<List<RedeemTierDto>>() {}.type
                    val tiers: List<RedeemTierDto> = gson.fromJson(data, listType)
                    _events.tryEmit(RealtimeEvent.RedeemTiersUpdated(tiers))
                }
                "redemption_updated", "redemption_created" -> {
                    val req = gson.fromJson(data, RedemptionRequestDto::class.java)
                    _events.tryEmit(RealtimeEvent.RedemptionChanged(req))
                }
            }
        } catch (_: Exception) {
            // Ignore unparseable WS payloads
        }
    }
}
