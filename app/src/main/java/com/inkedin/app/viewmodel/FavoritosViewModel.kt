package com.inkedin.app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkedin.app.model.Tatuador
import com.inkedin.app.model.Usuario
import com.inkedin.app.repository.FavoritoRepository
import com.inkedin.app.repository.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FavoritosViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val repo = FavoritoRepository()

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var favoritos by mutableStateOf<List<Tatuador>>(emptyList())
        private set
    var carregando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set
    var removendo by mutableStateOf<Int?>(null)
        private set

    fun carregar() {
        viewModelScope.launch {
            carregando = true
            erro = null
            val u = session.usuario.first()
            usuario = u
            if (u != null) {
                repo.listar(u.id)
                    .onSuccess { favoritos = it }
                    .onFailure { erro = it.message }
            }
            carregando = false
        }
    }

    fun remover(tatuadorId: Int) {
        val u = usuario ?: return
        viewModelScope.launch {
            removendo = tatuadorId
            repo.remover(u.id, tatuadorId)
                .onSuccess { favoritos = favoritos.filter { it.id != tatuadorId } }
            removendo = null
        }
    }
}