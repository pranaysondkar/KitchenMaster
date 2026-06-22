package com.example.kitchenmaster.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kitchenmaster.model.GeneratedRecipe
import com.example.kitchenmaster.ui.theme.*
import com.example.kitchenmaster.viewmodel.MainViewModel

@Composable
fun RecipesScreen(viewModel: MainViewModel) {
    val inventory by viewModel.inventory.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val generatedRecipes by viewModel.generatedRecipes.collectAsState()
    val isGenerating by viewModel.isGeneratingRecipes.collectAsState()

    var showSynthSubmenu by remember { mutableStateOf(false) }
    val selectedIngredients = remember { mutableStateListOf<String>() }
    var expandedRecipe by remember { mutableStateOf<GeneratedRecipe?>(null) }
    var selectedRecipeTab by remember { mutableStateOf("Synthesis") } // Synthesis vs Favorites

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Chef Studio",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = SlateDark
                    )
                    Text(
                        text = "INTELLIGENT RECIPE GENERATOR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateLight,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub Navigation: Synthesis vs Favorites
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateLight.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                listOf("Synthesis", "Favorites").forEach { tab ->
                    val isSelected = selectedRecipeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color.White else Color.Transparent)
                            .clickable { selectedRecipeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSelected) SlateDark else SlateLight,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedRecipeTab == "Synthesis") {
                // Synthesis Flow
                if (!showSynthSubmenu) {
                    // Sourcing Selector Button
                    Button(
                        onClick = { showSynthSubmenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateMedium),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = PaletteOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "SELECT SOURCING INGREDIENTS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Checkbox Sourcing List
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "CHECK INGREDIENTS TO INTEGRATE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateLight,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            if (inventory.isEmpty()) {
                                Text("No inventory to source from. Add stock first.", fontSize = 11.sp, color = SlateLight, fontStyle = FontStyle.Italic)
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(inventory) { item ->
                                        val isChecked = selectedIngredients.contains(item.name)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (isChecked) selectedIngredients.remove(item.name)
                                                    else selectedIngredients.add(item.name)
                                                }
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = {
                                                    if (isChecked) selectedIngredients.remove(item.name)
                                                    else selectedIngredients.add(item.name)
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = PaletteGreen)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = item.name, fontSize = 14.sp, color = SlateDark)
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.generateRecipes(selectedIngredients.toList())
                                        showSynthSubmenu = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("SYNTHESIZE MENUS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { showSynthSubmenu = false },
                                    modifier = Modifier.weight(0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("CLOSE", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isGenerating) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = PaletteRed)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Assembling gourmet options...", fontSize = 12.sp, color = SlateLight, fontStyle = FontStyle.Italic)
                        }
                    }
                } else {
                    if (generatedRecipes.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(48.dp), tint = SlateLight)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ready to create. Pick sourcing items.",
                                    fontSize = 13.sp,
                                    color = SlateLight,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(generatedRecipes) { recipe ->
                                val isFav = favorites.any { it.title == recipe.title }
                                RecipeCard(
                                    recipe = recipe,
                                    isFavorite = isFav,
                                    onFavoriteClick = { viewModel.toggleFavorite(recipe) },
                                    onCardClick = { expandedRecipe = recipe }
                                )
                            }
                        }
                    }
                }
            } else {
                // Favorites Tab
                if (favorites.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(48.dp), tint = SlateLight)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No favorite recipes bookmarked yet", fontSize = 13.sp, color = SlateLight)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(favorites) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                isFavorite = true,
                                onFavoriteClick = { viewModel.toggleFavorite(recipe) },
                                onCardClick = { expandedRecipe = recipe }
                            )
                        }
                    }
                }
            }
        }

        // Expanded Recipe Detail Dialog
        if (expandedRecipe != null) {
            RecipeDetailDialog(
                recipe = expandedRecipe!!,
                onDismiss = { expandedRecipe = null }
            )
        }
    }
}

@Composable
fun RecipeCard(
    recipe: GeneratedRecipe,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(PaletteRed.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = recipe.cuisine.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = PaletteRed
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${recipe.prepTime} MINS",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = SlateLight
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = recipe.title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = SlateDark
                    )
                }

                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) PaletteRed else SlateLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recipe.description,
                fontSize = 12.sp,
                color = SlateLight,
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nutrition indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NutritionItem(name = "CALORIES", value = "${recipe.nutrition.calories} kcal")
                NutritionItem(name = "PROTEIN", value = recipe.nutrition.protein)
                NutritionItem(name = "CARBS", value = recipe.nutrition.carbs)
                NutritionItem(name = "FAT", value = recipe.nutrition.fat)
            }
        }
    }
}

@Composable
fun NutritionItem(name: String, value: String) {
    Column {
        Text(text = name, fontSize = 7.sp, fontWeight = FontWeight.Black, color = SlateLight, letterSpacing = 1.sp)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
    }
}

@Composable
fun RecipeDetailDialog(
    recipe: GeneratedRecipe,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = recipe.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = SlateDark
                )
                Text(
                    text = "${recipe.cuisine} • ${recipe.prepTime} Mins",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = SlateLight,
                    letterSpacing = 1.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Ingredients Section
                Column {
                    Text(
                        text = "INGREDIENTS REQUISITION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = PaletteRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    recipe.ingredients.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = item.name, fontSize = 13.sp, color = SlateDark)
                            Text(
                                text = "${item.amount} ${item.unit}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateDark
                            )
                        }
                    }
                }

                Divider(color = SlateLight.copy(alpha = 0.15f))

                // Steps Section
                Column {
                    Text(
                        text = "CULINARY PROTOCOL STEPS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = PaletteRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    recipe.instructions.forEachIndexed { idx, step ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = "STEP ${idx + 1}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateLight,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step,
                                fontSize = 13.sp,
                                color = SlateDark,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Dismiss")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
