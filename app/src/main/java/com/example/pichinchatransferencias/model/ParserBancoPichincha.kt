package com.example.pichinchatransferencias.model

import java.util.regex.Pattern

/** Parser adaptado al formato típico de SMS de Banco Pichincha.
   * Busca patrones como: "$ XX.XX", "A NOMBRE DE [nombre]", "CÓDIGO: XXXX",
   * y fechas/horas al final del mensaje.
   * Descarta intencionalmente notificaciones que contengan palabras clave
   * de seguridad (OTP, código, clave, inicio de sesión). */
object ParserBancoPichincha {

    /** Extrae los datos clave de un SMS del banco Pichincha.
     * Devuelve null si el SMS no parece ser una notificación de transferencia. */
    fun parsearSms(textoSms: String): TransferenciaData? {
        val upper = textoSms.toUpperCase()

        // 1. DESCARTAR: Si contiene palabras clave de seguridad, no procesar
        val palabrasDescartar = listOf("OTP", "CÓDIGO", "CLAVE", "INICIO DE SESIÓN", "SEGURIDAD")
        if (palabrasDescartar.any { upper.contains(it) }) {
            return null
        }

        // 1. MONTO: Buscar patrón "$ NÚMERO" o "NÚMERO,XX" (el primer número con punto que encontremos después de un signo de dólar o al inicio)
        val monto = extraerMonto(textoSms)

        // 2. NOMBRE: Buscar "A NOMBRE DE [nombre]" o "A FAVOR DE [nombre]"
        val nombre = extraerNombre(textoSms)

        // 3. CÓDIGO DE REFERENCIA: Buscar "CÓDIGO:" o "REF:" seguido de alfanuméricos
        val codigoReferencia = extraerCodigo(textoSms)

        // 4. FECHA Y HORA: Normalmente aparecen al final del SMS en formato "dd/MM/yyyy HH:mm" o solo "HH:MM"
        val fechaHora = extraerFechaHora(textoSms)

        // Validación final: el SMS debe contener palabras clave de transferencia
        val palabrasClave = listOf("TRANSFERENCIA", "RECIBISTE", "ABONO", "TRANSFER")
        if (!palabrasClave.any { upper.contains(it) }) {
            return null
        }

        return TransferenciaData(
            monto = monto,
            nombreTransferente = nombre,
            codigoReferencia = codigoReferencia,
            fechaHora = fechaHora,
            textoCompleto = textoSms
        )
    }

    /** Extrae el monto: busca "$" seguido de número, o un número con punto/decimal al inicio o después de "IMPORTE:" */
    private fun extraerMonto(texto: String): String {
        // Patrón 1: "$ 85.00" o "$85.00"
        val patronDolar = Pattern.compile("\\$\\s*([0-9.,]+)")
        val matcher = patronDolar.matcher(texto)
        if (matcher.find()) {
            return matcher.group(1).replace(".", "").replace(",", ".")
        }

        // Patrón 2: "IMPORTE: 85.00" o "Monto: 85.00"
        val patronTexto = Pattern.compile("(?:IMPORTE|MONTO)\\s*:\\s*([0-9.,]+)")
        matcher = patronTexto.matcher(texto)
        if (matcher.find()) {
            return matcher.group(1).replace(".", "").replace(",", ".")
        }

        // Patrón 3: Si el texto empieza con un número con punto (ej. "85.00 transferencia...")
        if (texto.trim().startsWith(".") || texto.trim().matches(Regex("^[0-9]+\\.[0-9]+"))) {
            return texto.trim().split(" ")[0].replace(".", "").replace(",", ".")
        }

        return "0.00"
    }

    /** Intenta extraer el nombre del beneficiario buscando "A NOMBRE DE" o "A FAVOR DE". */
    private fun extraerNombre(texto: String): String {
        // Patrón: "A NOMBRE DE Juan Pérez" o "A FAVOR DE María Gómez"
        val patrones = listOf("A NOMBRE DE ", "A FAVOR DE ")
        for (patron in patrones) {
            val idx = texto.indexOf(patron)
            if (idx >= 0) {
                val despues = texto.substring(idx + patron.length)
                // El nombre suele terminar en una coma, punto y seguido de "REF:" o fecha
                val fin = despues.indexOf(",")
                if (fin >= 0) {
                    return despues.substring(0, fin).trim()
                } else {
                    // Si no hay coma, tomar hasta el próximo espacio que venga seguido de "REF" o fecha
                    val palabras = despues.split(" ")
                    for (i in palabras.indices) {
                        if (palabras[i].equals("REF", ignoreCase = true) || patrones.any { despues.contains(it) }) {
                            return palabras.slice(0, i).joinToString(" ").trim()
                        }
                    }
                    return despues.trim()
                }
            }
        }
        // Si no encontró el patrón, devolver vacío (se mostrará "Cliente anónimo")
        return ""
    }

    /** Intenta extraer un código de referencia tipo "TRX-001" o "M-555" */
    private fun extraerCodigo(texto: String): String {
        // Patrón: "CÓDIGO: TRX-001" o "Código: M-555"
        val patrones = listOf("CÓDIGO:", "Código:", "REF:", "REF:")
        for (patron in patrones) {
            val idx = texto.indexOf(patron)
            if (idx >= 0) {
                val despues = texto.substring(idx + patron.length).trim()
                // El código suele ser alfanumérico corto (no contiene espacios)
                val fin = despues.indexOf(" ")
                if (fin >= 0) {
                    return despues.substring(0, fin).trim()
                } else {
                    return despues.trim()
                }
            }
        }
        // Si no encontró código, devolver "SIN-CODIGO"
        return "SIN-CODIGO"
    }

    /** Extrae la fecha y hora que normalmente aparecen al final del SMS.
     * Busca patrones como "14:30 14/12/2026" o solo "14:30". */
    private fun extraerFechaHora(texto: String): String {
        val ultimasPalabras = texto.split(" ").takeLast(2).joinToString(" ")
        // Si el último elemento tiene formato HH:MM y el anterior dd/MM/yyyy
        val partes = ultimasPalabras.split(" ")
        if (partes.size == 2) {
            val primero = partes[0]
            val segundo = partes[1]
            // Verificamos si primero es hora y segundo es fecha
            if (primero.matches(Regex("^\\d{2}:\\d{2}$")) && segundo.matches(Regex("^\\d{2}/\\d{2}/\\d{4}$"))) {
                return ultimasPalabras
            }
            // Si solo hay hora
            if (primero.matches(Regex("^\\d{2}:\\d{2}$"))) {
                return primero
            }
            // Si solo hay fecha
            if (segundo.matches(Regex("^\\d{2}/\\d{2}/\\d{4}$"))) {
                return segundo
            }
        }
        // Fallback: si el SMS contiene una fecha tipo dd/MM/yyyy, intentemos encontrarla
        val patronFecha = Pattern.compile("\\d{2}/\\d{2}/\\d{4}")
        val matcher = patronFecha.matcher(texto)
        if (matcher.find()) {
            // Devolver lo que haya después de la fecha (puede ser la hora)
            val despues = texto.substring(matcher.end()).trim()
            val hora = despues.split(" ").takeIf { it.matches(Regex("^\\d{2}:\\d{2}$")) }?.takeIf { it.isNotEmpty() }?.trim()
            return if (hora != null) "$matcher.group() $hora" else matcher.group()
        }
        return "HH:MM"
    }
}