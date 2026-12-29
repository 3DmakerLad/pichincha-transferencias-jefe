package com.example.pichinchatransferencias.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.pichinchatransferencias.R
import com.example.pichinchatransferencias.data.ConfigStore
import com.example.pichinchatransferencias.data.TransferenciaStore
import com.example.pichinchatransferencias.databinding.ActivityMainBinding
import com.example.pichinchatransferencias.databinding.ItemHistorialBinding
import com.example.pichinchatransferencias.network.EnvioPendientes
import com.example.pichinchatransferencias.network.TelegramClient
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var config: ConfigStore
    private lateinit var store: TransferenciaStore
    private val executor = Executors.newSingleThreadExecutor()
    private var dialogoPermisoMostrado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        config = ConfigStore(this)
        store = TransferenciaStore(this)

        cargarConfiguracion()
        configurarBotones()
    }

    override fun onResume() {
        super.onResume()
        actualizarEstadoPermiso()
        actualizarEstadoReenvio()
        mostrarHistorial()
        // Al volver a la app, reintenta en silencio las transferencias que quedaron pendientes.
        if (config.reenvioActivo && config.telegramConfigurado && store.pendientes().isNotEmpty()) {
            reintentarPendientes(false)
        }
        // El único permiso que necesita la app es el acceso a notificaciones.
        if (!tieneAccesoNotificaciones() && !dialogoPermisoMostrado) {
            dialogoPermisoMostrado = true
            mostrarDialogoPermiso()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }

    private fun cargarConfiguracion() {
        binding.tokenInput.setText(config.tokenTelegram)
        binding.chatIdInput.setText(config.chatIdTelegram)
        binding.paqueteInput.setText(config.paqueteBanco)
    }

    private fun configurarBotones() {
        binding.btnGuardar.setOnClickListener {
            if (guardarConfiguracion()) {
                actualizarEstadoReenvio()
                mostrarToast(getString(R.string.config_guardada))
                if (config.reenvioActivo && store.pendientes().isNotEmpty()) {
                    reintentarPendientes(false)
                }
            }
        }
        binding.btnProbar.setOnClickListener { probarEnvio() }
        binding.btnPermisos.setOnClickListener { mostrarDialogoPermiso() }
        binding.btnServicio.setOnClickListener { alternarReenvio() }
        binding.btnBateria.setOnClickListener { abrirAjustesBateria() }
        binding.btnReintentar.setOnClickListener { reintentarPendientes(true) }
        binding.btnLimpiar.setOnClickListener {
            store.limpiar()
            mostrarHistorial()
            mostrarToast(getString(R.string.historial_borrado))
        }
    }

    private fun guardarConfiguracion(): Boolean {
        val token = binding.tokenInput.text?.toString().orEmpty().trim()
        val chatId = binding.chatIdInput.text?.toString().orEmpty().trim()
        val paquete = binding.paqueteInput.text?.toString().orEmpty().trim()

        var valido = true
        if (token.isEmpty()) {
            binding.tokenLayout.error = getString(R.string.error_token)
            valido = false
        } else {
            binding.tokenLayout.error = null
        }
        if (chatId.isEmpty()) {
            binding.chatIdLayout.error = getString(R.string.error_chat_id)
            valido = false
        } else {
            binding.chatIdLayout.error = null
        }
        if (paquete.isEmpty()) {
            binding.paqueteLayout.error = getString(R.string.error_paquete)
            valido = false
        } else {
            binding.paqueteLayout.error = null
        }

        if (valido) config.guardar(token, chatId, paquete)
        return valido
    }

    private fun probarEnvio() {
        if (!guardarConfiguracion()) return
        val token = config.tokenTelegram
        val chatId = config.chatIdTelegram

        binding.btnProbar.isEnabled = false
        binding.btnProbar.text = getString(R.string.probando)
        executor.execute {
            val resultado = TelegramClient.enviarMensaje(
                token,
                chatId,
                getString(R.string.mensaje_prueba)
            )
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                binding.btnProbar.isEnabled = true
                binding.btnProbar.text = getString(R.string.btn_probar)
                val texto = if (resultado.ok) {
                    getString(R.string.prueba_ok)
                } else {
                    getString(R.string.prueba_error, resultado.detalle)
                }
                mostrarToast(texto)
            }
        }
    }

    private fun alternarReenvio() {
        if (config.reenvioActivo) {
            config.reenvioActivo = false
            actualizarEstadoReenvio()
            mostrarToast(getString(R.string.reenvio_detenido_aviso))
            return
        }
        if (!tieneAccesoNotificaciones()) {
            mostrarDialogoPermiso()
            return
        }
        if (!config.telegramConfigurado) {
            mostrarToast(getString(R.string.reenvio_falta_config))
            return
        }
        config.reenvioActivo = true
        actualizarEstadoReenvio()
        mostrarToast(getString(R.string.reenvio_iniciado))
    }

    private fun actualizarEstadoReenvio() {
        val activo = config.reenvioActivo
        val permiso = tieneAccesoNotificaciones()
        val texto = when {
            !activo -> R.string.reenvio_detenido
            !permiso -> R.string.reenvio_activo_sin_permiso
            else -> R.string.reenvio_activo
        }
        binding.tvEstadoReenvio.text = getString(texto)
        binding.tvEstadoReenvio.setTextColor(
            ContextCompat.getColor(
                this,
                if (activo && permiso) R.color.estado_ok else R.color.estado_error
            )
        )
        binding.btnServicio.text = getString(
            if (activo) R.string.btn_detener_registro else R.string.btn_iniciar_registro
        )
    }

    /**
     * Reintenta enviar a Telegram las transferencias pendientes.
     * [mostrarResultado] = true cuando lo pide el usuario con el botón (muestra aviso siempre).
     */
    private fun reintentarPendientes(mostrarResultado: Boolean) {
        if (!config.telegramConfigurado) {
            if (mostrarResultado) mostrarToast(getString(R.string.reenvio_falta_config))
            return
        }
        if (store.pendientes().isEmpty()) {
            if (mostrarResultado) mostrarToast(getString(R.string.reenvio_sin_pendientes))
            return
        }
        val token = config.tokenTelegram
        val chatId = config.chatIdTelegram
        binding.btnReintentar.isEnabled = false
        executor.execute {
            val enviadas = EnvioPendientes.enviar(store, token, chatId)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                binding.btnReintentar.isEnabled = true
                mostrarHistorial()
                if (enviadas > 0) {
                    mostrarToast(getString(R.string.reenvio_pendientes_ok, enviadas))
                } else if (mostrarResultado) {
                    val quedan = store.pendientes().isNotEmpty()
                    mostrarToast(
                        getString(
                            if (quedan) R.string.reenvio_pendientes_error
                            else R.string.reenvio_sin_pendientes
                        )
                    )
                }
            }
        }
    }

    private fun abrirAjustesBateria() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (e: Exception) {
            abrirInfoApp()
        }
    }

    private fun mostrarDialogoPermiso() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialogo_permiso_titulo)
            .setMessage(R.string.dialogo_permiso_mensaje)
            .setPositiveButton(R.string.dialogo_permiso_abrir) { _, _ -> abrirAjustesNotificaciones() }
            .setNeutralButton(R.string.dialogo_permiso_info_app) { _, _ -> abrirInfoApp() }
            .setNegativeButton(R.string.dialogo_permiso_ahora_no, null)
            .show()
    }

    private fun abrirAjustesNotificaciones() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    // En Android 13+ las apps instaladas fuera de Play Store tienen el acceso a notificaciones
    // bloqueado ("Ajuste restringido"). Se desbloquea desde Información de la app > menu ⋮ >
    // "Permitir ajustes restringidos".
    private fun abrirInfoApp() {
        try {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            )
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun tieneAccesoNotificaciones(): Boolean {
        val habilitados = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        return habilitados.split(":").any { it.contains(packageName) }
    }

    private fun actualizarEstadoPermiso() {
        val activo = tieneAccesoNotificaciones()
        binding.tvEstadoPermiso.text = getString(
            if (activo) R.string.permiso_activo else R.string.permiso_inactivo
        )
        binding.tvEstadoPermiso.setTextColor(
            ContextCompat.getColor(this, if (activo) R.color.estado_ok else R.color.estado_error)
        )
    }

    private fun mostrarHistorial() {
        val lista = store.listar()
        binding.historialContainer.removeAllViews()
        val pendientes = lista.count { !it.enviada }
        binding.btnReintentar.isEnabled = true
        binding.btnReintentar.visibility = if (pendientes > 0) View.VISIBLE else View.GONE
        if (pendientes > 0) {
            binding.btnReintentar.text = getString(R.string.btn_reintentar_n, pendientes)
        }
        if (lista.isEmpty()) {
            val pad = (resources.displayMetrics.density * 18).toInt()
            val vacio = TextView(this).apply {
                text = getString(R.string.sin_historial)
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.texto_secundario))
                textSize = 14f
                setLineSpacing(0f, 1.15f)
                setPadding(0, pad, 0, pad)
            }
            binding.historialContainer.addView(vacio)
            return
        }
        lista.take(MAX_HISTORIAL_VISIBLE).forEach { t ->
            val item = ItemHistorialBinding.inflate(layoutInflater, binding.historialContainer, false)
            item.tvMonto.text = t.monto.ifBlank { "Monto no indicado" }
            item.tvFecha.text = t.fechaHora
            item.tvCliente.text = t.nombreTransferente.ifBlank { "Cliente no indicado" }
            if (t.codigoReferencia.isNotBlank()) {
                item.tvReferencia.visibility = View.VISIBLE
                item.tvReferencia.text = getString(R.string.referencia, t.codigoReferencia)
            } else {
                item.tvReferencia.visibility = View.GONE
            }
            item.tvEstadoEnvio.visibility = if (t.enviada) View.GONE else View.VISIBLE
            binding.historialContainer.addView(item.root)
        }
    }

    private fun mostrarToast(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val MAX_HISTORIAL_VISIBLE = 10
    }
}
