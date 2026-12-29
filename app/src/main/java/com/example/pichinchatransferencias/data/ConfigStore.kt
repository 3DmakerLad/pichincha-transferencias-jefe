package com.example.pichinchatransferencias.data

import android.content.Context

/**
 * Almacena la configuración de la app (token del bot, chat ID y paquete del banco)
 * en SharedPreferences privadas de la aplicación.
 */
class ConfigStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var tokenTelegram: String
        get() = prefs.getString(KEY_TOKEN, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_TOKEN, value.trim()).apply()

    var chatIdTelegram: String
        get() = prefs.getString(KEY_CHAT_ID, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_CHAT_ID, value.trim()).apply()

    var paqueteBanco: String
        get() = prefs.getString(KEY_PACKAGE, DEFAULT_PACKAGE).orEmpty().ifBlank { DEFAULT_PACKAGE }
        set(value) = prefs.edit().putString(KEY_PACKAGE, value.trim()).apply()

    val telegramConfigurado: Boolean
        get() = tokenTelegram.isNotBlank() && chatIdTelegram.isNotBlank()

    /**
     * Indica si el reenvío automático está iniciado.
     * Si nunca se ha tocado, queda activo en cuanto Telegram está configurado.
     */
    var reenvioActivo: Boolean
        get() = prefs.getBoolean(KEY_ACTIVO, telegramConfigurado)
        set(value) = prefs.edit().putBoolean(KEY_ACTIVO, value).apply()

    fun guardar(token: String, chatId: String, paquete: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token.trim())
            .putString(KEY_CHAT_ID, chatId.trim())
            .putString(KEY_PACKAGE, paquete.trim().ifBlank { DEFAULT_PACKAGE })
            .apply()
    }

    companion object {
        const val DEFAULT_PACKAGE = "com.pichincha.banca.movil"
        private const val PREFS_NAME = "pichincha_config"
        private const val KEY_TOKEN = "token_telegram"
        private const val KEY_CHAT_ID = "chat_id_telegram"
        private const val KEY_PACKAGE = "paquete_banco"
        private const val KEY_ACTIVO = "reenvio_activo"
    }
}
