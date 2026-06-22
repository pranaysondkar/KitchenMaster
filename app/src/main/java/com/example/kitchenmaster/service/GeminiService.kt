package com.example.kitchenmaster.service

import android.util.Log
import com.example.kitchenmaster.BuildConfig
import com.example.kitchenmaster.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
        
    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun getApiKey(): String {
        val key = BuildConfig.GEMINI_API_KEY
        return if (key.isEmpty() || key == "MY_GEMINI_API_KEY") {
            // Revert to fallback or public key if needed, or get from environment
            System.getenv("GEMINI_API_KEY") ?: ""
        } else {
            key
        }
    }

    private suspend fun queryGeminiRaw(prompt: String, model: String = "gemini-3.1-flash-lite-preview"): String? {
        val apiKey = getApiKey()
        if (apiKey.isEmpty()) {
            Log.e("GeminiService", "No Gemini API key available")
            return null
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        
        val requestBodyMap = mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf("text" to prompt)
                    )
                )
            ),
            "generationConfig" to mapOf(
                "responseMimeType" to "application/json"
            )
        )
        
        val requestBodyJson = gson.toJson(requestBodyMap)
        val body = requestBodyJson.toRequestBody(jsonMediaType)
        
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()
            
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("GeminiService", "API request failed: Code ${response.code}\nBody: ${response.body?.string()}")
                    return null
                }
                val responseBodyStr = response.body?.string() ?: return null
                
                // Parse the response format of Gemini API
                // Root response has candidates -> content -> parts -> text
                @Suppress("UNCHECKED_CAST")
                val responseMap = gson.fromJson(responseBodyStr, Map::class.java) as? Map<String, Any>
                val candidates = responseMap?.get("candidates") as? List<*>
                val firstCandidate = candidates?.firstOrNull() as? Map<String, Any>
                val content = firstCandidate?.get("content") as? Map<String, Any>
                val parts = content?.get("parts") as? List<*>
                val firstPart = parts?.firstOrNull() as? Map<String, Any>
                firstPart?.get("text") as? String
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Error calling Gemini API", e)
            null
        }
    }

    suspend fun categorizeIngredient(name: String): String {
        val prompt = """
            You are a grocery store classification expert. Categorize the ingredient "$name" into exactly one of these classes:
            Produce, Meat, Seafood, Dairy, Bakery, Pantry, Snacks, Beverages, Household, Other.
            
            Return a JSON object conforming exactly to this structure:
            {"category": "CategoryName"}
        """.trimIndent()
        
        val rawResponse = queryGeminiRaw(prompt) ?: return "Other"
        return try {
            @Suppress("UNCHECKED_CAST")
            val resMap = gson.fromJson(rawResponse, Map::class.java) as? Map<String, Any>
            resMap?.get("category")?.toString() ?: "Other"
        } catch (e: Exception) {
            "Other"
        }
    }

    suspend fun generateRecipesFromIngredients(
        ingredients: List<String>,
        profile: UserProfile
    ): List<GeneratedRecipe> {
        val prompt = """
            You are an expert executive chef. Based on the available ingredients listed below, synthesize 3 unique, high-quality, professional-grade recipes that I can make.
            
            Ingredients: ${ingredients.joinToString(", ")}
            
            Household Size: ${profile.householdSize} people.
            Dietary restrictions: ${profile.dietaryRestrictions.joinToString(", ")}
            Cooking skill level: ${profile.cookingSkill}
            Available appliances: ${profile.kitchenAppliances.joinToString(", ")}

            Return a valid JSON array containing exactly 3 recipe objects, conforming to this exact schema:
            [
              {
                "id": "item_1",
                "title": "Gourmet Seared Salmon",
                "description": "Short description of the dish...",
                "prepTime": 25,
                "cuisine": "French",
                "dietary": ["Gluten-Free", "High-Protein"],
                "ingredients": [
                  {
                    "name": "Salmon fillet",
                    "amount": "2",
                    "unit": "fillets"
                  }
                ],
                "instructions": [
                  "1. Sear salmon skin-side down...",
                  "2. Rest for 5 mins..."
                ],
                "nutrition": {
                  "calories": 420,
                  "protein": "34g",
                  "carbs": "5g",
                  "fat": "26g"
                }
              }
            ]
        """.trimIndent()

        val rawResponse = queryGeminiRaw(prompt) ?: return emptyList()
        return try {
            val listType = object : TypeToken<List<GeneratedRecipe>>() {}.type
            gson.fromJson(rawResponse, listType) ?: emptyList()
        } catch (e: Exception) {
            Log.e("GeminiService", "Failed to parse generated recipes JSON", e)
            emptyList()
        }
    }

    suspend fun generateMealPlan(
        inventory: List<String>,
        profile: UserProfile
    ): List<MealPlan> {
        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val prompt = """
            Act as an elite culinary architect and nutritionist. Design a highly strategic weekly meal plan.
            Inventory list: ${inventory.joinToString(", ")}
            Household Size: ${profile.householdSize} people
            Dietary preferences: ${profile.dietaryRestrictions.joinToString(", ")}
            
            For each of the 7 days of the week, specify a breakfast, lunch, and dinner recommendation. Keep recommendations elegant and brief.
            
            Return a JSON array of exactly 7 elements conforming exactly to this structure:
            [
              {
                "day": "Monday",
                "breakfast": "Avocado toast with soft-boiled cage-free egg",
                "lunch": "Mediterranean grain bowl with roasted chickpeas",
                "dinner": "Seared wild salmon over herb quinoa"
              }
            ]
        """.trimIndent()

        val rawResponse = queryGeminiRaw(prompt) ?: return emptyList()
        return try {
            val listType = object : TypeToken<List<MealPlan>>() {}.type
            gson.fromJson(rawResponse, listType) ?: emptyList()
        } catch (e: Exception) {
            Log.e("GeminiService", "Failed to parse meal plan JSON", e)
            emptyList()
        }
    }

    suspend fun getMealAnalysis(mealName: String): String {
        val prompt = """
            You are a Michelin-star chef and clinical nutritionist. Provide an advanced gastronomic and nutritional breakdown of the following dish: "$mealName".
            Discuss flavor pairings, culinary techniques, and specific macro/micro-nutrient benefits. Keep it highly detailed, professional, and beautifully rendered using standard markdown list points.
        """.trimIndent()
        
        // Return raw text directly (wrapped in raw text JSON key or parsed manually)
        val response = queryGeminiRaw(prompt, model = "gemini-3.1-flash-lite-preview") ?: "No analysis available"
        return try {
            val rawRes = gson.fromJson(response, Map::class.java)
            rawRes["text"]?.toString() ?: response
        } catch (e: Exception) {
            response
        }
    }
}
