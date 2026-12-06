package com.inkedin.app.repository

import com.inkedin.app.model.AvaliacaoRequest
import com.inkedin.app.model.FavoritoRequest
import com.inkedin.app.model.MinhaAvaliacao
import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient
import retrofit2.HttpException

class TatuadorRepository {

    suspend fun buscar(
        nome: String?, estilo: String?, cidade: String?,
        estado: String?, precoMax: Int?, avaliacaoMin: Int?,
    ): Result<List<Tatuador>> {
        return try {
            val r = RetrofitClient.api.buscarTatuadores(
                nome, estilo, cidade, estado, precoMax, avaliacaoMin
            )
            if (r.success) Result.success(r.data.orEmpty())
            else Result.failure(Exception(r.message ?: "Erro ao buscar tatuadores."))
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun getTatuador(id: Int): Result<Tatuador> {
        return try {
            val r = RetrofitClient.api.getTatuador(id)
            val tatuador = r.data
            if (r.success && tatuador != null) Result.success(tatuador)
            else Result.failure(Exception(r.message ?: "Tatuador não encontrado."))
        } catch (e: HttpException) {
            // Quando a API responde 404, o Retrofit lança HttpException
            Result.failure(
                Exception(if (e.code() == 404) "Tatuador não encontrado." else "Erro no servidor.")
            )
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun checarFavorito(clienteId: Int, tatuadorId: Int): Boolean {
        return try {
            RetrofitClient.api.checarFavorito(clienteId, tatuadorId).favoritado
        } catch (e: Exception) {
            false
        }
    }

    suspend fun definirFavorito(
        clienteId: Int, tatuadorId: Int, favoritar: Boolean
    ): Result<Unit> {
        return try {
            val body = FavoritoRequest(clienteId, tatuadorId)
            val r = if (favoritar) RetrofitClient.api.favoritar(body)
            else RetrofitClient.api.desfavoritar(body)
            if (r.success) Result.success(Unit)
            else Result.failure(Exception(r.message ?: "Erro ao atualizar favorito."))
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun avaliar(
        clienteId: Int, tatuadorId: Int, nota: Int, comentario: String
    ): Result<Unit> {
        return try {
            val r = RetrofitClient.api.avaliar(
                AvaliacaoRequest(
                    clienteId,
                    tatuadorId,
                    nota,
                    comentario
                )
            )
            if (r.success) Result.success(Unit)
            else Result.failure(Exception(r.message ?: "Erro ao enviar a avaliação."))
        } catch (e: HttpException) {
            Result.failure(Exception("O servidor recusou a avaliação (código ${e.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    // null = o cliente ainda não avaliou este tatuador
    suspend fun minhaAvaliacao(clienteId: Int, tatuadorId: Int): MinhaAvaliacao? {
        return try {
            RetrofitClient.api.minhaAvaliacao(clienteId, tatuadorId).data
        } catch (e: Exception) {
            null
        }
    }
}