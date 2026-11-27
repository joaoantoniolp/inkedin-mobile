package com.inkedin.app.repository

import com.inkedin.app.model.FavoritoRequest
import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient

class FavoritoRepository {

    suspend fun listar(clienteId: Int): Result<List<Tatuador>> {
        return try {
            val r = RetrofitClient.api.getFavoritos(clienteId)
            if (r.success) Result.success(r.data.orEmpty())
            else Result.failure(Exception(r.message ?: "Erro ao buscar favoritos."))
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun remover(clienteId: Int, tatuadorId: Int): Result<Unit> {
        return try {
            val r = RetrofitClient.api.desfavoritar(FavoritoRequest(clienteId, tatuadorId))
            if (r.success) Result.success(Unit)
            else Result.failure(Exception(r.message ?: "Erro ao remover favorito."))
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }
}