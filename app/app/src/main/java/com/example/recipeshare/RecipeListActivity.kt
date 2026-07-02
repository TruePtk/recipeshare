// ============================================================
// RecipeListActivity.kt — Lista todas as receitas do servidor
// Admin vê botão "Nova Receita" no menu
// ============================================================

package com.example.recipeshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecipeListActivity : AppCompatActivity() {

    private lateinit var lstReceitas:    RecyclerView
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_list)

        sessionManager = SessionManager(this)

        supportActionBar?.title = "Receitas - ${sessionManager.getUsername()}"

        lstReceitas = findViewById(R.id.lstReceitas)
        lstReceitas.layoutManager = LinearLayoutManager(this)

        carregarReceitas()
    }

    private fun carregarReceitas() {
        val token = sessionManager.getToken()

        RetrofitClient.apiService.getRecipes(token).enqueue(object : Callback<List<Recipe>> {

            override fun onResponse(call: Call<List<Recipe>>, response: Response<List<Recipe>>) {
                if (response.isSuccessful) {
                    val receitas = response.body() ?: emptyList()
                    Log.d("LISTA", "Receitas carregadas: ${receitas.size}")
                    val adapter = RecipeAdapter(receitas) { receita -> abrirDetalhe(receita) }
                    lstReceitas.adapter = adapter
                } else if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession()
                    Toast.makeText(this@RecipeListActivity, "Sessao expirada. Faca login novamente.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this@RecipeListActivity, LoginActivity::class.java))
                    finish()
                }
            }

            override fun onFailure(call: Call<List<Recipe>>, t: Throwable) {
                Log.e("LISTA", "Erro: ${t.message}")
                Toast.makeText(this@RecipeListActivity, "Erro ao carregar receitas. Verifique o servidor.", Toast.LENGTH_LONG).show()
            }
        })
    }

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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_recipe_list, menu)
        // Esconde "Nova Receita" para usuários comuns
        menu.findItem(R.id.action_new_recipe).isVisible = sessionManager.getRole() == "admin"
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_new_recipe -> {
                startActivity(Intent(this, RecipeFormActivity::class.java))
                true
            }
            R.id.action_favorites -> {
                startActivity(Intent(this, FavoritesActivity::class.java))
                true
            }
            R.id.action_logout -> {
                sessionManager.clearSession()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        carregarReceitas()
    }
}
