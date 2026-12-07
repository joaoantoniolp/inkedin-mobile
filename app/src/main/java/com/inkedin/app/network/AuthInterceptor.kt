package com.inkedin.app.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Interceptor
import okhttp3.Response

// Guarda em memória o token JWT da sessão atual.
// Quem preenche é o SessionManager (ao fazer login e ao abrir o app).
object TokenStore {
    @Volatile
    var token: String? = null

    private val _sessaoExpirada = MutableStateFlow(false)

    // Vira true quando a API responde 401 para uma chamada que levava token:
    // o NavGraph observa e manda o usuário de volta para o login
    val sessaoExpirada: StateFlow<Boolean> = _sessaoExpirada.asStateFlow()

    fun marcarExpirada() { _sessaoExpirada.value = true }
    fun limparExpirada() { _sessaoExpirada.value = false }
}

// Adiciona "Authorization: Bearer <token>" em todas as chamadas quando há sessão
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = TokenStore.token
        val request = if (token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            TokenStore.token = null
            TokenStore.marcarExpirada()
        }
        return response
    }
}
