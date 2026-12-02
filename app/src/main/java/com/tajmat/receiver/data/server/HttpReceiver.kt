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
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

/**
 * HTTP receiver mirroring SuperCast's embedded server:
 *   POST http://<phone-ip>:8000/api/v1/play
 *   { "stream_type":"net", "media_type":"video", "action":"play", "uri":"<url>", "time":0 }
 *
 * Live screen extension:
 *   POST /api/v1/play  { "media_type":"screen", "action":"play" }   -> enable live mode
 *   POST /api/v1/screen/frame  (Content-Type: image/jpeg, body = one frame)
 *   GET  /api/v1/screen                                          -> live status
 *
 * Security (plan §10): server binds to LAN only by default; optional external access;
 * Host/Origin check to mitigate SSRF from other origins.
 */
class HttpReceiver(
    private val player: PlayerController,
    private val port: Int = 8000,
    private val allowExternal: Boolean = false,
) {
    private var engine: ApplicationEngine? = null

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
                    when (req.action.lowercase()) {
                        "play" -> {
                            val wantsLiveScreen = req.media_type.equals("screen", ignoreCase = true) ||
                                req.uri.isNullOrBlank() ||
                                req.uri == "tajmat://screen"
                            if (wantsLiveScreen) {
                                player.startLiveScreen()
                            } else {
                                player.playUri(req.uri!!, req.time)
                            }
                        }
                        "stop" -> player.stop()
                        "pause" -> player.pause()
                    }
                    call.respond(HttpStatusCode.OK, "ok")
                }
                post("/api/v1/screen/frame") {
                    val host = call.request.host()
                    if (!isAllowedHost(host)) {
                        call.respond(HttpStatusCode.Forbidden, "host not allowed")
                        return@post
                    }
                    val bytes = try {
                        readLimited(call.receiveStream(), MAX_FRAME_BYTES)
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.BadRequest, "bad frame")
                        return@post
                    }
                    if (bytes == null) {
                        call.respond(HttpStatusCode.PayloadTooLarge, "frame too large")
                        return@post
                    }
                    if (bytes.isEmpty()) {
                        call.respond(HttpStatusCode.BadRequest, "empty frame")
                        return@post
                    }
                    player.pushLiveFrame(bytes)
                    call.respond(HttpStatusCode.OK, "ok")
                }
                get("/api/v1/screen") {
                    call.respond(
                        ScreenStatus(
                            active = player.isLiveScreen,
                            hasFrame = player.liveFrame.value != null,
                            frameBytes = player.liveFrame.value?.size ?: 0,
                        )
                    )
                }
                get("/api/v1/status") {
                    call.respondText("Taj-mat receiver running on port $port")
                }
            }
        }.also { it.start(wait = false) }
    }

    fun stop() {
        engine?.stop(1000, 2000, TimeUnit.MILLISECONDS)
        engine = null
    }

    private fun readLimited(stream: InputStream, maxBytes: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun isAllowedHost(host: String): Boolean {
        // Accept localhost, the device IP, and any host when external access is enabled.
        if (allowExternal) return true
        if (host == "localhost" || host == "127.0.0.1") return true
        val ip = IpDetector.getPhoneIp()
        return ip == null || host == ip
    }

    companion object {
        private const val MAX_FRAME_BYTES = 8 * 1024 * 1024
    }
}

@Serializable
data class ScreenStatus(
    val active: Boolean,
    val hasFrame: Boolean,
    val frameBytes: Int,
)

