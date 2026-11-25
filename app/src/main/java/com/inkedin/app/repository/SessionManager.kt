package com.inkedin.app.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.inkedin.app.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sessao")

class SessionManager(private val context: Context) {

    private object Keys {
        val ID = intPreferencesKey("usuario_id")
        val NOME = stringPreferencesKey("usuario_nome")
        val EMAIL = stringPreferencesKey("usuario_email")
        val TIPO = stringPreferencesKey("usuario_tipo")
    }

    // Emite o usuário logado, ou null se ninguém estiver logado
    val usuario: Flow<Usuario?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.ID] ?: return@map null
        Usuario(
            id = id,
            nome = prefs[Keys.NOME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            tipo = prefs[Keys.TIPO] ?: "cliente",
        )
    }

    suspend fun salvar(usuario: Usuario) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ID] = usuario.id
            prefs[Keys.NOME] = usuario.nome
            prefs[Keys.EMAIL] = usuario.email
            prefs[Keys.TIPO] = usuario.tipo
        }
    }

    // Logout
    suspend fun limpar() {
        context.dataStore.edit { it.clear() }
    }
}