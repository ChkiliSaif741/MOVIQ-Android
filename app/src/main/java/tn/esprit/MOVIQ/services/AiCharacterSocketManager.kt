package tn.esprit.MOVIQ.services

import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject
import tn.esprit.MOVIQ.utils.KtorConfig

object AiCharacterSocketManager {
    private var socket: Socket? = null

    // Demo builds: no server socket; replies come from the in-app fake backend after a short "typing" delay.
    private var demoListener: ((String, String) -> Unit)? = null

    fun connect(
        token: String,
        onMessageReceived: (characterId: String, content: String) -> Unit,
        onConnected: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (tn.esprit.MOVIQ.utils.DemoMode.enabled) {
            demoListener = onMessageReceived
            onConnected()
            return
        }
        try {
            if (socket?.connected() == true) return

            val options = IO.Options().apply {
                transports = arrayOf("websocket")
                reconnection = true
                forceNew = true
                extraHeaders = mapOf(
                    "Authorization" to listOf("Bearer $token")
                )
            }

            val newSocket = IO.socket(KtorConfig.BASE_URL, options)

            newSocket.on(Socket.EVENT_CONNECT) {
                onConnected()
            }

            newSocket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val message = args.firstOrNull()?.toString() ?: "Connection error"
                onError(message)
            }

            newSocket.on("receiveMessage") { args ->
                if (args.isNotEmpty()) {
                    val data = args[0] as? JSONObject ?: return@on
                    val characterId = data.optString("characterId")
                    val content = data.optString("content")
                    if (characterId.isNotEmpty() && content.isNotEmpty()) {
                        onMessageReceived(characterId, content)
                    }
                }
            }

            newSocket.connect()
            socket = newSocket
        } catch (e: Exception) {
            onError(e.message ?: "Unknown Socket.IO error")
        }
    }

    fun sendMessage(characterId: String, message: String) {
        if (tn.esprit.MOVIQ.utils.DemoMode.enabled) {
            val listener = demoListener ?: return
            Thread {
                Thread.sleep(1200)
                listener(characterId, tn.esprit.MOVIQ.utils.DemoMode.characterReply(characterId, message))
            }.start()
            return
        }
        val current = socket ?: return
        if (!current.connected()) return

        val payload = JSONObject().apply {
            put("characterId", characterId)
            put("message", message)
        }

        current.emit("sendMessage", payload)
    }

    fun disconnect() {
        demoListener = null
        socket?.let { s ->
            s.off()
            s.disconnect()
        }
        socket = null
    }
}
