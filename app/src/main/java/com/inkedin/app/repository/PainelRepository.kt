package com.inkedin.app.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.inkedin.app.model.PerfilRequest
import com.inkedin.app.model.PortfolioItem
import com.inkedin.app.model.SimpleResponse
import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

private val TIPOS_ACEITOS = listOf("image/jpeg", "image/png", "image/webp")
private const val LIMITE_BYTES = 5 * 1024 * 1024 // o backend aceita até 5 MB

// Em erro (400, 403...) a API explica o motivo em { "message": "..." }.
// Mostra essa mensagem (ex.: "Telefone inválido") em vez de só o código.
private fun mensagemDeErro(e: Exception): String {
    if (e !is HttpException) return "Não foi possível conectar ao servidor."
    val doServidor = runCatching {
        Gson().fromJson(e.response()?.errorBody()?.string(), SimpleResponse::class.java)?.message
    }.getOrNull()
    return doServidor ?: "O servidor recusou a operação (código ${e.code()})."
}

class PainelRepository(private val context: Context) {

    // data = null quando o tatuador ainda não preencheu o perfil
    suspend fun carregar(usuarioId: Int): Result<Tatuador?> {
        return try {
            val r = RetrofitClient.api.getMeuPerfil(usuarioId)
            if (r.success) Result.success(r.data)
            else Result.failure(Exception(r.message ?: "Erro ao carregar o perfil."))
        } catch (e: Exception) {
            Result.failure(Exception(mensagemDeErro(e)))
        }
    }

    suspend fun salvar(usuarioId: Int, perfil: PerfilRequest): Result<Unit> {
        return try {
            val r = RetrofitClient.api.salvarPerfil(usuarioId, perfil)
            if (r.success) Result.success(Unit)
            else Result.failure(Exception(r.message ?: "Erro ao salvar o perfil."))
        } catch (e: Exception) {
            Result.failure(Exception(mensagemDeErro(e)))
        }
    }

    suspend fun enviarFotoPerfil(usuarioId: Int, uri: Uri): Result<String> {
        val parte = criarParte(uri).getOrElse { return Result.failure(it) }
        return try {
            val r = RetrofitClient.api.enviarFotoPerfil(parte, texto(usuarioId.toString()))
            val arquivo = r.data?.fotoPerfil
            if (r.success && arquivo != null) Result.success(arquivo)
            else Result.failure(Exception(r.message ?: "Erro ao enviar a foto."))
        } catch (e: Exception) {
            Result.failure(Exception(mensagemDeErro(e)))
        }
    }

    suspend fun enviarPortfolio(
        usuarioId: Int, uri: Uri, titulo: String, descricao: String, estilo: String,
    ): Result<PortfolioItem> {
        val parte = criarParte(uri).getOrElse { return Result.failure(it) }
        return try {
            val r = RetrofitClient.api.enviarFotoPortfolio(
                parte,
                texto(usuarioId.toString()),
                texto(titulo),
                texto(descricao),
                texto(estilo),
            )
            val item = r.data
            if (r.success && item != null) Result.success(item)
            else Result.failure(Exception(r.message ?: "Erro ao enviar a foto."))
        } catch (e: Exception) {
            Result.failure(Exception(mensagemDeErro(e)))
        }
    }

    suspend fun excluirPortfolio(id: Int): Result<Unit> {
        return try {
            val r = RetrofitClient.api.excluirFotoPortfolio(id)
            if (r.success) Result.success(Unit)
            else Result.failure(Exception(r.message ?: "Erro ao excluir a foto."))
        } catch (e: Exception) {
            Result.failure(Exception(mensagemDeErro(e)))
        }
    }

    // Lê a imagem escolhida e monta a parte "imagem" do envio multipart.
    // O nome do campo precisa ser "imagem", igual ao upload.single('imagem') do backend.
    private suspend fun criarParte(uri: Uri): Result<MultipartBody.Part> =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val tipo = resolver.getType(uri) ?: "image/jpeg"
            if (tipo !in TIPOS_ACEITOS) {
                return@withContext Result.failure<MultipartBody.Part>(
                    Exception("Use uma imagem JPG, PNG ou WEBP.")
                )
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure<MultipartBody.Part>(
                    Exception("Não foi possível ler a imagem.")
                )
            if (bytes.size > LIMITE_BYTES) {
                return@withContext Result.failure<MultipartBody.Part>(
                    Exception("Imagem muito grande. O máximo é 5 MB.")
                )
            }
            val extensao = when (tipo) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            Result.success(
                MultipartBody.Part.createFormData(
                    "imagem", "foto.$extensao", bytes.toRequestBody(tipo.toMediaType())
                )
            )
        }

    private fun texto(valor: String): RequestBody =
        valor.toRequestBody("text/plain".toMediaType())
}