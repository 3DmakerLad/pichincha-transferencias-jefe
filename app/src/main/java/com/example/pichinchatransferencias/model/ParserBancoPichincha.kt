package com.example.pichinchatransferencias.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import java.util.regex.Pattern

/**
 * Parser de notificaciones de transferencia del Banco Pichincha.
 *
 * Extrae monto, nombre del cliente, código de referencia y fecha/hora a partir
 * del texto de una notificación. Descarta notificaciones de seguridad
 * (OTP, claves, códigos de verificación, inicios de sesión), operaciones
 * fallidas y cualquier texto que no parezca una transferencia.
 */
object ParserBancoPichincha {

    private val PALABRAS_BLOQUEADAS = listOf(
        "OTP",
        "CLAVE",
        "CONTRASEÑA",
        "CONTRASENA",
        "INICIO DE SESIÓN",
        "INICIO DE SESION",
        "CÓDIGO DE VERIFICACIÓN",
        "CODIGO DE VERIFICACION",
        "CÓDIGO DE SEGURIDAD",
        "CODIGO DE SEGURIDAD",
        "CÓDIGO TEMPORAL",
        "CODIGO TEMPORAL",
        "CÓDIGO DE ACCESO",
        "CODIGO DE ACCESO",
        "TOKEN DE SEGURIDAD"
    )

    /** Operaciones fallidas, rechazadas o revertidas: no se reenvían. */
    private val PALABRAS_EXCLUIDAS = listOf(
        "NO SE PUDO",
        "FALLID",
        "RECHAZAD",
        "CANCELAD",
        "REVERTID",
        "ERROR AL",
        "ERROR EN"
    )

    private val PALABRAS_TRANSFERENCIA = listOf(
        "TRANSFER",
        "RECIBISTE",
        "ABONO",
        "DEPÓSITO",
        "DEPOSITO",
        "ACREDITAD",
        "ENVIASTE"
    )

    // --- Montos -----------------------------------------------------------------

    private val REGEX_MONTO_TEXTO = Pattern.compile(
        "(?:IMPORTE|MONTO|VALOR)\\s*:?\\s*(?:USD|US\\$)?\\s*\\$?\\s*([0-9][0-9.,]*)",
        Pattern.CASE_INSENSITIVE
    )

    /** "por $ 85,50", "de $ 1.234,56", "Recibiste $50", etc. */
    private val REGEX_MONTO_POR_DOLAR = Pattern.compile(
        "(?:POR|DE|RECIBISTE|RECIBID[AO]|ENVIASTE|ABONO|DEP[OÓ]SITO)\\s*\\$\\s*([0-9][0-9.,]*)",
        Pattern.CASE_INSENSITIVE
    )

    private val REGEX_MONTO_USD = Pattern.compile(
        "(?:USD|US\\$)\\s*\\$?\\s*([0-9][0-9.,]*)",
        Pattern.CASE_INSENSITIVE
    )

    private val REGEX_MONTO_DOLAR = Pattern.compile("\\$\\s*([0-9][0-9.,]*)")

    private val REGEX_MONTO_SUFIJO_USD = Pattern.compile(
        "([0-9][0-9.,]*)\\s*(?:USD|D[OÓ]LARES)\\b",
        Pattern.CASE_INSENSITIVE
    )

    /** "por 85,50" o "de 1.250,00" (sin símbolo, con dos decimales). */
    private val REGEX_MONTO_POR_SIN_SIMBOLO = Pattern.compile(
        "(?:POR|DE)\\s+([0-9][0-9.,]*[.,][0-9]{2})\\b",
        Pattern.CASE_INSENSITIVE
    )

    // --- Fecha y hora -----------------------------------------------------------

    private val REGEX_FECHA_ISO = Regex("\\b\\d{4}-\\d{2}-\\d{2}\\b")
    private val REGEX_FECHA_DMA = Regex("\\b\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\b")
    private val REGEX_FECHA_MESES = Regex(
        "\\b\\d{1,2}\\s+de\\s+(?:enero|febrero|marzo|abril|mayo|junio|julio|agosto|septiembre|setiembre|octubre|noviembre|diciembre)\\s+(?:de\\s+)?\\d{2,4}\\b",
        RegexOption.IGNORE_CASE
    )
    private val REGEX_HORA = Regex("\\b(?:[01]?\\d|2[0-3]):[0-5]\\d(?:[:][0-5]\\d)?\\b")
    private val REGEX_HORA_H = Regex("\\b(?:[01]?\\d|2[0-3])h[0-5]\\d\\b", RegexOption.IGNORE_CASE)

    // --- Nombre del cliente / transferente ---------------------------------------

    private val PATRONES_NOMBRE = listOf(
        Regex("A\\s+NOMBRE\\s+DE\\s+", RegexOption.IGNORE_CASE),
        Regex("A\\s+FAVOR\\s+DE\\s+", RegexOption.IGNORE_CASE),
        Regex("DE\\s+PARTE\\s+DE\\s+", RegexOption.IGNORE_CASE),
        Regex("ENVIAD[OA]S?\\s+POR\\s+", RegexOption.IGNORE_CASE),
        Regex("A\\s+LA\\s+CUENTA\\s+DE\\s+", RegexOption.IGNORE_CASE),
        Regex("BENEFICIARIO\\s*:?\\s*", RegexOption.IGNORE_CASE),
        Regex("ORDENANTE\\s*:?\\s*", RegexOption.IGNORE_CASE),
        Regex("REMITENTE\\s*:?\\s*", RegexOption.IGNORE_CASE),
        // "Transferencia de María López", "Transferencia recibida de JUAN PÉREZ", "Recibido de ..."
        // Solo si lo que sigue empieza con mayúscula (así no se confunde con "de $ 50").
        Regex(
            "(?:RECIBID[AO]|TRANSFERENCIA(?:\\s+RECIBIDA)?|TRANSFERIDO)\\s+DE\\s+(?=(?-i:[A-ZÁÉÍÓÚÑ]))",
            RegexOption.IGNORE_CASE
        )
    )

    /** Fallback para frases como "Transferencia de Juan Pérez" (nombres con mayúscula inicial). */
    private val REGEX_NOMBRE_DE =
        Regex("\\b[Dd][Ee]\\s+([A-ZÁÉÍÓÚÑ][a-záéíóúñ]+(?:\\s+[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+){0,3})")

    // --- Código de referencia / comprobante --------------------------------------

    private val PATRONES_CODIGO = listOf(
        Regex(
            "C[OÓ]DIGO(?:\\s+DE\\s+REFERENCIA)?\\s*[:#]\\s*([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "C[OÓ]DIGO\\s+DE\\s+REFERENCIA\\s+([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "NRO\\.?\\s*(?:DE\\s*)?REFERENCIA\\s*[:#]?\\s*([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "REFERENCIA\\s*[:#]?\\s*([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "\\bREF\\s*[:#]\\s*([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "(?:N[UÚ]MERO|NRO\\.?|NO\\.?|N°)\\s*(?:DE\\s*)?(?:OPERACI[OÓ]N|TRANSACCI[OÓ]N|COMPROBANTE)\\s*[:#]?\\s*(?=[A-Za-z0-9._-]*\\d)([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            "(?:COMPROBANTE|OPERACI[OÓ]N|TRANSACCI[OÓ]N)\\s*(?:NRO\\.?|N°|#)?\\s*[:#]\\s*(?=[A-Za-z0-9._-]*\\d)([A-Za-z0-9][A-Za-z0-9._-]*)",
            RegexOption.IGNORE_CASE
        )
    )

    private val REGEX_CORTE_NOMBRE = Regex(
        "(?:[,;\\n]|\\.\\s+|\\s+(?:(?:C[OÓ]DIGO|REF(?:ERENCIA)?|POR|CON|EL|EN|DESDE|HACIA|A\\s+LAS|NRO|FECHA)\\b|N°)" +
            "|\\s*\\$" +
            "|\\s+\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}" +
            "|\\s+\\d{4}-\\d{2}-\\d{2}" +
            "|\\s+\\d{1,2}:\\d{2})",
        RegexOption.IGNORE_CASE
    )

    /**
     * Extrae los datos de una notificación de transferencia.
     * Devuelve null si el texto no es una transferencia o es una notificación de seguridad.
     */
    fun parsearSms(textoSms: String): TransferenciaData? {
        val texto = textoSms.trim()
        if (texto.isEmpty()) return null

        val upper = texto.uppercase(Locale.ROOT)
        if (PALABRAS_BLOQUEADAS.any { upper.contains(it) }) return null
        if (PALABRAS_EXCLUIDAS.any { upper.contains(it) }) return null
        if (PALABRAS_TRANSFERENCIA.none { upper.contains(it) }) return null

        return TransferenciaData(
            monto = extraerMonto(texto) ?: MONTO_NO_INDICADO,
            nombreTransferente = extraerNombre(texto),
            codigoReferencia = extraerCodigo(texto),
            fechaHora = extraerFechaHora(texto),
            textoCompleto = texto
        )
    }

    private fun extraerMonto(texto: String): String? {
        val patrones = listOf(
            REGEX_MONTO_TEXTO,
            REGEX_MONTO_POR_DOLAR,
            REGEX_MONTO_USD,
            REGEX_MONTO_DOLAR,
            REGEX_MONTO_SUFIJO_USD,
            REGEX_MONTO_POR_SIN_SIMBOLO
        )
        for (patron in patrones) {
            val matcher = patron.matcher(texto)
            if (matcher.find()) {
                val bruto = matcher.group(1) ?: continue
                val normalizado = normalizarMonto(bruto)
                if (normalizado != null) return normalizado
            }
        }
        return null
    }

    /**
     * Convierte montos como "1.234,56", "1,234.56", "85,50", "85.00" a "1234.56".
     */
    private fun normalizarMonto(bruto: String): String? {
        val s = bruto.trim().trimEnd('.', ',')
        if (s.isEmpty()) return null

        val lastComma = s.lastIndexOf(',')
        val lastDot = s.lastIndexOf('.')
        val tieneComa = lastComma >= 0
        val tienePunto = lastDot >= 0

        val numero: String = when {
            tieneComa && tienePunto -> {
                if (lastComma > lastDot) {
                    // 1.234,56 -> coma decimal
                    s.replace(".", "").replace(',', '.')
                } else {
                    // 1,234.56 -> punto decimal
                    s.replace(",", "")
                }
            }
            tieneComa -> {
                if (s.count { it == ',' } > 1) {
                    // 1,234,567 -> separadores de miles
                    s.replace(",", "")
                } else {
                    val decimales = s.length - lastComma - 1
                    if (decimales == 3) s.replace(",", "") else s.replace(',', '.')
                }
            }
            tienePunto -> {
                if (s.count { it == '.' } > 1) {
                    // 1.234.567 -> separadores de miles
                    s.replace(".", "")
                } else {
                    val decimales = s.length - lastDot - 1
                    if (decimales == 3) s.replace(".", "") else s
                }
            }
            else -> s
        }

        return try {
            BigDecimal(numero).setScale(2, RoundingMode.HALF_UP).toPlainString()
        } catch (e: NumberFormatException) {
            null
        }
    }

    private fun extraerNombre(texto: String): String {
        for (patron in PATRONES_NOMBRE) {
            val match = patron.find(texto) ?: continue
            val resto = texto.substring(match.range.last + 1)
            val nombre = limpiarNombre(resto)
            if (nombre.isNotEmpty()) return nombre
        }
        val matchDe = REGEX_NOMBRE_DE.find(texto)
        if (matchDe != null) {
            return limpiarNombre(matchDe.groupValues[1])
        }
        return ""
    }

    private fun limpiarNombre(resto: String): String {
        val linea = resto.lineSequence().first().trim()
        val corte = REGEX_CORTE_NOMBRE.find(linea)
        val nombre = (if (corte != null) linea.substring(0, corte.range.first) else linea)
            .trim()
            .trimEnd('.', ',', ';', '-', ':')
        return nombre.take(60).trim()
    }

    private fun extraerCodigo(texto: String): String {
        for (patron in PATRONES_CODIGO) {
            val match = patron.find(texto) ?: continue
            val codigo = match.groupValues[1].trimEnd('.', ',', ';')
            if (codigo.isNotEmpty()) return codigo
        }
        return ""
    }

    private fun extraerFechaHora(texto: String): String {
        val fecha = REGEX_FECHA_ISO.find(texto)?.value
            ?: REGEX_FECHA_DMA.find(texto)?.value
            ?: REGEX_FECHA_MESES.find(texto)?.value
        val hora = REGEX_HORA.find(texto)?.value ?: REGEX_HORA_H.find(texto)?.value
        return when {
            fecha != null && hora != null -> "$fecha $hora"
            fecha != null -> fecha
            hora != null -> hora
            else -> ""
        }
    }

    const val MONTO_NO_INDICADO = "No indicado"
}
