package com.example.recipe_book.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.recipe_book.R
import com.example.recipe_book.data.RecipeRepository
import com.example.recipe_book.models.Recipe
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var ivRecipePhoto: ImageView
    private lateinit var btnAddPhoto: MaterialButton
    private lateinit var btnRemovePhoto: MaterialButton
    private lateinit var etRecipeTitle: TextInputEditText
    private lateinit var autoCompleteCategory: AutoCompleteTextView
    private lateinit var etCookingTime: TextInputEditText
    private lateinit var btnAddIngredient: MaterialButton
    private lateinit var btnAddStep: MaterialButton
    private lateinit var btnSaveRecipe: MaterialButton
    private lateinit var ingredientsContainer: LinearLayout
    private lateinit var stepsContainer: LinearLayout

    private val ingredientsList = mutableListOf<String>()
    private val stepsList = mutableListOf<String>()
    private var recipePhotoUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                recipePhotoUri = uri
                ivRecipePhoto.setImageURI(uri)
                btnRemovePhoto.visibility = View.VISIBLE
                Toast.makeText(this, "Фото добавлено!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        initViews()
        setupCategoryDropdown()
        setupClickListeners()
    }

    private fun initViews() {
        ivRecipePhoto = findViewById(R.id.ivRecipePhoto)
        btnAddPhoto = findViewById(R.id.btnAddPhoto)
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto)
        etRecipeTitle = findViewById(R.id.etRecipeTitle)
        autoCompleteCategory = findViewById(R.id.actvCategory)
        etCookingTime = findViewById(R.id.etCookingTime)
        btnAddIngredient = findViewById(R.id.btnAddIngredient)
        btnAddStep = findViewById(R.id.btnAddStep)
        btnSaveRecipe = findViewById(R.id.btnSaveRecipe)
        ingredientsContainer = findViewById(R.id.ingredientsContainer)
        stepsContainer = findViewById(R.id.stepsContainer)
    }

    private fun setupCategoryDropdown() {
        val categories = arrayOf("Супы", "Салаты", "Основное", "Десерты")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        autoCompleteCategory.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        btnAddPhoto.setOnClickListener {
            showPhotoSourceDialog()
        }

        btnRemovePhoto.setOnClickListener {
            removePhoto()
        }

        ivRecipePhoto.setOnClickListener {
            showPhotoSourceDialog()
        }

        btnAddIngredient.setOnClickListener {
            showAddIngredientDialog()
        }

        btnAddStep.setOnClickListener {
            showAddStepDialog()
        }

        btnSaveRecipe.setOnClickListener {
            saveRecipe()
        }
    }

    private fun showPhotoSourceDialog() {
        val options = arrayOf("Галерея", "Камера")

        AlertDialog.Builder(this)
            .setTitle("Выберите источник фото")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openGallery()
                    1 -> openCamera()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun openCamera() {
        Toast.makeText(this, "Функция камеры будет добавлена позже", Toast.LENGTH_SHORT).show()
        openGallery()
    }

    private fun openGallery() {
        try {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка при открытии галереи", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removePhoto() {
        recipePhotoUri = null
        ivRecipePhoto.setImageResource(R.drawable.ic_add_photo)
        btnRemovePhoto.visibility = View.GONE
        Toast.makeText(this, "Фото удалено", Toast.LENGTH_SHORT).show()
    }

    private fun showAddIngredientDialog() {
        val input = EditText(this)
        input.hint = "Введите ингредиент"

        AlertDialog.Builder(this)
            .setTitle("Добавить ингредиент")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val ingredient = input.text.toString().trim()
                if (ingredient.isNotEmpty()) {
                    addIngredientToUI(ingredient)
                    ingredientsList.add(ingredient)
                } else {
                    Toast.makeText(this, "Введите ингредиент", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showAddStepDialog() {
        val input = EditText(this)
        input.hint = "Опишите шаг приготовления"

        AlertDialog.Builder(this)
            .setTitle("Добавить шаг")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val step = input.text.toString().trim()
                if (step.isNotEmpty()) {
                    addStepToUI(step)
                    stepsList.add(step)
                } else {
                    Toast.makeText(this, "Введите описание шага", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun addIngredientToUI(ingredient: String) {
        val ingredientView = TextView(this)
        ingredientView.text = "• $ingredient"
        ingredientView.textSize = 16f
        ingredientView.setPadding(0, 8, 0, 8)
        ingredientsContainer.addView(ingredientView)
    }

    private fun addStepToUI(step: String) {
        val stepNumber = stepsContainer.childCount + 1
        val stepView = TextView(this)
        stepView.text = "$stepNumber. $step"
        stepView.textSize = 16f
        stepView.setPadding(0, 8, 0, 8)
        stepsContainer.addView(stepView)
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val fileName = "recipe_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)

            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath
        } catch (e: Exception) {
            Log.e("AddRecipeActivity", "Ошибка сохранения фото: ${e.message}")
            null
        }
    }

    private fun saveRecipe() {
        val title = etRecipeTitle.text.toString().trim()
        val category = autoCompleteCategory.text.toString().trim()
        val cookingTime = etCookingTime.text.toString().trim()

        if (title.isEmpty()) {
            etRecipeTitle.error = "Введите название рецепта"
            return
        }
        if (category.isEmpty()) {
            autoCompleteCategory.error = "Выберите категорию"
            return
        }
        if (cookingTime.isEmpty()) {
            etCookingTime.error = "Введите время приготовления"
            return
        }
        if (ingredientsList.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы один ингредиент", Toast.LENGTH_SHORT).show()
            return
        }
        if (stepsList.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы один шаг приготовления", Toast.LENGTH_SHORT).show()
            return
        }

        val savedImagePath = recipePhotoUri?.let { saveImageToInternalStorage(it) }
        Log.d("AddRecipeActivity", "Сохраненный путь к фото: $savedImagePath")

        val newRecipe = Recipe(
            title = title,
            description = "Вкусный рецепт $title",
            category = category,
            cookingTime = cookingTime,
            ingredients = ingredientsList,
            steps = stepsList,
            imageUri = savedImagePath
        )

        RecipeRepository.addRecipe(newRecipe)

        Toast.makeText(this, "Рецепт \"$title\" сохранен!${if (savedImagePath != null) " С фото!" else ""}", Toast.LENGTH_LONG).show()
        finish()
    }
}