// ============================================================
// LoginModels.kt — Modelos de dados de autenticação e respostas
// ============================================================

package com.example.recipeshare

// Dados enviados no corpo do POST /auth/login
data class LoginRequest(
    val username: String,
    val password: String
)

// Resposta do servidor após login bem-sucedido
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserInfo = UserInfo()
)

// Informações básicas do usuário retornadas pelo servidor
data class UserInfo(
    val id: Int = 0,
    val username: String = "",
    val role: String = ""
)

// Corpo da requisição para criar/editar receita
data class RecipeRequest(
    val title: String,
    val description: String,
    val ingredients: String,
    val instructions: String,
    val category: String
)

// Resposta genérica de sucesso do servidor
data class MessageResponse(
    val message: String = "",
    val id: Int = 0
)
