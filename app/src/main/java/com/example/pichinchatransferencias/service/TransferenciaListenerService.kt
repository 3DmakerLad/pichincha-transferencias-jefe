package com.example.pichinchatransferencias.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.JobIntentService
import com.example.pichinchatransferencias.model.ParserBancoPichincha
import com.example.pichinchatransferencias.model.TransferenciaData
import com.example.pichinchatransferencias.repository.TransferenciaRoom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Servicio que escucha las notificaciones del sistema.
   * Solo procesa notificaciones cuya paquete coincide con el Banco Pichincha
   * (el paquete se configura en Preferencias, por defecto se asume el paquete estándar). */
class TransferenciaListenerService : JobIntentService() {

    // ID interno para WorkManager (si fuere necesario)
    private static final int JOB_ID = 1001

    /** Canal denotificación (needed para Android O+), aunque este servicio
    solo loguea y reenvía, no muestra notificaciones propias. */
    private static final String CHANNEL_ID = "pichincha_transferencias_channel"

    /** Intent de acción para configurar el servicio desde la UI. */
    public static final String ACTION_CONFIGURE = "com.example.pichinchatransferencias.CONFIGURE"

    override fun onCreate() {
        super.onCreate()
        // Crear canal de notificación si es necesario (Android O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Transferencias Banco Pichincha",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /** Este método es llamado por el sistema cada vez que se publica una nueva notificación. */
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            // 1. Verificar que la notificación venga de la app del Banco Pichincha.
            // Por defecto asumimos el paquete estándar, pero en la práctica el usuario
            // debe configurar su paquete exacto en Ajustes (para Android 14+ donde
            #las notificaciones privadas pueden no filtrarse).
            val paqueteBanco = obtenerPaqueteBancoConfigurado()
            if (sbn.packageName != paqueteBanco) {
                // No es la app del banco, ignorar
                return
            }

            // 2. Extraer el texto de la notificación
            val cuerpoSms = sbn!.notification.extras.getString("android.text")
            if (cuerpoSms == null || cuerpoSms.isEmpty()) {
                // Intentar con EXTRA_TEXT o EXTRA_BIG_TEXT
                cuerpoSms = sbn!.notification.extras.getString("android.extra.text")
            }
            if (cuerpoSms == null || cuerpoSms.isEmpty()) {
                return
            }

            // 3. Filtrar y Parsear usando el parser de Banco Pichincha
            val datos = ParserBancoPichincha.parsearSms(cuerpoSms)
            if (datos == null) {
                // No es una transferencia reconocida (puede ser OTP, clave, etc.), ignorar
                return
            }

            // 4. Guardar en Room la transferencia capturada
            TransferenciaRoom.getInstance(this).insertarTransferencia(
                datos.monto,
                datos.nombreTransferente,
                datos.codigoReferencia,
                datos.fechaHora,
                datos.textoCompleto
            )

            // 5. Enviar a Telegram (síncrono simple; si falla, WorkManager reintentará)
            enviarATelegram(datos)

        } catch (e: Exception) {
            Log.e("TransferenciaListener", "Error procesando notificación", e)
        }
    }

    /** Devuelve el paquete de la app del banco según la configuración del usuario.
       * Por defecto, intentaremos el paquete estándar de Banca Móvil de Pichincha.
     * El usuario deberá configurar su paquete exacto en la pantalla de Ajustes. */
    private fun obtenerPaqueteBancoConfigurado(): String {
        // TODO: Leer de SharedPreferences o DataStore
        // Por ahora, paquete estándar de Pichincha (puede variar según la versión de la app)
        return "com.pichincha.banca.movil"
    }

    /** Envía los datos de la transferencia al grupo de Telegram configurado.
     * Formatea un mensaje Markdown y hace un POST a la API de Telegram. */
    private fun enviarATelegram(datos: TransferenciaData) {
        // Leer token y chat_id de las Preferencias (implementación simplificada)
        // En una implementación real, usaríamos EncryptedSharedPreferences o DataStore
        val token = "TU_TOKEN_AQUÍ" // Leer de preferencias
        val chatId = "TU_CHAT_ID_AQUÍ" // Leer de preferencias

        if (token.isBlank() || chatId.isBlank()) {
            Log.w("Telegram", "Token o Chat ID no configurados. No se envía mensaje.")
            return
        }

        // Formatear mensaje
        val mensaje = """
        💸 **NUEVA TRANSFERENCIA**
        Monto: *${datos.monto}*
        Cliente: ${datos.nombreTransferente ?: "N/A"}
        Referencia: ${datos.codigoReferencia ?: "N/A"}
        Hora: ${datos.fechaHora}
        """ trimIndent()

        // URL de la API de Telegram
        val url = "https://api.telegram.org/bot$token/sendMessage?chat_id=$chatId&text=${mensaje.encodeToString()}&parse_mode=Markdown"

        // Llamada HTTP simple usando java.net.HttpURLConnection (sin librerías externas)
        try {
            val uri = java.net.URI(url)
            val conexion = uri.toURL().openConnection()
            conexion.requestMethod = "POST"
            conexion.outputStream.use { outputStream ->
                outputStream.write(mensaje.toByte())
            }
            val respuesta = conexion.inputStream.bufferedReader().readText()
            Log.i("Telegram", "Respuesta: $respuesta")
        } catch (e: Exception) {
            Log.e("Telegram", "Error enviando mensaje", e)
            // En una implementación completa, aquí se encolaría con WorkManager para reintentar
        }
    }

    /** Método helper para iniciar este servicio desde una Activity/Fragment. */
    fun iniciarServicio(context: Context) {
        val intent = Intent(context, javaClass())
        setServiceOverrideIntent(intent)
        enqueueWork(context, javaClass(), JOB_ID, intent)
    }
}