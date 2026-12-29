package com.example.pichinchatransferencias.network

import com.example.pichinchatransferencias.model.TransferenciaData
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Cliente mínimo de la API de Telegram (Bot API) usando HttpURLConnection.
 * No debe llamarse desde el hilo principal: usar un Executor o un hilo aparte.
 */
object TelegramClient {

    data class Resultado(val ok: Boolean, val detalle: String)

    fun enviarMensaje(token: String, chatId: String, texto: String): Resultado {
        val tokenLimpio = token.trim()
        val chatLimpio = chatId.trim()
        if (tokenLimpio.isEmpty() || chatLimpio.isEmpty()) {
            return Resultado(false, "Falta el token o el chat ID")
        }

        var conexion: HttpURLConnection? = null
        return try {
            val url = URL("https://api.telegram.org/bot$tokenLimpio/sendMessage")
            conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            }

            val cuerpo = buildString {
                append("chat_id=").append(URLEncoder.encode(chatLimpio, "UTF-8"))
                append("&text=").append(URLEncoder.encode(texto, "UTF-8"))
                append("&disable_web_page_preview=true")
            }
            conexion.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }

            val codigo = conexion.responseCode
            val stream = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val respuesta = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val ok = codigo in 200..299 && respuesta.contains("\"ok\":true")

            val detalle = if (ok) {
                "Mensaje enviado"
            } else {
                val descripcion = extraerDescripcion(respuesta)
                "HTTP $codigo${if (descripcion.isNotBlank()) ": $descripcion" else ""}"
            }
            Resultado(ok, detalle)
        } catch (e: Exception) {
            Resultado(false, e.message ?: e.javaClass.simpleName)
        } finally {
            conexion?.disconnect()
        }
    }

    fun formatearTransferencia(datos: TransferenciaData): String = buildString {
        appendLine("💸 NUEVA TRANSFERENCIA")
        appendLine("💰 Monto: ${datos.monto.ifBlank { "No indicado" }}")
        appendLine("👤 Cliente: ${datos.nombreTransferente.ifBlank { "No indicado" }}")
        appendLine("🔖 Referencia: ${datos.codigoReferencia.ifBlank { "No indicada" }}")
        append("🕒 Fecha: ${datos.fechaHora.ifBlank { "No indicada" }}")
    }

    private fun extraerDescripcion(respuesta: String): String {
        val match = Regex("\"description\"\\s*:\\s*\"([^\"]*)\"").find(respuesta)
        return match?.groupValues?.getOrNull(1).orEmpty()
    }
}
