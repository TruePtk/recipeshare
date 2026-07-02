// ============================================================
// DatabaseHelper.kt — Banco de dados local SQLite
// Salva as receitas favoritas localmente no celular
// Padrão igual ao DatabaseHelper do professor
// ============================================================

package com.example.recipeshare

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME    = "recipeshare.db"
        private const val DATABASE_VERSION = 1

        // Nome da tabela e colunas
        private const val TABLE_FAVORITES  = "favorites"
        private const val COL_ID           = "id"
        private const val COL_TITLE        = "title"
        private const val COL_DESCRIPTION  = "description"
        private const val COL_INGREDIENTS  = "ingredients"
        private const val COL_INSTRUCTIONS = "instructions"
        private const val COL_CATEGORY     = "category"
    }

    // Chamado na primeira vez que o banco é criado
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_FAVORITES (
                $COL_ID           INTEGER PRIMARY KEY,
                $COL_TITLE        TEXT NOT NULL,
                $COL_DESCRIPTION  TEXT NOT NULL,
                $COL_INGREDIENTS  TEXT NOT NULL,
                $COL_INSTRUCTIONS TEXT NOT NULL,
                $COL_CATEGORY     TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    // Chamado quando a versão do banco aumenta
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)
    }

    // ------------------------------------------------------------
    // addFavorite — Salva uma receita como favorita localmente
    // Usa INSERT OR IGNORE para não duplicar se já existir
    // ------------------------------------------------------------
    fun addFavorite(recipe: Recipe) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_ID,           recipe.id)
            put(COL_TITLE,        recipe.title)
            put(COL_DESCRIPTION,  recipe.description)
            put(COL_INGREDIENTS,  recipe.ingredients)
            put(COL_INSTRUCTIONS, recipe.instructions)
            put(COL_CATEGORY,     recipe.category)
        }
        // INSERT OR IGNORE evita duplicatas
        db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        db.close()
    }

    // ------------------------------------------------------------
    // removeFavorite — Remove uma receita dos favoritos pelo ID
    // ------------------------------------------------------------
    fun removeFavorite(recipeId: Int) {
        val db = writableDatabase
        db.delete(TABLE_FAVORITES, "$COL_ID = ?", arrayOf(recipeId.toString()))
        db.close()
    }

    // ------------------------------------------------------------
    // getAllFavorites — Retorna todas as receitas favoritas salvas
    // ------------------------------------------------------------
    fun getAllFavorites(): List<Recipe> {
        val favorites = mutableListOf<Recipe>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FAVORITES ORDER BY $COL_TITLE", null)

        // Percorre cada linha do resultado e cria um objeto Recipe
        if (cursor.moveToFirst()) {
            do {
                val recipe = Recipe(
                    id           = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    title        = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    description  = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                    ingredients  = cursor.getString(cursor.getColumnIndexOrThrow(COL_INGREDIENTS)),
                    instructions = cursor.getString(cursor.getColumnIndexOrThrow(COL_INSTRUCTIONS)),
                    category     = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY))
                )
                favorites.add(recipe)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return favorites
    }

    // ------------------------------------------------------------
    // isFavorite — Verifica se uma receita já é favorita
    // ------------------------------------------------------------
    fun isFavorite(recipeId: Int): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_ID FROM $TABLE_FAVORITES WHERE $COL_ID = ?",
            arrayOf(recipeId.toString())
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }
}
