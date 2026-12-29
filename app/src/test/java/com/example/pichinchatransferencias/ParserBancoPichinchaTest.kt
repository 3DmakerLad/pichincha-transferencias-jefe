package com.example.pichinchatransferencias

import com.example.pichinchatransferencias.model.ParserBancoPichincha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ParserBancoPichinchaTest {

    @Test
    fun parseaTransferenciaTipicaConMontoNombreCodigoYFecha() {
        val sms = "Recibiste una transferencia a nombre de Juan Pérez por $ 85,50. " +
            "Código de referencia: TRX-001. 14/12/2026 14:30"

        val datos = ParserBancoPichincha.parsearSms(sms)

        assertNotNull(datos)
        datos!!
        assertEquals("85.50", datos.monto)
        assertEquals("Juan Pérez", datos.nombreTransferente)
        assertEquals("TRX-001", datos.codigoReferencia)
        assertEquals("14/12/2026 14:30", datos.fechaHora)
        assertEquals(sms, datos.textoCompleto)
    }

    @Test
    fun normalizaMontoConSeparadorDeMilesYComaDecimal() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia recibida por $ 1.234,56 de María Gómez"
        )

        assertNotNull(datos)
        assertEquals("1234.56", datos?.monto)
        assertEquals("María Gómez", datos?.nombreTransferente)
    }

    @Test
    fun normalizaMontoConPuntoDecimal() {
        val datos = ParserBancoPichincha.parsearSms(
            "Recibiste una transferencia por $ 100.00"
        )

        assertEquals("100.00", datos?.monto)
    }

    @Test
    fun extraeNombreConA_FavorDe() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia a favor de Carlos Ruiz por $ 20,00"
        )

        assertEquals("Carlos Ruiz", datos?.nombreTransferente)
        assertEquals("20.00", datos?.monto)
    }

    @Test
    fun extraeMontoCuandoUsaImporte() {
        val datos = ParserBancoPichincha.parsearSms(
            "ABONO recibido. IMPORTE: 150,75"
        )

        assertEquals("150.75", datos?.monto)
    }

    @Test
    fun descartaNotificacionesDeSeguridad() {
        assertNull(
            ParserBancoPichincha.parsearSms(
                "Tu código de verificación es 123456. No compartas tu clave."
            )
        )
        assertNull(
            ParserBancoPichincha.parsearSms(
                "Transferencia: ingresa tu OTP 998877"
            )
        )
    }

    @Test
    fun ignoraMensajesQueNoSonTransferencias() {
        assertNull(ParserBancoPichincha.parsearSms("Tu saldo disponible es $ 100,00"))
        assertNull(ParserBancoPichincha.parsearSms(""))
    }

    @Test
    fun usaValoresPorDefectoCuandoFaltanDatos() {
        val datos = ParserBancoPichincha.parsearSms("Recibiste una transferencia")

        assertNotNull(datos)
        datos!!
        assertEquals(ParserBancoPichincha.MONTO_NO_INDICADO, datos.monto)
        assertEquals("", datos.nombreTransferente)
        assertEquals("", datos.codigoReferencia)
        assertEquals("", datos.fechaHora)
    }
}
