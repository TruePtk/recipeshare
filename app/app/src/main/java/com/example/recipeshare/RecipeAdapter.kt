// ============================================================
// RecipeAdapter.kt — Adapter do RecyclerView de receitas
// Padrão idêntico ao NoteListAdapter do professor
// ============================================================

package com.example.recipeshare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder

// onItemClick é uma função passada pela Activity que será chamada ao clicar no card
class RecipeAdapter(
    private val recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit
) : Adapter<RecipeAdapter.RecipeHolder>() {

    // Cria a view de cada item inflando o layout recipe_item.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.recipe_item, parent, false)
        return RecipeHolder(view)
    }

    // Preenche os dados de cada item da lista
    override fun onBindViewHolder(holder: RecipeHolder, position: Int) {
        val recipe = recipes[position]
        holder.txtTitulo.text    = recipe.title
        holder.txtCategoria.text = recipe.category

        // Define o clique no card inteiro
        holder.itemView.setOnClickListener {
            onItemClick(recipe)
        }
    }

    // Retorna a quantidade de itens na lista
    override fun getItemCount() = recipes.size

    // ViewHolder guarda referências aos elementos visuais do item
    class RecipeHolder(itemView: View) : ViewHolder(itemView) {
        val txtTitulo:    TextView = itemView.findViewById(R.id.txtTitulo)
        val txtCategoria: TextView = itemView.findViewById(R.id.txtCategoria)
    }
}
