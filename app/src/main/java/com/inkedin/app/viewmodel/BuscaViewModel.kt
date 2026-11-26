package com.inkedin.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inkedin.app.model.Tatuador
import com.inkedin.app.repository.TatuadorRepository
import kotlinx.coroutines.launch

data class Filtros(
    val nome: String = "",
    val estilo: String = "",
    val cidade: String = "",
    val estado: String = "",
    val precoMax: Int? = null,
    val avaliacaoMin: Int? = null,
)

class BuscaViewModel : ViewModel() {

    private val repo = TatuadorRepository()

    var filtros by mutableStateOf(Filtros())
        private set
    var tatuadores by mutableStateOf<List<Tatuador>>(emptyList())
        private set
    var carregando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set

    // Busca inicial, igual ao useEffect do BuscaTattoo.tsx
    init { buscar() }

    fun aplicar(novos: Filtros) {
        filtros = novos
        buscar()
    }

    fun alternarEstilo(estilo: String) {
        aplicar(filtros.copy(estilo = if (filtros.estilo == estilo) "" else estilo))
    }

    fun limpar() = aplicar(Filtros())

    fun buscar() {
        viewModelScope.launch {
            carregando = true
            erro = null
            val f = filtros
            repo.buscar(
                nome = f.nome.takeIf { it.isNotBlank() },
                estilo = f.estilo.takeIf { it.isNotBlank() },
                cidade = f.cidade.takeIf { it.isNotBlank() },
                estado = f.estado.takeIf { it.isNotBlank() },
                precoMax = f.precoMax,
                avaliacaoMin = f.avaliacaoMin,
            )
                .onSuccess { tatuadores = it }
                .onFailure { erro = it.message }
            carregando = false
        }
    }
}