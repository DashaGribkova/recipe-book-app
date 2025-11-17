package com.example.recipe_book.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recipe_book.R
import com.example.recipe_book.adapters.RecipesAdapter
import com.example.recipe_book.data.RecipeRepository
import com.example.recipe_book.models.Recipe
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecipesAdapter
    private lateinit var fab: FloatingActionButton

    private lateinit var btnSoup: Button
    private lateinit var btnSalads: Button
    private lateinit var btnMainDishes: Button
    private lateinit var btnDesserts: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.title = "Книга рецептов"

        initViews()
        setupRecyclerView()
        setupFab()
        setupCategoryButtons()

        Log.d("MainActivity", "MainActivity создана")
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recipesRecyclerView)
        fab = findViewById(R.id.addRecipeFab)
        btnSoup = findViewById(R.id.btnSoup)
        btnSalads = findViewById(R.id.btnSalads)
        btnMainDishes = findViewById(R.id.btnMainDishes)
        btnDesserts = findViewById(R.id.btnDesserts)
    }

    private fun setupRecyclerView() {
        val recipesFromRepo = RecipeRepository.getAllRecipes()

        recipesFromRepo.forEach { recipe ->
            Log.d("MainActivity", "Рецепт: ${recipe.title}, фото: ${recipe.imageUri}")
        }

        adapter = RecipesAdapter(recipesFromRepo) { recipe ->
            showRecipeDetails(recipe)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        Log.d("MainActivity", "RecyclerView настроен, рецептов: ${recipesFromRepo.size}")
    }

    private fun setupFab() {
        fab.setOnClickListener {
            Log.d("MainActivity", "Нажата кнопка добавления рецепта")
            val intent = Intent(this, AddRecipeActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupCategoryButtons() {
        btnSoup.setOnClickListener {
            Log.d("MainActivity", "Фильтр: Супы")
            filterRecipesByCategory("Супы")
        }
        btnSalads.setOnClickListener {
            Log.d("MainActivity", "Фильтр: Салаты")
            filterRecipesByCategory("Салаты")
        }
        btnMainDishes.setOnClickListener {
            Log.d("MainActivity", "Фильтр: Основное")
            filterRecipesByCategory("Основное")
        }
        btnDesserts.setOnClickListener {
            Log.d("MainActivity", "Фильтр: Десерты")
            filterRecipesByCategory("Десерты")
        }
    }

    private fun filterRecipesByCategory(category: String) {
        val filteredRecipes = RecipeRepository.getRecipesByCategory(category)
        Log.d("MainActivity", "Найдено рецептов в категории '$category': ${filteredRecipes.size}")
        adapter.updateRecipes(filteredRecipes)
    }

    private fun showRecipeDetails(recipe: Recipe) {
        Log.d("MainActivity", "Нажат рецепт: ${recipe.title}, фото: ${recipe.imageUri}")
        val intent = Intent(this, RecipeDetailActivity::class.java).apply {
            putExtra("recipe_id", recipe.id)
            putExtra("recipe_title", recipe.title)
            putExtra("recipe_description", recipe.description)
            putExtra("recipe_category", recipe.category)
            putExtra("recipe_time", recipe.cookingTime)
            putStringArrayListExtra("recipe_ingredients", ArrayList(recipe.ingredients))
            putStringArrayListExtra("recipe_steps", ArrayList(recipe.steps))
            putExtra("recipe_image_uri", recipe.imageUri)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        Log.d("MainActivity", "onResume() - обновляем список рецептов")

        val updatedRecipes = RecipeRepository.getAllRecipes()
        updatedRecipes.forEach { recipe ->
            Log.d("MainActivity", "Обновленный рецепт: ${recipe.title}, фото: ${recipe.imageUri}")
        }
        Log.d("MainActivity", "Всего рецептов после обновления: ${updatedRecipes.size}")
        adapter.updateRecipes(updatedRecipes)
    }

    override fun onSupportNavigateUp(): Boolean {
        return true
    }
}