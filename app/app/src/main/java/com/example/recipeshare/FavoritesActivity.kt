// ============================================================
// FavoritesActivity.kt — Lista os favoritos salvos localmente
// Lê do banco SQLite local — funciona sem internet
// ============================================================

package com.example.recipeshare

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesActivity : AppCompatActivity() {

    private lateinit var lstFavoritos: RecyclerView
    private lateinit var txtVazio:     TextView
    private lateinit var dbHelper:     DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        supportActionBar?.title = "Meus Favoritos"

        dbHelper    = DatabaseHelper(this)
        lstFavoritos = findViewById(R.id.lstFavoritos)
        txtVazio     = findViewById(R.id.txtVazio)

        lstFavoritos.layoutManager = LinearLayoutManager(this)

        carregarFavoritos()
    }

    // ------------------------------------------------------------
    // carregarFavoritos — Lê do banco SQLite local (sem internet)
    // ------------------------------------------------------------
    private fun carregarFavoritos() {
        val favoritos = dbHelper.getAllFavorites()

        if (favoritos.isEmpty()) {
            // Exibe mensagem quando não há favoritos
            txtVazio.visibility     = android.view.View.VISIBLE
            lstFavoritos.visibility = android.view.View.GONE
        } else {
            txtVazio.visibility     = android.view.View.GONE
            lstFavoritos.visibility = android.view.View.VISIBLE

            val adapter = RecipeAdapter(favoritos) { receita ->
                abrirDetalhe(receita)
            }
            lstFavoritos.adapter = adapter
        }
    }

    // Abre o detalhe da receita favorita
    private fun abrirDetalhe(recipe: Recipe) {
        val intent = Intent(this, RecipeDetailActivity::class.java)
        intent.putExtra("id",           recipe.id)
        intent.putExtra("title",        recipe.title)
        intent.putExtra("description",  recipe.description)
        intent.putExtra("ingredients",  recipe.ingredients)
        intent.putExtra("instructions", recipe.instructions)
        intent.putExtra("category",     recipe.category)
        startActivity(intent)
    }

    // Recarrega ao voltar da tela de detalhe (caso desfavoritou)
    override fun onResume() {
        super.onResume()
        carregarFavoritos()
    }
}
