package com.example.pichinchatransferencias.model

/** Datos estructurados que extrae el parser de un SMS del banco. */
data class TransferenciaData(
    val monto: String,
    val nombreTransferente: String,
    val codigoReferencia: String,
    val fechaHora: String,
    val textoCompleto: String
)