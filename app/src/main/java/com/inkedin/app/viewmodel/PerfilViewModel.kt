package com.inkedin.app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkedin.app.model.MinhaAvaliacao
import com.inkedin.app.model.Tatuador
import com.inkedin.app.model.Usuario
import com.inkedin.app.repository.SessionManager
import com.inkedin.app.repository.TatuadorRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PerfilViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val repo = TatuadorRepository()

    var tatuador by mutableStateOf<Tatuador?>(null)
        private set
    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var carregando by mutableStateOf(true)
        private set
    var erro by mutableStateOf<String?>(null)
        private set
    var favoritado by mutableStateOf(false)
        private set
    var processandoFavorito by mutableStateOf(false)
        private set

    // Avaliação
    var minhaAvaliacao by mutableStateOf<MinhaAvaliacao?>(null)
        private set
    var enviandoAvaliacao by mutableStateOf(false)
        private set
    var erroAvaliacao by mutableStateOf<String?>(null)
        private set

    fun carregar(id: Int) {
        viewModelScope.launch {
            carregando = true
            erro = null
            usuario = session.usuario.first()

            repo.getTatuador(id)
                .onSuccess { tatuador = it }
                .onFailure { erro = it.message }

            // Só cliente favorita e avalia
            val u = usuario
            if (u != null && u.tipo == "cliente" && tatuador != null) {
                favoritado = repo.checarFavorito(u.id, id)
                minhaAvaliacao = repo.minhaAvaliacao(u.id, id)
            }
            carregando = false
        }
    }

    fun alternarFavorito() {
        val u = usuario ?: return
        val t = tatuador ?: return
        if (processandoFavorito) return

        viewModelScope.launch {
            processandoFavorito = true
            val novoEstado = !favoritado
            repo.definirFavorito(u.id, t.id, novoEstado)
                .onSuccess { favoritado = novoEstado }
            processandoFavorito = false
        }
    }

    fun avaliar(nota: Int, comentario: String, onSucesso: () -> Unit) {
        val u = usuario ?: return
        val t = tatuador ?: return
        if (nota < 1) {
            erroAvaliacao = "Escolha uma nota de 1 a 5 estrelas."
            return
        }
        viewModelScope.launch {
            enviandoAvaliacao = true
            erroAvaliacao = null
            val texto = comentario.trim()
            val r = repo.avaliar(u.id, t.id, nota, texto)
            if (r.isSuccess) {
                minhaAvaliacao = MinhaAvaliacao(nota, texto.ifBlank { null })
                // Recarrega o perfil para atualizar a média e a lista de avaliações
                repo.getTatuador(t.id).onSuccess { tatuador = it }
                onSucesso()
            } else {
                erroAvaliacao = r.exceptionOrNull()?.message
            }
            enviandoAvaliacao = false
        }
    }

    fun limparErroAvaliacao() { erroAvaliacao = null }
}