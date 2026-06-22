package com.example.kitchenmaster.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchenmaster.model.*
import com.example.kitchenmaster.repository.FirebaseRepository
import com.example.kitchenmaster.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private val geminiService = GeminiService()

    val inventory: StateFlow<List<Ingredient>> = repository.inventory
    val shoppingList: StateFlow<List<ShoppingItem>> = repository.shoppingList
    val favorites: StateFlow<List<GeneratedRecipe>> = repository.favorites
    val mealPlans: StateFlow<List<MealPlan>> = repository.mealPlans
    val userProfile: StateFlow<UserProfile?> = repository.userProfile

    private val _isGeneratingRecipes = MutableStateFlow(false)
    val isGeneratingRecipes: StateFlow<Boolean> = _isGeneratingRecipes

    private val _isGeneratingMealPlan = MutableStateFlow(false)
    val isGeneratingMealPlan: StateFlow<Boolean> = _isGeneratingMealPlan

    private val _generatedRecipes = MutableStateFlow<List<GeneratedRecipe>>(emptyList())
    val generatedRecipes: StateFlow<List<GeneratedRecipe>> = _generatedRecipes

    private val _isCategorizing = MutableStateFlow(false)
    val isCategorizing: StateFlow<Boolean> = _isCategorizing

    private val _selectedAnalysis = MutableStateFlow<String?>(null)
    val selectedAnalysis: StateFlow<String?> = _selectedAnalysis

    private val _isAnalyzingMeal = MutableStateFlow(false)
    val isAnalyzingMeal: StateFlow<Boolean> = _isAnalyzingMeal

    fun initialize() {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    // --- Profile Management ---
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    // --- Inventory Management ---
    fun addIngredient(name: String, amount: String, unit: String, expiryDate: String) {
        viewModelScope.launch {
            _isCategorizing.value = true
            val cat = geminiService.categorizeIngredient(name)
            repository.addIngredient(
                Ingredient(
                    name = name,
                    amount = amount,
                    unit = unit,
                    category = cat,
                    expiryDate = expiryDate
                )
            )
            _isCategorizing.value = false
        }
    }

    fun updateIngredient(item: Ingredient) {
        viewModelScope.launch {
            repository.updateIngredient(item)
        }
    }

    fun deleteIngredient(id: String) {
        viewModelScope.launch {
            repository.deleteIngredient(id)
        }
    }

    // --- Shopping Management ---
    fun addShoppingItem(name: String, amount: String, unit: String) {
        viewModelScope.launch {
            _isCategorizing.value = true
            val cat = geminiService.categorizeIngredient(name)
            repository.addShoppingItem(
                ShoppingItem(
                    name = name,
                    amount = amount,
                    unit = unit,
                    category = cat,
                    checked = false
                )
            )
            _isCategorizing.value = false
        }
    }

    fun toggleShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateShoppingItem(item.copy(checked = !item.checked))
        }
    }

    fun deleteShoppingItem(id: String) {
        viewModelScope.launch {
            repository.deleteShoppingItem(id)
        }
    }

    fun purgeCompletedShoppingItems() {
        viewModelScope.launch {
            shoppingList.value.filter { it.checked }.forEach { item ->
                repository.deleteShoppingItem(item.id)
            }
        }
    }

    // --- Favorites ---
    fun toggleFavorite(recipe: GeneratedRecipe) {
        viewModelScope.launch {
            val isFav = favorites.value.any { it.title == recipe.title }
            if (isFav) {
                favorites.value.find { it.title == recipe.title }?.let {
                    repository.removeFavorite(it.id)
                }
            } else {
                repository.addFavorite(recipe)
            }
        }
    }

    // --- AI Sourcing (Gemini) ---
    fun generateRecipes(selectedIngredients: List<String>) {
        viewModelScope.launch {
            _isGeneratingRecipes.value = true
            val profile = userProfile.value ?: UserProfile()
            val result = geminiService.generateRecipesFromIngredients(selectedIngredients, profile)
            _generatedRecipes.value = result
            _isGeneratingRecipes.value = false
        }
    }

    fun generateWeeklyMealPlan() {
        viewModelScope.launch {
            _isGeneratingMealPlan.value = true
            val inventoryList = inventory.value.map { it.name }
            val profile = userProfile.value ?: UserProfile()
            val result = geminiService.generateMealPlan(inventoryList, profile)
            result.forEach { plan ->
                repository.saveMealPlan(plan)
            }
            _isGeneratingMealPlan.value = false
        }
    }

    fun clearAnalysis() {
        _selectedAnalysis.value = null
    }

    fun analyzeMeal(mealName: String) {
        viewModelScope.launch {
            _isAnalyzingMeal.value = true
            _selectedAnalysis.value = null
            val analysis = geminiService.getMealAnalysis(mealName)
            _selectedAnalysis.value = analysis
            _isAnalyzingMeal.value = false
        }
    }
}
