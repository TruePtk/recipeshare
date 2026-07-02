// ============================================================
// ApiService.kt — Interface de comunicação com o servidor
// Define todas as requisições HTTP usando Retrofit
// ============================================================

package com.example.recipeshare

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // POST /auth/login — faz login e recebe o token JWT
    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // POST /auth/register — cadastra novo usuário
    @POST("auth/register")
    fun register(@Body request: LoginRequest): Call<MessageResponse>

    // GET /recipes — lista todas as receitas do servidor
    @GET("recipes")
    fun getRecipes(@Header("Authorization") token: String): Call<List<Recipe>>

    // GET /recipes/{id} — busca uma receita pelo ID
    @GET("recipes/{id}")
    fun getRecipeById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<Recipe>

    // POST /recipes — cria nova receita (somente admin)
    @POST("recipes")
    fun createRecipe(
        @Header("Authorization") token: String,
        @Body recipe: RecipeRequest
    ): Call<MessageResponse>

    // PUT /recipes/{id} — edita uma receita (somente admin)
    @PUT("recipes/{id}")
    fun updateRecipe(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body recipe: RecipeRequest
    ): Call<MessageResponse>

    // DELETE /recipes/{id} — deleta uma receita (somente admin)
    @DELETE("recipes/{id}")
    fun deleteRecipe(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<MessageResponse>
}
