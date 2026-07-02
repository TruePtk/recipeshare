// ============================================================
// RegisterActivity.kt — Tela de cadastro de novo usuário
// Chama POST /auth/register e volta para o login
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

class RegisterActivity : AppCompatActivity() {

    private lateinit var edtUsername:  EditText
    private lateinit var edtPassword:  EditText
    private lateinit var edtConfirm:   EditText
    private lateinit var btnCadastrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        supportActionBar?.title = "Criar Conta"

        edtUsername  = findViewById(R.id.edtUsername)
        edtPassword  = findViewById(R.id.edtPassword)
        edtConfirm   = findViewById(R.id.edtConfirm)
        btnCadastrar = findViewById(R.id.btnCadastrar)

        btnCadastrar.setOnClickListener { clickCadastrar() }
    }

    // ------------------------------------------------------------
    // clickCadastrar — Valida campos e envia requisição de cadastro
    // ------------------------------------------------------------
    private fun clickCadastrar() {
        val username = edtUsername.text.toString().trim()
        val password = edtPassword.text.toString().trim()
        val confirm  = edtConfirm.text.toString().trim()

        // Validações básicas
        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirm) {
            Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        btnCadastrar.isEnabled = false
        btnCadastrar.text = "Cadastrando..."

        val request = LoginRequest(username, password)

        RetrofitClient.apiService.register(request).enqueue(object : Callback<MessageResponse> {

            override fun onResponse(call: Call<MessageResponse>, response: Response<MessageResponse>) {
                btnCadastrar.isEnabled = true
                btnCadastrar.text = "Cadastrar"

                if (response.isSuccessful) {
                    Toast.makeText(this@RegisterActivity, "Conta criada com sucesso! Faça login.", Toast.LENGTH_LONG).show()
                    finish() // Volta para o Login
                } else if (response.code() == 409) {
                    Toast.makeText(this@RegisterActivity, "Nome de usuário já existe", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@RegisterActivity, "Erro ao cadastrar", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<MessageResponse>, t: Throwable) {
                btnCadastrar.isEnabled = true
                btnCadastrar.text = "Cadastrar"
                Log.e("REGISTER", "Erro: ${t.message}")
                Toast.makeText(this@RegisterActivity, "Erro de conexão", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
