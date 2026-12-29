package com.example.pichinchatransferencias.data

import android.content.Context
import com.example.pichinchatransferencias.model.TransferenciaData
import org.json.JSONArray
import org.json.JSONObject

/**
 * Historial local de transferencias detectadas (máximo 50).
 * Se guarda como JSON en SharedPreferences para no requerir base de datos.
 * También se usa para evitar reenviar dos veces la misma notificación.
 */
class TransferenciaStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun listar(): List<TransferenciaData> {
        val lista = mutableListOf<TransferenciaData>()
        val raw = prefs.getString(KEY_LISTA, null) ?: return lista
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                lista += TransferenciaData(
                    monto = obj.optString("monto"),
                    nombreTransferente = obj.optString("nombre"),
                    codigoReferencia = obj.optString("codigo"),
                    fechaHora = obj.optString("fechaHora"),
                    textoCompleto = obj.optString("texto")
                )
            }
        } catch (e: Exception) {
            // Historial corrupto: se ignora y se empieza de cero.
        }
        return lista
    }

    /** Guarda la transferencia si no estaba ya registrada. Devuelve true si era nueva. */
    @Synchronized
    fun agregarSiNueva(transferencia: TransferenciaData): Boolean {
        val lista = listar().toMutableList()
        val clave = clave(transferencia)
        if (lista.any { clave(it) == clave }) return false
        lista.add(0, transferencia)
        while (lista.size > MAX_ITEMS) lista.removeAt(lista.size - 1)
        guardarLista(lista)
        return true
    }

    @Synchronized
    fun limpiar() {
        prefs.edit().remove(KEY_LISTA).apply()
    }

    private fun guardarLista(lista: List<TransferenciaData>) {
        val array = JSONArray()
        for (t in lista) {
            array.put(JSONObject().apply {
                put("monto", t.monto)
                put("nombre", t.nombreTransferente)
                put("codigo", t.codigoReferencia)
                put("fechaHora", t.fechaHora)
                put("texto", t.textoCompleto)
            })
        }
        prefs.edit().putString(KEY_LISTA, array.toString()).apply()
    }

    private fun clave(t: TransferenciaData): String =
        "${t.monto}|${t.nombreTransferente}|${t.codigoReferencia}|${t.fechaHora}|${t.textoCompleto}"

    companion object {
        private const val PREFS_NAME = "pichincha_transferencias"
        private const val KEY_LISTA = "historial"
        private const val MAX_ITEMS = 50
    }
}
