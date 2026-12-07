package com.inkedin.app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkedin.app.model.Usuario
import com.inkedin.app.repository.AuthRepository
import com.inkedin.app.repository.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val repo = AuthRepository(session)

    // Usuário logado (null = ninguém logado)
    val usuario = session.usuario.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Estado que a tela observa
    var carregando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set

    fun login(email: String, senha: String, onSucesso: (Usuario) -> Unit) {
        if (email.isBlank() || senha.isBlank()) {
            erro = "Preencha todos os campos."
            return
        }
        viewModelScope.launch {
            carregando = true
            erro = null
            repo.login(email.trim(), senha,)
                .onSuccess(onSucesso)
                .onFailure { erro = it.message }
            carregando = false
        }
    }
    fun cadastrar(
        nome: String, email: String, senha: String, tipo: String,
        onSucesso: () -> Unit,
    ) {
        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            erro = "Preencha todos os campos."
            return
        }
        if (senha.length < 6) {
            erro = "A senha deve ter pelo menos 6 caracteres."
            return
        }
        viewModelScope.launch {
            carregando = true
            erro = null
            repo.cadastrar(nome.trim(), email.trim(), senha, tipo)
                .onSuccess { onSucesso() }
                .onFailure { erro = it.message }
            carregando = false
        }
    }

    fun limparErro() { erro = null }

    var excluindo by mutableStateOf(false)
        private set

    fun excluirConta(onConcluido: () -> Unit) {
        viewModelScope.launch {
            excluindo = true
            erro = null
            repo.excluirConta()
                .onSuccess { onConcluido() }
                .onFailure { erro = it.message }
            excluindo = false
        }
    }

    fun sair(onConcluido: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onConcluido()
        }
    }
}