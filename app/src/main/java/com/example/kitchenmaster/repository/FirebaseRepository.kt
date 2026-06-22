package com.example.kitchenmaster.repository

import com.example.kitchenmaster.model.*
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class FirebaseRepository {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy {
        // Initialize Firestore with the exact user database ID
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), "ai-studio-b5a79ad1-4a71-4f92-a496-7ca5835f204a")
    }

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _inventory = MutableStateFlow<List<Ingredient>>(emptyList())
    val inventory: StateFlow<List<Ingredient>> = _inventory

    private val _shoppingList = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val shoppingList: StateFlow<List<ShoppingItem>> = _shoppingList

    private val _favorites = MutableStateFlow<List<GeneratedRecipe>>(emptyList())
    val favorites: StateFlow<List<GeneratedRecipe>> = _favorites

    private val _mealPlans = MutableStateFlow<List<MealPlan>>(emptyList())
    val mealPlans: StateFlow<List<MealPlan>> = _mealPlans

    suspend fun initialize() {
        // Sign in anonymously if no current user exists to support frictionless onboarding
        if (auth.currentUser == null) {
            try {
                auth.signInAnonymously().await()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        val uid = auth.currentUser?.uid ?: "local_sandbox_user"
        setupListeners(uid)
    }

    fun getCurrentUid(): String {
        return auth.currentUser?.uid ?: "local_sandbox_user"
    }

    private fun setupListeners(uid: String) {
        // Listen to User Profile
        db.collection("users").document(uid).addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            if (snapshot != null && snapshot.exists()) {
                val profile = UserProfile(
                    uid = uid,
                    email = snapshot.getString("email") ?: "",
                    householdSize = (snapshot.getLong("householdSize") ?: 2L).toInt(),
                    dietaryRestrictions = (snapshot.get("dietaryRestrictions") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    cookingSkill = snapshot.getString("cookingSkill") ?: "intermediate",
                    kitchenAppliances = (snapshot.get("kitchenAppliances") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                )
                _userProfile.value = profile
            } else {
                // Set default profile if not exists
                val defaultProfile = UserProfile(uid = uid)
                _userProfile.value = defaultProfile
                saveUserProfile(defaultProfile)
            }
        }

        // Listen to Inventory
        db.collection("users").document(uid).collection("inventory")
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                val items = snapshots?.mapNotNull { doc ->
                    Ingredient(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        amount = doc.get("amount")?.toString() ?: "",
                        unit = doc.getString("unit") ?: "pcs",
                        category = doc.getString("category") ?: "Other",
                        expiryDate = doc.getString("expiryDate") ?: ""
                    )
                } ?: emptyList()
                _inventory.value = items
            }

        // Listen to ShoppingList
        db.collection("users").document(uid).collection("shoppingList")
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                val items = snapshots?.mapNotNull { doc ->
                    ShoppingItem(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        amount = doc.get("amount")?.toString() ?: "",
                        unit = doc.getString("unit") ?: "pcs",
                        category = doc.getString("category") ?: "Other",
                        checked = doc.getBoolean("checked") ?: false
                    )
                } ?: emptyList()
                _shoppingList.value = items
            }

        // Listen to Favorites
        db.collection("users").document(uid).collection("favorites")
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                val items = snapshots?.mapNotNull { doc ->
                    parseRecipe(doc)
                } ?: emptyList()
                _favorites.value = items
            }

        // Listen to Meal plans
        db.collection("users").document(uid).collection("mealPlans")
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                val items = snapshots?.mapNotNull { doc ->
                    MealPlan(
                        id = doc.id,
                        day = doc.getString("day") ?: doc.id,
                        breakfast = doc.getString("breakfast") ?: "",
                        lunch = doc.getString("lunch") ?: "",
                        dinner = doc.getString("dinner") ?: "",
                        detailedMealInfo = doc.getString("detailedMealInfo") ?: ""
                    )
                } ?: emptyList()
                _mealPlans.value = items
            }
    }

    private fun parseRecipe(doc: DocumentSnapshot): GeneratedRecipe {
        val ingredientsRaw = doc.get("ingredients") as? List<*>
        val ingredients = ingredientsRaw?.mapNotNull { raw ->
            val map = raw as? Map<*, *> ?: return@mapNotNull null
            RecipeIngredient(
                name = map["name"]?.toString() ?: "",
                amount = map["amount"]?.toString() ?: "",
                unit = map["unit"]?.toString() ?: ""
            )
        } ?: emptyList()

        val instructions = (doc.get("instructions") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val dietary = (doc.get("dietary") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

        val nutritionRaw = doc.get("nutrition") as? Map<*, *>
        val nutrition = NutritionInfo(
            calories = (nutritionRaw?.get("calories") as? Long ?: 0L).toInt(),
            protein = nutritionRaw?.get("protein")?.toString() ?: "",
            carbs = nutritionRaw?.get("carbs")?.toString() ?: "",
            fat = nutritionRaw?.get("fat")?.toString() ?: ""
        )

        return GeneratedRecipe(
            id = doc.id,
            title = doc.getString("title") ?: "",
            description = doc.getString("description") ?: "",
            prepTime = (doc.getLong("prepTime") ?: 0L).toInt(),
            ingredients = ingredients,
            instructions = instructions,
            cuisine = doc.getString("cuisine") ?: "",
            dietary = dietary,
            nutrition = nutrition
        )
    }

    fun saveUserProfile(profile: UserProfile) {
        val uid = getCurrentUid()
        val data = mapOf(
            "email" to profile.email,
            "householdSize" to profile.householdSize,
            "dietaryRestrictions" to profile.dietaryRestrictions,
            "cookingSkill" to profile.cookingSkill,
            "kitchenAppliances" to profile.kitchenAppliances
        )
        db.collection("users").document(uid).set(data)
    }

    fun addIngredient(item: Ingredient) {
        val uid = getCurrentUid()
        val data = mapOf(
            "name" to item.name,
            "amount" to item.amount,
            "unit" to item.unit,
            "category" to item.category,
            "expiryDate" to item.expiryDate
        )
        db.collection("users").document(uid).collection("inventory").add(data)
    }

    fun updateIngredient(item: Ingredient) {
        val uid = getCurrentUid()
        val data = mapOf(
            "name" to item.name,
            "amount" to item.amount,
            "unit" to item.unit,
            "category" to item.category,
            "expiryDate" to item.expiryDate
        )
        db.collection("users").document(uid).collection("inventory").document(item.id).set(data)
    }

    fun deleteIngredient(id: String) {
        val uid = getCurrentUid()
        db.collection("users").document(uid).collection("inventory").document(id).delete()
    }

    fun addShoppingItem(item: ShoppingItem) {
        val uid = getCurrentUid()
        val data = mapOf(
            "name" to item.name,
            "amount" to item.amount,
            "unit" to item.unit,
            "category" to item.category,
            "checked" to item.checked
        )
        db.collection("users").document(uid).collection("shoppingList").add(data)
    }

    fun updateShoppingItem(item: ShoppingItem) {
        val uid = getCurrentUid()
        val data = mapOf(
            "name" to item.name,
            "amount" to item.amount,
            "unit" to item.unit,
            "category" to item.category,
            "checked" to item.checked
        )
        db.collection("users").document(uid).collection("shoppingList").document(item.id).set(data)
    }

    fun deleteShoppingItem(id: String) {
        val uid = getCurrentUid()
        db.collection("users").document(uid).collection("shoppingList").document(id).delete()
    }

    fun addFavorite(recipe: GeneratedRecipe) {
        val uid = getCurrentUid()
        val data = mapOf(
            "title" to recipe.title,
            "description" to recipe.description,
            "prepTime" to recipe.prepTime,
            "cuisine" to recipe.cuisine,
            "instructions" to recipe.instructions,
            "dietary" to recipe.dietary,
            "ingredients" to recipe.ingredients.map {
                mapOf("name" to it.name, "amount" to it.amount, "unit" to it.unit)
            },
            "nutrition" to mapOf(
                "calories" to recipe.nutrition.calories,
                "protein" to recipe.nutrition.protein,
                "carbs" to recipe.nutrition.carbs,
                "fat" to recipe.nutrition.fat
            )
        )
        db.collection("users").document(uid).collection("favorites").document(recipe.id.ifEmpty { UUID.randomUUID().toString() }).set(data)
    }

    fun removeFavorite(id: String) {
        val uid = getCurrentUid()
        db.collection("users").document(uid).collection("favorites").document(id).delete()
    }

    fun saveMealPlan(plan: MealPlan) {
        val uid = getCurrentUid()
        val data = mapOf(
            "day" to plan.day,
            "breakfast" to plan.breakfast,
            "lunch" to plan.lunch,
            "dinner" to plan.dinner,
            "detailedMealInfo" to plan.detailedMealInfo
        )
        // Store using day name as document ID to ensure unique entry per day
        db.collection("users").document(uid).collection("mealPlans").document(plan.day.lowercase()).set(data)
    }
}
