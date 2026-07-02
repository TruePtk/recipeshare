// ============================================================
// SessionManager.kt — Gerencia o token JWT do usuário logado
// Salva e recupera o token usando SharedPreferences
// ============================================================

package com.example.recipeshare

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    // SharedPreferences é o armazenamento chave-valor do Android
    private val prefs: SharedPreferences =
        context.getSharedPreferences("RecipeSharePrefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN    = "jwt_token"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE     = "role"
    }

    // Salva os dados da sessão após login bem-sucedido
    fun saveSession(token: String, username: String, role: String) {
        prefs.edit().apply {
            putString(KEY_TOKEN,    token)
            putString(KEY_USERNAME, username)
            putString(KEY_ROLE,     role)
            apply()
        }
    }

    // Retorna o token JWT com prefixo "Bearer " (formato esperado pela API)
    fun getToken(): String {
        return "Bearer ${prefs.getString(KEY_TOKEN, "")}"
    }

    // Retorna o nome do usuário logado
    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }

    // Retorna o perfil do usuário ("admin" ou "user")
    fun getRole(): String {
        return prefs.getString(KEY_ROLE, "") ?: ""
    }

    // Verifica se há uma sessão ativa (token salvo)
    fun isLoggedIn(): Boolean {
        return prefs.getString(KEY_TOKEN, null) != null
    }

    // Remove todos os dados da sessão (logout)
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
