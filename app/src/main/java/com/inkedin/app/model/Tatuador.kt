package com.inkedin.app.model

import com.google.gson.annotations.SerializedName

data class Tatuador(
    val id: Int,
    val nome: String,
    val email: String? = null,
    val telefone: String? = null,
    val bio: String? = null,
    val estudio: String? = null,
    val cidade: String? = null,
    val estado: String? = null,
    @SerializedName("valor_minimo") val valorMinimo: Double? = null,
    @SerializedName("valor_maximo") val valorMaximo: Double? = null,
    @SerializedName("avaliacao_media") val avaliacaoMedia: Double? = null,
    val instagram: String? = null,
    @SerializedName("foto_perfil") val fotoPerfil: String? = null,
    val estilos: List<String>? = null,
    val portfolio: List<PortfolioItem>? = null,
    val avaliacoes: List<Avaliacao>? = null,
)

data class PortfolioItem(
    val id: Int,
    val titulo: String? = null,
    val descricao: String? = null,
    @SerializedName("imagem_url") val imagemUrl: String,
    val estilo: String? = null,
)

data class Avaliacao(
    val nota: Int,
    val comentario: String? = null,
    @SerializedName("cliente_nome") val clienteNome: String,
)