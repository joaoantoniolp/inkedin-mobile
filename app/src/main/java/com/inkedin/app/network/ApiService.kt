package com.inkedin.app.network

import com.inkedin.app.model.*
import retrofit2.Response
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody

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

    @GET("api/tatuadores/usuario/{usuarioId}")
    suspend fun getMeuPerfil(@Path("usuarioId") usuarioId: Int): ApiResponse<Tatuador>

    @PUT("api/tatuadores/usuario/{usuarioId}")
    suspend fun salvarPerfil(
        @Path("usuarioId") usuarioId: Int,
        @Body body: PerfilRequest,
    ): SimpleResponse

    @Multipart
    @POST("api/portfolio")
    suspend fun enviarFotoPortfolio(
        @Part imagem: MultipartBody.Part,
        @Part("usuario_id") usuarioId: RequestBody,
        @Part("titulo") titulo: RequestBody,
        @Part("descricao") descricao: RequestBody,
        @Part("estilo") estilo: RequestBody,
    ): ApiResponse<PortfolioItem>

    @Multipart
    @POST("api/portfolio/foto-perfil")
    suspend fun enviarFotoPerfil(
        @Part imagem: MultipartBody.Part,
        @Part("usuario_id") usuarioId: RequestBody,
    ): ApiResponse<FotoPerfilData>

    @DELETE("api/portfolio/{id}")
    suspend fun excluirFotoPortfolio(@Path("id") id: Int): SimpleResponse

    @POST("api/avaliacoes")
    suspend fun avaliar(@Body body: AvaliacaoRequest): AvaliacaoResponse

    @GET("api/avaliacoes/minha/{clienteId}/{tatuadorId}")
    suspend fun minhaAvaliacao(
        @Path("clienteId") clienteId: Int,
        @Path("tatuadorId") tatuadorId: Int,
    ): ApiResponse<MinhaAvaliacao>

    // LGPD: exclui a conta do usuário logado (identificado pelo token)
    @DELETE("api/conta")
    suspend fun excluirConta(): SimpleResponse
}
