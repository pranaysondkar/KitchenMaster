package com.example.kitchenmaster.model

data class Ingredient(
    val id: String = "",
    val name: String = "",
    val amount: String = "",
    val unit: String = "pcs",
    val category: String = "Other",
    val expiryDate: String = ""
)

data class ShoppingItem(
    val id: String = "",
    val name: String = "",
    val amount: String = "",
    val unit: String = "pcs",
    val category: String = "Other",
    val checked: Boolean = false
)

data class RecipeIngredient(
    val name: String = "",
    val amount: String = "",
    val unit: String = ""
)

data class NutritionInfo(
    val calories: Int = 0,
    val protein: String = "",
    val carbs: String = "",
    val fat: String = ""
)

data class GeneratedRecipe(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val prepTime: Int = 0,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val cuisine: String = "",
    val dietary: List<String> = emptyList(),
    val nutrition: NutritionInfo = NutritionInfo()
)

data class MealPlan(
    val id: String = "",
    val day: String = "",
    val breakfast: String = "",
    val lunch: String = "",
    val dinner: String = "",
    val detailedMealInfo: String = ""
)

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val householdSize: Int = 2,
    val dietaryRestrictions: List<String> = emptyList(),
    val cookingSkill: String = "intermediate",
    val kitchenAppliances: List<String> = emptyList()
)
