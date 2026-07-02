// ============================================================
// RetrofitClient.kt — Configura e fornece a instância do Retrofit
// Padrão similar ao exemplo do professor com JacksonConverterFactory
// ============================================================

package com.example.recipeshare

import retrofit2.Retrofit
import retrofit2.converter.jackson.JacksonConverterFactory

object RetrofitClient {

    // IMPORTANTE: Altere o BASE_URL conforme o ambiente:
    // - Emulador Android Studio: "http://10.0.2.2:3000/"
    // - Celular físico: use o IP Wi-Fi do computador (ex: "http://192.168.X.X:3000/")
    //   Para descobrir o IP: abra o CMD e execute "ipconfig", use o "Endereço IPv4" do Wi-Fi
    private const val BASE_URL = "http://10.0.2.2:3000/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(JacksonConverterFactory.create()) // igual ao professor
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
