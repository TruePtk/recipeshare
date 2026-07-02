// ============================================================
// RecipeDetailActivity.kt — Exibe os detalhes de uma receita
// Permite favoritar/desfavoritar (todos os usuários)
// Admin pode editar e deletar a receita
// ============================================================

package com.example.recipeshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var txtTitulo:       TextView
    private lateinit var txtCategoria:    TextView
    private lateinit var txtDescricao:    TextView
    private lateinit var txtIngredientes: TextView
    private lateinit var txtModoPreparo:  TextView
    private lateinit var btnFavoritar:    Button
    private lateinit var btnEditar:       Button
    private lateinit var btnDeletar:      Button

    private lateinit var dbHelper:        DatabaseHelper
    private lateinit var sessionManager:  SessionManager

    private var recipeId    = 0
    private var isFavorite  = false
    private var isAdmin     = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_detail)

        dbHelper       = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        // Verifica se o usuário logado é admin
        isAdmin = sessionManager.getRole() == "admin"

        // Conecta os elementos visuais
        txtTitulo       = findViewById(R.id.txtTitulo)
        txtCategoria    = findViewById(R.id.txtCategoria)
        txtDescricao    = findViewById(R.id.txtDescricao)
        txtIngredientes = findViewById(R.id.txtIngredientes)
        txtModoPreparo  = findViewById(R.id.txtModoPreparo)
        btnFavoritar    = findViewById(R.id.btnFavoritar)
        btnEditar       = findViewById(R.id.btnEditar)
        btnDeletar      = findViewById(R.id.btnDeletar)

        // Recupera os dados enviados pela RecipeListActivity via Intent
        recipeId             = intent.getIntExtra("id", 0)
        val title        = intent.getStringExtra("title")        ?: ""
        val category     = intent.getStringExtra("category")     ?: ""
        val description  = intent.getStringExtra("description")  ?: ""
        val ingredients  = intent.getStringExtra("ingredients")  ?: ""
        val instructions = intent.getStringExtra("instructions") ?: ""

        // Preenche os campos da tela
        txtTitulo.text       = title
        txtCategoria.text    = "Categoria: $category"
        txtDescricao.text    = description
        txtIngredientes.text = ingredients
        txtModoPreparo.text  = instructions

        supportActionBar?.title = title

        // Mostra botões de admin apenas para administradores
        if (isAdmin) {
            btnEditar.visibility  = View.VISIBLE
            btnDeletar.visibility = View.VISIBLE
        } else {
            btnEditar.visibility  = View.GONE
            btnDeletar.visibility = View.GONE
        }

        // Verifica se já é favorito e atualiza o botão
        isFavorite = dbHelper.isFavorite(recipeId)
        atualizarBotaoFavorito()

        btnFavoritar.setOnClickListener {
            clickFavoritar(title, description, ingredients, instructions, category)
        }

        btnEditar.setOnClickListener {
            // Abre a tela de edição passando os dados atuais
            val intent = Intent(this, RecipeFormActivity::class.java)
            intent.putExtra("id",           recipeId)
            intent.putExtra("title",        title)
            intent.putExtra("description",  description)
            intent.putExtra("ingredients",  ingredients)
            intent.putExtra("instructions", instructions)
            intent.putExtra("category",     category)
            startActivity(intent)
        }

        btnDeletar.setOnClickListener { clickDeletar(title) }
    }

    // ------------------------------------------------------------
    // clickFavoritar — Adiciona ou remove dos favoritos locais
    // ------------------------------------------------------------
    private fun clickFavoritar(title: String, description: String,
                                ingredients: String, instructions: String, category: String) {
        if (isFavorite) {
            dbHelper.removeFavorite(recipeId)
            isFavorite = false
            Toast.makeText(this, "Removido dos favoritos", Toast.LENGTH_SHORT).show()
        } else {
            val recipe = Recipe(
                id           = recipeId,
                title        = title,
                description  = description,
                ingredients  = ingredients,
                instructions = instructions,
                category     = category
            )
            dbHelper.addFavorite(recipe)
            isFavorite = true
            Toast.makeText(this, "Adicionado aos favoritos!", Toast.LENGTH_SHORT).show()
        }
        atualizarBotaoFavorito()
    }

    // ------------------------------------------------------------
    // clickDeletar — Confirma e deleta a receita no servidor
    // ------------------------------------------------------------
    private fun clickDeletar(title: String) {
        // Exibe diálogo de confirmação antes de deletar
        AlertDialog.Builder(this)
            .setTitle("Deletar Receita")
            .setMessage("Tem certeza que deseja deletar \"$title\"?")
            .setPositiveButton("Deletar") { _, _ ->
                val token = sessionManager.getToken()
                RetrofitClient.apiService.deleteRecipe(token, recipeId)
                    .enqueue(object : Callback<MessageResponse> {
                        override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                            if (response.isSuccessful) {
                                Toast.makeText(this@RecipeDetailActivity, "Receita deletada!", Toast.LENGTH_SHORT).show()
                                // Remove dos favoritos locais também se existir
                                dbHelper.removeFavorite(recipeId)
                                finish() // Volta para a lista
                            } else {
                                Toast.makeText(this@RecipeDetailActivity, "Erro ao deletar", Toast.LENGTH_SHORT).show()
                            }
                        }
                        override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                            Log.e("DELETE", "Erro: ${t.message}")
                            Toast.makeText(this@RecipeDetailActivity, "Erro de conexão", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun atualizarBotaoFavorito() {
        btnFavoritar.text = if (isFavorite) "Remover dos Favoritos" else "Favoritar"
    }
}
