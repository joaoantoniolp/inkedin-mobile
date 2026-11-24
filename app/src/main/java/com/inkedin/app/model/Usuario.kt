package com.inkedin.app.model

data class Usuario(
    val id: Int,
    val nome: String,
    val email: String,
    val tipo: String, // "cliente" ou "tatuador"
    val telefone: String? = null,
)