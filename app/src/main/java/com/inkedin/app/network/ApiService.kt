package com.inkedin.app.network

import com.inkedin.app.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("cadastro")
    suspend fun cadastro(@Body body: CadastroRequest): Response<CadastroResponse>

    @GET("api/tatuadores")
    suspend fun buscarTatuadores(
        @Query("nome") nome: String? = null,
        @Query("estilo") estilo: String? = null,
        @Query("cidade") cidade: String? = null,
        @Query("estado") estado: String? = null,
        @Query("preco_max") precoMax: Int? = null,
        @Query("avaliacao_min") avaliacaoMin: Int? = null,
    ): ApiResponse<List<Tatuador>>

    @GET("api/tatuadores/{id}")
    suspend fun getTatuador(@Path("id") id: Int): ApiResponse<Tatuador>

    @GET("api/favoritos/{clienteId}")
    suspend fun getFavoritos(@Path("clienteId") clienteId: Int): ApiResponse<List<Tatuador>>

    @POST("api/favoritos")
    suspend fun favoritar(@Body body: FavoritoRequest): SimpleResponse

    // O DELETE do Retrofit não aceita body por padrão, então usamos @HTTP
    @HTTP(method = "DELETE", path = "api/favoritos", hasBody = true)
    suspend fun desfavoritar(@Body body: FavoritoRequest): SimpleResponse

    @GET("api/favoritos/check/{clienteId}/{tatuadorId}")
    suspend fun checarFavorito(
        @Path("clienteId") clienteId: Int,
        @Path("tatuadorId") tatuadorId: Int,
    ): FavoritoCheck
}