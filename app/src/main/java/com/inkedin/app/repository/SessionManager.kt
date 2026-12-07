package com.inkedin.app.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.inkedin.app.model.Usuario
import com.inkedin.app.network.TokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sessao")

class SessionManager(private val context: Context) {

    private object Keys {
        val ID = intPreferencesKey("usuario_id")
        val NOME = stringPreferencesKey("usuario_nome")
        val EMAIL = stringPreferencesKey("usuario_email")
        val TIPO = stringPreferencesKey("usuario_tipo")
        val TOKEN = stringPreferencesKey("token")
    }

    // Emite o usuário logado, ou null se ninguém estiver logado.
    // Sessões antigas, salvas antes do JWT, não têm token: contam como deslogadas.
    val usuario: Flow<Usuario?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.ID]
        val token = prefs[Keys.TOKEN]
        TokenStore.token = token
        if (id == null || token == null) return@map null
        Usuario(
            id = id,
            nome = prefs[Keys.NOME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            tipo = prefs[Keys.TIPO] ?: "cliente",
        )
    }

    suspend fun salvar(usuario: Usuario, token: String) {
        TokenStore.token = token
        TokenStore.limparExpirada()
        context.dataStore.edit { prefs ->
            prefs[Keys.ID] = usuario.id
            prefs[Keys.NOME] = usuario.nome
            prefs[Keys.EMAIL] = usuario.email
            prefs[Keys.TIPO] = usuario.tipo
            prefs[Keys.TOKEN] = token
        }
    }

    // Logout
    suspend fun limpar() {
        TokenStore.token = null
        context.dataStore.edit { it.clear() }
    }
}
