package com.example.pichinchatransferencias.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.pichinchatransferencias.data.ConfigStore
import com.example.pichinchatransferencias.data.TransferenciaStore
import com.example.pichinchatransferencias.model.ParserBancoPichincha
import com.example.pichinchatransferencias.network.TelegramClient
import java.util.concurrent.Executors

/**
 * Servicio que escucha las notificaciones del sistema.
 * Solo procesa las que provienen del paquete del banco configurado, intenta
 * interpretarlas como transferencia y, si lo son, las guarda y las reenvía
 * al grupo de Telegram configurado.
 */
class TransferenciaListenerService : NotificationListenerService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        try {
            val config = ConfigStore(this)
            // Botón "Detener registro": mientras esté detenido no se procesa ni se guarda nada.
            if (!config.reenvioActivo) return
            if (sbn.packageName != config.paqueteBanco.trim()) return

            val extras = sbn.notification.extras ?: return
            val cuerpo = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.takeIf { it.isNotBlank() }
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.takeIf { it.isNotBlank() }
                ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.takeIf { it.isNotBlank() }
                ?: return

            val datos = ParserBancoPichincha.parsearSms(cuerpo) ?: return

            // Evita reenviar dos veces la misma notificación (el sistema puede emitir actualizaciones).
            if (!TransferenciaStore(this).agregarSiNueva(datos)) return

            if (!config.telegramConfigurado) {
                Log.w(TAG, "Transferencia detectada, pero Telegram no está configurado")
                return
            }

            val token = config.tokenTelegram
            val chatId = config.chatIdTelegram
            val mensaje = TelegramClient.formatearTransferencia(datos)
            executor.execute {
                val resultado = TelegramClient.enviarMensaje(token, chatId, mensaje)
                if (resultado.ok) {
                    Log.i(TAG, "Transferencia reenviada a Telegram")
                } else {
                    Log.e(TAG, "No se pudo enviar a Telegram: ${resultado.detalle}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error procesando la notificación", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }

    companion object {
        private const val TAG = "TransferenciaListener"
    }
}
