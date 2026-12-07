package com.inkedin.app.model

import com.google.gson.annotations.SerializedName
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
    val token: String? = null, // JWT enviado nas rotas protegidas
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

data class PerfilRequest(
    val bio: String,
    val estudio: String,
    val cidade: String,
    val estado: String,
    @SerializedName("valor_minimo") val valorMinimo: Double,
    @SerializedName("valor_maximo") val valorMaximo: Double,
    val instagram: String,
    val telefone: String,
    val estilos: List<String>,
)

data class FotoPerfilData(
    @SerializedName("foto_perfil") val fotoPerfil: String,
)

data class AvaliacaoRequest(
    @SerializedName("cliente_id") val clienteId: Int,
    @SerializedName("tatuador_id") val tatuadorId: Int,
    val nota: Int,
    val comentario: String,
)

data class AvaliacaoResponse(
    val success: Boolean,
    @SerializedName("avaliacao_media") val avaliacaoMedia: Double? = null,
    val message: String? = null,
)

data class MinhaAvaliacao(
    val nota: Int,
    val comentario: String? = null,
)