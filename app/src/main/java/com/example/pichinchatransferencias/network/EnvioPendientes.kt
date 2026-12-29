package com.example.pichinchatransferencias.network

import android.util.Log
import com.example.pichinchatransferencias.data.TransferenciaStore

/**
 * Reintenta el envío de las transferencias pendientes (aún no enviadas) a Telegram.
 *
 * Está sincronizado para que el servicio de notificaciones y la pantalla principal
 * no envíen la misma transferencia dos veces si coinciden en el tiempo.
 * Debe llamarse desde un hilo secundario (el envío usa HTTP).
 */
object EnvioPendientes {

    private const val TAG = "EnvioPendientes"

    /**
     * Envía las pendientes de la más antigua a la más reciente y se detiene en el
     * primer fallo (probablemente sin internet o configuración incorrecta).
     * Devuelve cuántas transferencias se enviaron correctamente.
     */
    @Synchronized
    fun enviar(store: TransferenciaStore, token: String, chatId: String): Int {
        if (token.isBlank() || chatId.isBlank()) return 0
        var enviadas = 0
        val pendientes = store.pendientes().asReversed()
        for (transferencia in pendientes) {
            val resultado = TelegramClient.enviarMensaje(
                token,
                chatId,
                TelegramClient.formatearTransferencia(transferencia)
            )
            if (resultado.ok) {
                store.marcarEnviada(transferencia)
                enviadas++
                Log.i(TAG, "Transferencia pendiente enviada a Telegram")
            } else {
                Log.e(TAG, "No se pudo enviar a Telegram: ${resultado.detalle}")
                break
            }
        }
        return enviadas
    }
}
