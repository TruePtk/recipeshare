// ============================================================
// RecipeFormActivity.kt — Formulário para criar/editar receitas
// Acessível somente para admin
// Se receber um "id" via Intent, edita a receita existente
// Se não receber, cria uma nova receita
// ============================================================

package com.example.recipeshare

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecipeFormActivity : AppCompatActivity() {

    private lateinit var edtTitle:        EditText
    private lateinit var edtDescription:  EditText
    private lateinit var edtIngredients:  EditText
    private lateinit var edtInstructions: EditText
    private lateinit var edtCategory:     EditText
    private lateinit var btnSalvar:       Button

    private lateinit var sessionManager: SessionManager

    private var recipeId = 0         // 0 significa nova receita
    private var isEditing = false    // true se está editando uma receita existente

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_form)

        sessionManager = SessionManager(this)

        // Conecta os elementos visuais
        edtTitle        = findViewById(R.id.edtTitle)
        edtDescription  = findViewById(R.id.edtDescription)
        edtIngredients  = findViewById(R.id.edtIngredients)
        edtInstructions = findViewById(R.id.edtInstructions)
        edtCategory     = findViewById(R.id.edtCategory)
        btnSalvar       = findViewById(R.id.btnSalvar)

        // Verifica se veio com dados (edição) ou vazio (criação)
        recipeId  = intent.getIntExtra("id", 0)
        isEditing = recipeId != 0

        if (isEditing) {
            // Preenche os campos com os dados existentes
            supportActionBar?.title = "Editar Receita"
            edtTitle.setText(intent.getStringExtra("title"))
            edtDescription.setText(intent.getStringExtra("description"))
            edtIngredients.setText(intent.getStringExtra("ingredients"))
            edtInstructions.setText(intent.getStringExtra("instructions"))
            edtCategory.setText(intent.getStringExtra("category"))
        } else {
            supportActionBar?.title = "Nova Receita"
        }

        btnSalvar.setOnClickListener { clickSalvar() }
    }

    // ------------------------------------------------------------
    // clickSalvar — Cria ou edita a receita no servidor
    // ------------------------------------------------------------
    private fun clickSalvar() {
        val title        = edtTitle.text.toString().trim()
        val description  = edtDescription.text.toString().trim()
        val ingredients  = edtIngredients.text.toString().trim()
        val instructions = edtInstructions.text.toString().trim()
        val category     = edtCategory.text.toString().trim()

        // Valida campos obrigatórios
        if (title.isEmpty() || description.isEmpty() || ingredients.isEmpty() || instructions.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show()
            return
        }

        btnSalvar.isEnabled = false
        btnSalvar.text = "Salvando..."

        val token  = sessionManager.getToken()
        val recipe = RecipeRequest(title, description, ingredients, instructions, category.ifEmpty { "Geral" })

        if (isEditing) {
            // Edita receita existente via PUT
            RetrofitClient.apiService.updateRecipe(token, recipeId, recipe)
                .enqueue(object : Callback<MessageResponse> {
                    override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                        btnSalvar.isEnabled = true
                        btnSalvar.text = "Salvar"
                        if (response.isSuccessful) {
                            Toast.makeText(this@RecipeFormActivity, "Receita atualizada!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@RecipeFormActivity, "Erro ao atualizar receita", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                        btnSalvar.isEnabled = true
                        btnSalvar.text = "Salvar"
                        Log.e("FORM", "Erro: ${t.message}")
                        Toast.makeText(this@RecipeFormActivity, "Erro de conexão", Toast.LENGTH_SHORT).show()
                    }
                })
        } else {
            // Cria nova receita via POST
            RetrofitClient.apiService.createRecipe(token, recipe)
                .enqueue(object : Callback<MessageResponse> {
                    override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                        btnSalvar.isEnabled = true
                        btnSalvar.text = "Salvar"
                        if (response.isSuccessful) {
                            Toast.makeText(this@RecipeFormActivity, "Receita criada!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@RecipeFormActivity, "Erro ao criar receita", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                        btnSalvar.isEnabled = true
                        btnSalvar.text = "Salvar"
                        Log.e("FORM", "Erro: ${t.message}")
                        Toast.makeText(this@RecipeFormActivity, "Erro de conexão", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}
