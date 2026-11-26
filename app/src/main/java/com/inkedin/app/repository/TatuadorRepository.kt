package com.inkedin.app.repository

import com.inkedin.app.model.Tatuador
import com.inkedin.app.network.RetrofitClient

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
}