// ============================================================
// Recipe.kt — Modelo de dados de uma receita
// Usado tanto para o retorno da API (Retrofit) quanto
// para o banco local (SQLite)
// ============================================================

package com.example.recipeshare

// Data class representa os dados de uma receita
// Os nomes dos campos devem ser iguais aos campos do JSON da API
data class Recipe(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val ingredients: String = "",
    val instructions: String = "",
    val category: String = ""
)
