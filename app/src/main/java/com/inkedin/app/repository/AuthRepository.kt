package com.inkedin.app.repository

import com.google.gson.Gson
import com.inkedin.app.model.CadastroRequest
import com.inkedin.app.model.CadastroResponse
import com.inkedin.app.model.LoginRequest
import com.inkedin.app.model.Usuario
import com.inkedin.app.network.RetrofitClient

class AuthRepository(private val session: SessionManager) {

    suspend fun login(email: String, senha: String): Result<Usuario> {
        return try {
            val r = RetrofitClient.api.login(LoginRequest(email, senha))
            val usuario = r.usuario
            if (r.sucesso && usuario != null) {
                session.salvar(usuario)
                Result.success(usuario)
            } else {
                Result.failure(Exception(r.mensagem ?: "Email ou senha incorretos."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun cadastrar(
        nome: String, email: String, senha: String, tipo: String
    ): Result<Usuario> {
        return try {
            val resp = RetrofitClient.api.cadastro(CadastroRequest(nome, email, senha, tipo))
            if (resp.isSuccessful && resp.body()?.sucesso == true) {
                // Igual ao site: depois de cadastrar, já faz o login
                login(email, senha)
            } else {
                // Em erro (400/500) o corpo vem em errorBody, não em body
                val erro = runCatching {
                    Gson().fromJson(resp.errorBody()?.string(), CadastroResponse::class.java).erro
                }.getOrNull()
                Result.failure(Exception(erro ?: "Não foi possível cadastrar. O e-mail pode já estar em uso."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Não foi possível conectar ao servidor."))
        }
    }

    suspend fun logout() = session.limpar()
}