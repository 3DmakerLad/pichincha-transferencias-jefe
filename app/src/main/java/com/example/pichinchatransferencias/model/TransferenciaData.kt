package com.example.pichinchatransferencias.model

/**
 * Datos estructurados que extrae el parser de una notificación del banco.
 * [enviada] indica si ya se reenvió a Telegram; si es false queda pendiente de reintento.
 */
data class TransferenciaData(
    val monto: String,
    val nombreTransferente: String,
    val codigoReferencia: String,
    val fechaHora: String,
    val textoCompleto: String,
    val enviada: Boolean = false
)
