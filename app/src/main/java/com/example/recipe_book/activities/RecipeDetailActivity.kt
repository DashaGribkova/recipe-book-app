package com.example.recipe_book.activities

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.recipe_book.R
import java.io.File

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var recipeImage: ImageView
    private lateinit var recipeTitle: TextView
    private lateinit var recipeCategory: TextView
    private lateinit var recipeTime: TextView
    private lateinit var recipeDescription: TextView
    private lateinit var ingredientsList: LinearLayout
    private lateinit var stepsList: LinearLayout
    private lateinit var btnStartCooking: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_detail)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        initViews()
        displayRecipeDetails()
        setupClickListeners()
    }

    private fun initViews() {
        recipeImage = findViewById(R.id.recipeImage)
        recipeTitle = findViewById(R.id.recipeTitle)
        recipeCategory = findViewById(R.id.recipeCategory)
        recipeTime = findViewById(R.id.recipeTime)
        recipeDescription = findViewById(R.id.recipeDescription)
        ingredientsList = findViewById(R.id.ingredientsList)
        stepsList = findViewById(R.id.stepsList)
        btnStartCooking = findViewById(R.id.btnStartCooking)
    }

    private fun displayRecipeDetails() {
        val title = intent.getStringExtra("recipe_title") ?: "Название рецепта"
        val category = intent.getStringExtra("recipe_category") ?: "Категория"
        val time = intent.getStringExtra("recipe_time") ?: "0"
        val description = intent.getStringExtra("recipe_description") ?: "Описание"
        val ingredients = intent.getStringArrayListExtra("recipe_ingredients") ?: ArrayList()
        val steps = intent.getStringArrayListExtra("recipe_steps") ?: ArrayList()
        val imageUriString = intent.getStringExtra("recipe_image_uri")

        recipeTitle.text = title
        recipeCategory.text = category
        recipeTime.text = "$time мин"
        recipeDescription.text = description
        supportActionBar?.title = title

        loadRecipeImage(imageUriString)
        ingredientsList.removeAllViews()
        ingredients.forEach { ingredient ->
            val textView = TextView(this).apply {
                text = "• $ingredient"
                textSize = 16f
                setPadding(0, 8, 0, 8)
            }
            ingredientsList.addView(textView)
        }

        stepsList.removeAllViews()
        steps.forEachIndexed { index, step ->
            val textView = TextView(this).apply {
                text = "${index + 1}. $step"
                textSize = 16f
                setPadding(0, 8, 0, 8)
            }
            stepsList.addView(textView)
        }
    }

    private fun loadRecipeImage(imageUriString: String?) {
        if (!imageUriString.isNullOrEmpty()) {
            try {
                Log.d("RecipeDetail", "Загружаем фото: $imageUriString")

                if (imageUriString.startsWith("/data/")) {
                    val file = File(imageUriString)
                    if (file.exists()) {
                        recipeImage.setImageURI(Uri.fromFile(file))
                        Log.d("RecipeDetail", "Фото загружено из файла: ${file.absolutePath}")
                    } else {
                        recipeImage.setImageResource(R.drawable.ic_add_photo)
                        Log.e("RecipeDetail", "Файл не существует: $imageUriString")
                    }
                } else {
                    val imageUri = Uri.parse(imageUriString)
                    recipeImage.setImageURI(imageUri)
                    Log.d("RecipeDetail", "Фото загружено из URI: $imageUriString")
                }
            } catch (e: Exception) {
                Log.e("RecipeDetail", "Ошибка загрузки фото: ${e.message}")
                recipeImage.setImageResource(R.drawable.ic_add_photo)
            }
        } else {
            recipeImage.setImageResource(R.drawable.ic_add_photo)
            Log.d("RecipeDetail", "URI фото пустой, используем стандартную иконку")
        }
    }

    private fun setupClickListeners() {
        btnStartCooking.setOnClickListener {
            Toast.makeText(this, "Приятного аппетита!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}