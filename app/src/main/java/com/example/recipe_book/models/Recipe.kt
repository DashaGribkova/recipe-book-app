package com.example.recipe_book.models

data class Recipe(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String,
    val category: String,
    val cookingTime: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val imageUri: String? = null
)
