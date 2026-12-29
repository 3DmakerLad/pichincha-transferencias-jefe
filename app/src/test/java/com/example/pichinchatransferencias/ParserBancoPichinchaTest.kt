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

    @Test
    fun parseaHasRecibidoUnaTransferencia() {
        val datos = ParserBancoPichincha.parsearSms(
            "Has recibido una transferencia de $100,00 de María López"
        )

        assertNotNull(datos)
        assertEquals("100.00", datos?.monto)
        assertEquals("María López", datos?.nombreTransferente)
    }

    @Test
    fun parseaDeParteDeConMontoEnUSD() {
        val datos = ParserBancoPichincha.parsearSms(
            "Recibiste una transferencia de parte de PEDRO RAMÍREZ por USD 250,50. " +
                "Nro. de referencia: 445566. 2026-12-29 09:15"
        )

        assertNotNull(datos)
        datos!!
        assertEquals("250.50", datos.monto)
        assertEquals("PEDRO RAMÍREZ", datos.nombreTransferente)
        assertEquals("445566", datos.codigoReferencia)
        assertEquals("2026-12-29 09:15", datos.fechaHora)
    }

    @Test
    fun parseaTransferenciaRecibidaConNombreEnMayusculasYMontoConSufijoUSD() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia recibida de JUAN PÉREZ por 1.250,00 USD"
        )

        assertNotNull(datos)
        assertEquals("1250.00", datos?.monto)
        assertEquals("JUAN PÉREZ", datos?.nombreTransferente)
    }

    @Test
    fun parseaTransferenciaAMiCuentaConRefCorta() {
        val datos = ParserBancoPichincha.parsearSms(
            "Se ha realizado una transferencia a tu cuenta por $ 75,25. Ref: 778899"
        )

        assertNotNull(datos)
        datos!!
        assertEquals("75.25", datos.monto)
        assertEquals("", datos.nombreTransferente)
        assertEquals("778899", datos.codigoReferencia)
    }

    @Test
    fun parseaFechaConMesEnLetrasYHoraConH() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia recibida el 14 de diciembre de 2026 a las 14h30 por $ 40,00"
        )

        assertNotNull(datos)
        assertEquals("40.00", datos?.monto)
        assertEquals("14 de diciembre de 2026 14h30", datos?.fechaHora)
    }

    @Test
    fun prefiereElMontoDeLaTransferenciaAntesQueLaComision() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia por $ 1.234,56 y comisión $ 1,00"
        )

        assertEquals("1234.56", datos?.monto)
    }

    @Test
    fun parseaMontoPorSinSimboloDeDolar() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia a nombre de Juan Pérez por 85,50"
        )

        assertEquals("85.50", datos?.monto)
        assertEquals("Juan Pérez", datos?.nombreTransferente)
    }

    @Test
    fun parseaDepositoRecibido() {
        val datos = ParserBancoPichincha.parsearSms(
            "Depósito recibido por $ 300,00 de Ana Torres"
        )

        assertNotNull(datos)
        assertEquals("300.00", datos?.monto)
        assertEquals("Ana Torres", datos?.nombreTransferente)
    }

    @Test
    fun parseaMontoConUsdEnCampoMonto() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia recibida. Código de referencia: AB-123456. Monto: USD 99,90"
        )

        assertNotNull(datos)
        assertEquals("99.90", datos?.monto)
        assertEquals("AB-123456", datos?.codigoReferencia)
    }

    @Test
    fun extraeNumeroDeOperacionComoReferencia() {
        val datos = ParserBancoPichincha.parsearSms(
            "Transferencia recibida. Número de operación: 998877"
        )

        assertEquals("998877", datos?.codigoReferencia)
    }

    @Test
    fun descartaTransferenciasRechazadasOFallidas() {
        assertNull(
            ParserBancoPichincha.parsearSms(
                "Transferencia rechazada: no se pudo procesar el pago por $ 50,00"
            )
        )
        assertNull(
            ParserBancoPichincha.parsearSms(
                "Transferencia fallida por $ 20,00"
            )
        )
    }

    @Test
    fun descartaCodigoTemporalAunqueDigaTransferencia() {
        assertNull(
            ParserBancoPichincha.parsearSms(
                "Transferencia: tu código temporal es 123456"
            )
        )
    }
}
