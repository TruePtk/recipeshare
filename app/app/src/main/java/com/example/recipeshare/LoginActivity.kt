// ============================================================
// LoginActivity.kt — Tela de login do app
// Envia usuário/senha para o servidor e salva o token JWT
// ============================================================

package com.example.recipeshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin:    Button
    private lateinit var txtCadastro: TextView

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        // Se já estiver logado, vai direto para a lista de receitas
        if (sessionManager.isLoggedIn()) {
            irParaLista()
            return
        }

        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin    = findViewById(R.id.btnLogin)
        txtCadastro = findViewById(R.id.txtCadastro)

        btnLogin.setOnClickListener { clickLogin() }

        // Navega para a tela de cadastro ao clicar no link
        txtCadastro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun clickLogin() {
        val username = edtUsername.text.toString().trim()
        val password = edtPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Preencha usuário e senha", Toast.LENGTH_SHORT).show()
            return
        }

        btnLogin.isEnabled = false
        btnLogin.text = "Entrando..."

        val loginRequest = LoginRequest(username, password)

        RetrofitClient.apiService.login(loginRequest).enqueue(object : Callback<LoginResponse> {

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                btnLogin.isEnabled = true
                btnLogin.text = "Entrar"

                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        sessionManager.saveSession(
                            token    = loginResponse.token,
                            username = loginResponse.user.username,
                            role     = loginResponse.user.role
                        )
                        Log.d("LOGIN", "Login OK: ${loginResponse.user.username}")
                        irParaLista()
                    }
                } else {
                    Log.e("LOGIN", "Erro HTTP: ${response.code()}")
                    Toast.makeText(this@LoginActivity, "Usuário ou senha incorretos", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                btnLogin.isEnabled = true
                btnLogin.text = "Entrar"
                Log.e("LOGIN", "Falha na conexão: ${t.message}")
                Toast.makeText(this@LoginActivity, "Erro de conexão. Servidor está rodando?", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun irParaLista() {
        val intent = Intent(this, RecipeListActivity::class.java)
        startActivity(intent)
        finish()
    }
}
