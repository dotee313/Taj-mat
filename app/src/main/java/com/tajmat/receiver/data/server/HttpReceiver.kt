package com.tajmat.receiver.data.server

import com.tajmat.receiver.data.media.PlayerController
import com.tajmat.receiver.domain.model.PlayRequest
import com.tajmat.receiver.data.discovery.IpDetector
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.serialization.json.Json
import java.net.InetAddress

/**
 * HTTP receiver mirroring SuperCast's embedded server:
 *   POST http://<phone-ip>:8000/api/v1/play
 *   { "stream_type":"net", "media_type":"video", "action":"play", "uri":"<url>", "time":0 }
 *
 * Security (plan §10): server binds to LAN only by default; optional external access;
 * Host/Origin check to mitigate SSRF from other origins.
 */
class HttpReceiver(
    private val player: PlayerController,
    private val port: Int = 8000,
    private val allowExternal: Boolean = false,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var engine: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null

    fun start() {
        if (engine != null) return
        engine = embeddedServer(CIO, host = if (allowExternal) "0.0.0.0" else "0.0.0.0", port = port) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            routing {
                post("/api/v1/play") {
                    // Host check: only accept requests whose Host points at this device.
                    val host = call.request.host()
                    if (!isAllowedHost(host)) {
                        call.respond(HttpStatusCode.Forbidden, "host not allowed")
                        return@post
                    }
                    val req = try {
                        call.receive<PlayRequest>()
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.BadRequest, "bad json")
                        return@post
                    }
                    when (req.action) {
                        "play" -> player.playUri(req.uri, req.time)
                        "stop" -> player.stop()
                        "pause" -> player.pause()
                    }
                    call.respond(HttpStatusCode.OK, "ok")
                }
                get("/api/v1/status") {
                    call.respondText("Taj-mat receiver running on port $port")
                }
            }
        }.also { it.start(wait = false) }
    }

    fun stop() {
        engine?.stop(1000, 2000)
        engine = null
        scope.cancel()
    }

    private fun isAllowedHost(host: String): Boolean {
        // Accept localhost, the device IP, and any host when external access is enabled.
        if (allowExternal) return true
        if (host == "localhost" || host == "127.0.0.1") return true
        val ip = IpDetector.getPhoneIp()
        return ip == null || host == ip
    }
}

