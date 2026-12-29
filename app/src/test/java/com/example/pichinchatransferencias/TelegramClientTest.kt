package com.example.pichinchatransferencias

import com.example.pichinchatransferencias.model.TransferenciaData
import com.example.pichinchatransferencias.network.TelegramClient
import org.junit.Assert.assertEquals
import org.junit.Test

class TelegramClientTest {

    @Test
    fun formateaTransferenciaConTodosLosDatos() {
        val datos = TransferenciaData(
            monto = "85.50",
            nombreTransferente = "Juan Pérez",
            codigoReferencia = "TRX-001",
            fechaHora = "14/12/2026 14:30",
            textoCompleto = "Recibiste una transferencia..."
        )

        val esperado = "💸 NUEVA TRANSFERENCIA\n" +
            "💰 Monto: 85.50\n" +
            "👤 Cliente: Juan Pérez\n" +
            "🔖 Referencia: TRX-001\n" +
            "🕒 Fecha: 14/12/2026 14:30"

        assertEquals(esperado, TelegramClient.formatearTransferencia(datos))
    }

    @Test
    fun usaValoresPorDefectoCuandoFaltanDatos() {
        val datos = TransferenciaData(
            monto = "",
            nombreTransferente = "",
            codigoReferencia = "",
            fechaHora = "",
            textoCompleto = "Recibiste una transferencia"
        )

        val esperado = "💸 NUEVA TRANSFERENCIA\n" +
            "💰 Monto: No indicado\n" +
            "👤 Cliente: No indicado\n" +
            "🔖 Referencia: No indicada\n" +
            "🕒 Fecha: No indicada"

        assertEquals(esperado, TelegramClient.formatearTransferencia(datos))
    }
}
