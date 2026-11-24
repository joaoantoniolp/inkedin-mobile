package com.inkedin.app.model

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
)

data class SimpleResponse(val success: Boolean, val message: String? = null)
data class FavoritoCheck(val success: Boolean, val favoritado: Boolean = false)

data class LoginRequest(val email: String, val senha: String)
data class LoginResponse(
    val sucesso: Boolean,
    val usuario: Usuario? = null,
    val mensagem: String? = null,
)

data class CadastroRequest(
    val nome: String,
    val email: String,
    val senha: String,
    val tipo: String,
)
data class CadastroResponse(
    val sucesso: Boolean = false,
    val id: Int? = null,
    val erro: String? = null,
)

data class FavoritoRequest(
    @com.google.gson.annotations.SerializedName("cliente_id") val clienteId: Int,
    @com.google.gson.annotations.SerializedName("tatuador_id") val tatuadorId: Int,
)