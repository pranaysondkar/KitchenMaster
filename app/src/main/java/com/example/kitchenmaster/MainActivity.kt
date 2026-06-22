package com.example.kitchenmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kitchenmaster.ui.screens.*
import com.example.kitchenmaster.ui.theme.KitchenMasterTheme
import com.example.kitchenmaster.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase listeners and Auth
        viewModel.initialize()

        setContent {
            KitchenMasterTheme {
                MainLayout(viewModel)
            }
        }
    }
}

@Composable
fun MainLayout(viewModel: MainViewModel) {
    var currentTab by remember { mutableStateOf("Stock") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == "Stock",
                    onClick = { currentTab = "Stock" },
                    icon = { Icon(Icons.Default.Kitchen, contentDescription = "Inventory") },
                    label = { Text("Stock", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = currentTab == "Shopping",
                    onClick = { currentTab = "Shopping" },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Supplies") },
                    label = { Text("Supplies", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = currentTab == "Recipes",
                    onClick = { currentTab = "Recipes" },
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = "Chef Studio") },
                    label = { Text("Recipes", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = currentTab == "MealPlan",
                    onClick = { currentTab = "MealPlan" },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Meal Strategist") },
                    label = { Text("Meals", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = currentTab == "Profile",
                    onClick = { currentTab = "Profile" },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Studio Settings") },
                    label = { Text("Settings", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "Stock" -> StockScreen(viewModel)
                "Shopping" -> ShoppingScreen(viewModel)
                "Recipes" -> RecipesScreen(viewModel)
                "MealPlan" -> MealPlanScreen(viewModel)
                "Profile" -> ProfileScreen(viewModel)
            }
        }
    }
}
