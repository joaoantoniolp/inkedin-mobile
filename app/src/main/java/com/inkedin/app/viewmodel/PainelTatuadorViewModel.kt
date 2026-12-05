package com.inkedin.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkedin.app.model.PerfilRequest
import com.inkedin.app.model.PortfolioItem
import com.inkedin.app.model.Tatuador
import com.inkedin.app.model.Usuario
import com.inkedin.app.repository.PainelRepository
import com.inkedin.app.repository.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class FormPerfil(
    val bio: String = "",
    val estudio: String = "",
    val cidade: String = "",
    val estado: String = "",
    val valorMinimo: String = "",
    val valorMaximo: String = "",
    val instagram: String = "",
    val telefone: String = "",
    val estilos: Set<String> = emptySet(),
)

data class Aviso(val texto: String, val erro: Boolean = false)

class PainelTatuadorViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val repo = PainelRepository(app)

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var perfil by mutableStateOf<Tatuador?>(null)   // null = ainda não salvou o perfil
        private set
    var portfolio by mutableStateOf<List<PortfolioItem>>(emptyList())
        private set
    var form by mutableStateOf(FormPerfil())
        private set
    var carregando by mutableStateOf(true)
        private set
    var erroCarga by mutableStateOf<String?>(null)
        private set
    var salvando by mutableStateOf(false)
        private set
    var enviandoFoto by mutableStateOf(false)
        private set
    var enviandoPortfolio by mutableStateOf(false)
        private set
    var aviso by mutableStateOf<Aviso?>(null)
        private set

    // Carrega uma vez ao criar. Trocar de aba não apaga o que foi digitado.
    init { carregar() }

    fun carregar() {
        viewModelScope.launch {
            carregando = true
            erroCarga = null
            val u = session.usuario.first()
            usuario = u
            if (u != null) {
                repo.carregar(u.id)
                    .onSuccess { t ->
                        perfil = t
                        portfolio = t?.portfolio.orEmpty()
                        if (t != null) form = t.paraForm()
                    }
                    .onFailure { erroCarga = it.message }
            }
            carregando = false
        }
    }

    fun editar(transformar: (FormPerfil) -> FormPerfil) {
        form = transformar(form)
    }

    fun limparAviso() { aviso = null }

    fun salvar() {
        val u = usuario ?: return
        val f = form
        val min = f.valorMinimo.toDoubleOrNull() ?: 0.0
        val max = f.valorMaximo.toDoubleOrNull() ?: 0.0

        if (min > 0 && max > 0 && min > max) {
            aviso = Aviso("O valor mínimo não pode ser maior que o máximo.", erro = true)
            return
        }
        if (f.estado.isNotBlank() && f.estado.length != 2) {
            aviso = Aviso("Use a sigla do estado com 2 letras (ex.: GO).", erro = true)
            return
        }

        viewModelScope.launch {
            salvando = true
            val pedido = PerfilRequest(
                bio = f.bio.trim(),
                estudio = f.estudio.trim(),
                cidade = f.cidade.trim(),
                estado = f.estado.trim(),
                valorMinimo = min,
                valorMaximo = max,
                instagram = f.instagram.trim(),
                telefone = f.telefone.trim(),
                estilos = f.estilos.toList(),
            )
            val r = repo.salvar(u.id, pedido)
            if (r.isSuccess) {
                aviso = Aviso("Perfil salvo!")
                // Recarrega para pegar o id do perfil, caso tenha sido criado agora
                repo.carregar(u.id).onSuccess { t ->
                    perfil = t
                    portfolio = t?.portfolio.orEmpty()
                }
            } else {
                aviso = Aviso(r.exceptionOrNull()?.message ?: "Erro ao salvar.", erro = true)
            }
            salvando = false
        }
    }

    fun enviarFotoPerfil(uri: Uri) {
        val u = usuario ?: return
        if (perfil == null) {
            aviso = Aviso("Salve seu perfil antes de enviar a foto.", erro = true)
            return
        }
        viewModelScope.launch {
            enviandoFoto = true
            repo.enviarFotoPerfil(u.id, uri)
                .onSuccess { arquivo ->
                    perfil = perfil?.copy(fotoPerfil = arquivo)
                    aviso = Aviso("Foto de perfil atualizada!")
                }
                .onFailure { aviso = Aviso(it.message ?: "Erro ao enviar a foto.", erro = true) }
            enviandoFoto = false
        }
    }

    fun enviarPortfolio(
        uri: Uri, titulo: String, descricao: String, estilo: String,
        onSucesso: () -> Unit,
    ) {
        val u = usuario ?: return
        viewModelScope.launch {
            enviandoPortfolio = true
            repo.enviarPortfolio(u.id, uri, titulo, descricao, estilo)
                .onSuccess { item ->
                    portfolio = listOf(item) + portfolio
                    aviso = Aviso("Foto adicionada ao portfólio!")
                    onSucesso()
                }
                .onFailure { aviso = Aviso(it.message ?: "Erro ao enviar a foto.", erro = true) }
            enviandoPortfolio = false
        }
    }

    fun excluirPortfolio(id: Int) {
        viewModelScope.launch {
            repo.excluirPortfolio(id)
                .onSuccess {
                    portfolio = portfolio.filter { it.id != id }
                    aviso = Aviso("Foto removida.")
                }
                .onFailure { aviso = Aviso(it.message ?: "Erro ao excluir a foto.", erro = true) }
        }
    }
}

private fun Tatuador.paraForm() = FormPerfil(
    bio = bio.orEmpty(),
    estudio = estudio.orEmpty(),
    cidade = cidade.orEmpty(),
    estado = estado.orEmpty(),
    valorMinimo = valorMinimo?.takeIf { it > 0 }?.toInt()?.toString().orEmpty(),
    valorMaximo = valorMaximo?.takeIf { it > 0 }?.toInt()?.toString().orEmpty(),
    instagram = instagram.orEmpty(),
    telefone = telefone.orEmpty(),
    estilos = estilos.orEmpty().toSet(),
)