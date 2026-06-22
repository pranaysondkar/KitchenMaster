package com.example.kitchenmaster.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.kitchenmaster.model.ShoppingItem
import com.example.kitchenmaster.ui.theme.*
import com.example.kitchenmaster.viewmodel.MainViewModel

@Composable
fun ShoppingScreen(viewModel: MainViewModel) {
    val shoppingList by viewModel.shoppingList.collectAsState()
    val isCategorizing by viewModel.isCategorizing.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }

    val pendingList = shoppingList.filter { !it.checked }
    val completedList = shoppingList.filter { it.checked }

    val marketCategories = listOf("Produce", "Meat", "Seafood", "Bakery")
    val pantryCategories = listOf("Pantry", "Snacks", "Beverages", "Other")

    val marketCount = pendingList.filter { it.category in marketCategories }.size
    val pantryCount = pendingList.filter { it.category in pantryCategories }.size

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
                        text = "Supply Line",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = SlateDark
                    )
                    Text(
                        text = "${pendingList.size} PROVISIONS REQUIRED",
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
                    Icon(Icons.Default.Add, contentDescription = "Add Requisition", tint = PaletteRed)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary Bento Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Market
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = PaletteOrange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "$marketCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "MARKET", fontSize = 8.sp, fontWeight = FontWeight.Black, color = SlateLight)
                    }
                }

                // Pantry
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = PaletteRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "$pantryCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "PANTRY", fontSize = 8.sp, fontWeight = FontWeight.Black, color = SlateLight)
                    }
                }

                // Completed
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaletteGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${completedList.size}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "ACQUIRED", fontSize = 8.sp, fontWeight = FontWeight.Black, color = SlateLight)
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
            if (shoppingList.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = PaletteGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Supply line clear!", fontSize = 14.sp, color = SlateLight, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Required Section
                    if (pendingList.isNotEmpty()) {
                        item {
                            Text(
                                text = "REQUIRED PROVISIONS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateLight,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(pendingList) { item ->
                            ShoppingCard(item, onToggle = { viewModel.toggleShoppingItem(item) }, onDelete = { viewModel.deleteShoppingItem(item.id) })
                        }
                    }

                    // Acquired Section
                    if (completedList.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ACQUIRED PROVISIONS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PaletteGreen,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "PURGE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PaletteRed,
                                    modifier = Modifier.clickable { viewModel.purgeCompletedShoppingItems() }
                                )
                            }
                        }
                        items(completedList) { item ->
                            ShoppingCard(item, onToggle = { viewModel.toggleShoppingItem(item) }, onDelete = { viewModel.deleteShoppingItem(item.id) })
                        }
                    }
                }
            }
        }

        // Add Dialog
        if (showAddDialog) {
            AddShoppingDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, amount, unit ->
                    viewModel.addShoppingItem(name, amount, unit)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun ShoppingCard(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // custom checkbox look
                Icon(
                    imageVector = if (item.checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (item.checked) PaletteGreen else SlateLight,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = item.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic,
                        color = if (item.checked) SlateLight else SlateDark,
                        textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                if (item.checked) SlateLight.copy(alpha = 0.1f) else PaletteGreen.copy(alpha = 0.1f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${item.amount} ${item.unit} • ${item.category}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (item.checked) SlateLight else PaletteGreen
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
fun AddShoppingDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Supply Requisition", fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Provision Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Desired Amount") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Metric") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onAdd(name, amount, unit) },
                colors = ButtonDefaults.buttonColors(containerColor = SlateMedium)
            ) {
                Text("Add Requisition")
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
