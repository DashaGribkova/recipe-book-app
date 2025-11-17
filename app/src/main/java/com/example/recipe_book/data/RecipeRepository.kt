package com.example.recipe_book.data

import com.example.recipe_book.models.Recipe

object RecipeRepository {
    private val recipes = mutableListOf<Recipe>()

    init {
        addSampleRecipes()
    }

    fun getAllRecipes(): List<Recipe> {
        return recipes.toList()
    }

    fun addRecipe(recipe: Recipe) {
        recipes.add(recipe)
    }

    fun getRecipesByCategory(category: String): List<Recipe> {
        return if (category == "Все") {
            getAllRecipes()
        } else {
            recipes.filter { it.category == category }
        }
    }

    fun searchRecipes(query: String): List<Recipe> {
        return recipes.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true) ||
                    it.ingredients.any { ingredient -> ingredient.contains(query, ignoreCase = true) }
        }
    }

    fun getRecipeById(id: Long): Recipe? {
        return recipes.find { it.id == id }
    }

    private fun addSampleRecipes() {
        recipes.addAll(
            listOf(
                Recipe(
                    title = "Салат Цезарь",
                    description = "Классический салат цезарь с курицей",
                    category = "Салаты",
                    cookingTime = "30",
                    ingredients = listOf("Салат Романо, 1 качан", "Куриное филе, 1 шт", "Хлеб, 3 ломтика", "Пармезан, 50 г", "Соус, 2 ч.л."),
                    steps = listOf("Порезать хлеб кубиками и запечь их", "Обжарить куриное филе", "Смешать всё: романо+соус+курица+гренки+пармезан"),
                    imageUri = null
                ),
                Recipe(
                    title = "Суп Том Ям",
                    description = "Кисло-острый суп с пряным ароматом",
                    category = "Супы",
                    cookingTime = "45",
                    ingredients = listOf("Куриный бульон, 500 мл", "Креветки, 200 г", "Шампиньоны, 150 г", "Лемонграсс, 2 стебля", "Имбирь", "Лайм, 1 шт", "Перец чили, 1 шт"),
                    steps = listOf("В кипящий бульон добавить лемонграсс, имбирь, чили и варить 5 мин", "добавить шампиньоны, варить 3 мин", "добавить креветки и варить до готовности", "снять с огня, добавить сок лайма и суп готов"),
                    imageUri = null
                ),
                Recipe(
                    title = "Шоколадный торт",
                    description = "Нежный шоколадный торт без выпечки",
                    category = "Десерты",
                    cookingTime = "50",
                    ingredients = listOf("Печенье, 300 г", "Шоколад, 150 г", "Сливочное масло, 100 г", "Сливки 33%, 150 мл", "Творожный сыр, 400 г", "Сахарная пудра, 100 г"),
                    steps = listOf("Измельчить печенье и смешать с растопленным маслом, положить все в форму ", "Взбить сыр с сахарной пудрой", "Щоколад растопить со сливками и смешать с кремом", "Выложить на основу и охладить в холодильнике на 5-6 часов"),
                    imageUri = null
                )
            )
        )
    }
}