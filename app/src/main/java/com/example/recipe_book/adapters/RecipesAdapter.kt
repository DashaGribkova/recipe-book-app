package com.example.recipe_book.adapters

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recipe_book.R
import com.example.recipe_book.models.Recipe
import java.io.File

class RecipesAdapter(
    private var recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipesAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.recipeImage)
        val title: TextView = itemView.findViewById(R.id.recipeTitle)
        val time: TextView = itemView.findViewById(R.id.recipeTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recipe = recipes[position]

        holder.title.text = recipe.title
        holder.time.text = "${recipe.cookingTime} мин, легко"

        loadRecipeImage(holder.image, recipe.imageUri)

        holder.itemView.setOnClickListener {
            onItemClick(recipe)
        }
    }

    private fun loadRecipeImage(imageView: ImageView, imageUriString: String?) {
        if (!imageUriString.isNullOrEmpty()) {
            try {
                Log.d("RecipesAdapter", "Загружаем фото: $imageUriString")

                if (imageUriString.startsWith("/data/")) {
                    val file = File(imageUriString)
                    if (file.exists()) {
                        imageView.setImageURI(Uri.fromFile(file))
                        Log.d("RecipesAdapter", "Фото загружено из файла: ${file.absolutePath}")
                    } else {
                        imageView.setImageResource(R.drawable.ic_recipe_placeholder)
                        Log.e("RecipesAdapter", "Файл не существует: $imageUriString")
                    }
                } else {
                    val imageUri = Uri.parse(imageUriString)
                    imageView.setImageURI(imageUri)
                    Log.d("RecipesAdapter", "Фото загружено из URI: $imageUriString")
                }
            } catch (e: Exception) {
                Log.e("RecipesAdapter", "Ошибка загрузки фото: ${e.message}")
                imageView.setImageResource(R.drawable.ic_recipe_placeholder)
            }
        } else {
            imageView.setImageResource(R.drawable.ic_recipe_placeholder)
            Log.d("RecipesAdapter", "URI фото пустой, используем стандартную иконку")
        }
    }

    override fun getItemCount(): Int {
        return recipes.size
    }

    fun updateRecipes(newRecipes: List<Recipe>) {
        recipes = newRecipes
        notifyDataSetChanged()
    }
}