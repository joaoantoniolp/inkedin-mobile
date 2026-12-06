package com.inkedin.app.network

import com.inkedin.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Definida por build type em app/build.gradle.kts (debug = http://localhost:3000/).
    // Para usar outro endereço, defina inkedin.apiUrl.debug no local.properties.
    private const val BASE_URL = BuildConfig.BASE_URL

    private val client = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        )
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Monta a URL de uma imagem salva em backend/uploads
    fun imageUrl(arquivo: String?): String? =
        arquivo?.let { "${BASE_URL}uploads/$it" }
}