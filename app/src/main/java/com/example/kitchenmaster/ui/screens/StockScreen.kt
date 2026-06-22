package com.example.kitchenmaster.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kitchenmaster.model.Ingredient
import com.example.kitchenmaster.ui.theme.*
import com.example.kitchenmaster.viewmodel.MainViewModel

@Composable
fun StockScreen(viewModel: MainViewModel) {
    val inventory by viewModel.inventory.collectAsState()
    val isCategorizing by viewModel.isCategorizing.collectAsState()
    
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Produce", "Meat", "Seafood", "Dairy", "Bakery", "Pantry", "Snacks", "Beverages", "Household", "Other")

    val filteredInventory = if (selectedCategory == "All") {
        inventory
    } else {
        inventory.filter { it.category == selectedCategory }
    }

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
                        text = "Provisions Stock",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = SlateDark
                    )
                    Text(
                        text = "${inventory.size} ACTIVE INGREDIENTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateLight,
                        letterSpacing = 2.sp
                    )
                }
                
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Ingredient", tint = PaletteRed)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary cards (Bento)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total counts bento card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = PaletteOrange, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${inventory.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "TOTAL SUPPLIES", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = SlateLight)
                    }
                }

                // Expiring soon card (mocking some logics for demonstration)
                val expiringSoonCount = inventory.filter { it.expiryDate.isNotEmpty() }.size
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = PaletteRed, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "$expiringSoonCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "TRACKED EXPIRY", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = SlateLight)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Picker Scroll
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Button(
                        onClick = { selectedCategory = category },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) SlateMedium else Color.White,
                            contentColor = if (isSelected) Color.White else SlateDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(text = category, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isCategorizing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = PaletteRed,
                    trackColor = SlateLight.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Provisions list
            if (filteredInventory.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp), tint = SlateLight)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "No provisions found", fontSize = 14.sp, color = SlateLight, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedCategory == "All") {
                        // Grouped list
                        val grouped = filteredInventory.groupBy { it.category }
                        grouped.forEach { (cat, items) ->
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = SlateLight,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Divider(color = SlateLight.copy(alpha = 0.2f), modifier = Modifier.weight(1f))
                                }
                            }
                            items(items) { item ->
                                IngredientCard(item, onEdit = {  }, onDelete = { viewModel.deleteIngredient(item.id) })
                            }
                        }
                    } else {
                        items(filteredInventory) { item ->
                            IngredientCard(item, onEdit = {  }, onDelete = { viewModel.deleteIngredient(item.id) })
                        }
                    }
                }
            }
        }

        // Add Dialog
        if (showAddDialog) {
            AddIngredientDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, amount, unit, expiry ->
                    viewModel.addIngredient(name, amount, unit, expiry)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun IngredientCard(
    item: Ingredient,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    color = SlateDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(PaletteGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${item.amount} ${item.unit}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = PaletteGreen
                        )
                    }
                    if (item.expiryDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Exp: ${item.expiryDate}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaletteRed
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SlateLight)
            }
        }
    }
}

@Composable
fun AddIngredientDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }
    var expiry by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add Stock Provision", fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ingredient name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = expiry,
                    onValueChange = { expiry = it },
                    label = { Text("Expiry (optional, e.g. YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onAdd(name, amount, unit, expiry) },
                colors = ButtonDefaults.buttonColors(containerColor = SlateMedium)
            ) {
                Text("Add to Stock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateLight)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
