package com.example.kitchenmaster.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kitchenmaster.model.MealPlan
import com.example.kitchenmaster.ui.theme.*
import com.example.kitchenmaster.viewmodel.MainViewModel

@Composable
fun MealPlanScreen(viewModel: MainViewModel) {
    val mealPlans by viewModel.mealPlans.collectAsState()
    val isGenerating by viewModel.isGeneratingMealPlan.collectAsState()
    val isAnalyzing by viewModel.isAnalyzingMeal.collectAsState()
    val selectedAnalysis by viewModel.selectedAnalysis.collectAsState()

    var showAnalysisDialog by remember { mutableStateOf(false) }
    var selectedMealName by remember { mutableStateOf("") }

    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    val sortedMealPlans = mealPlans.sortedBy { plan ->
        daysOfWeek.indexOf(plan.day.lowercase().capitalize())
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
                        text = "Meal Strategist",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = SlateDark
                    )
                    Text(
                        text = "INTELLIGENT WEEKLY PLANNER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateLight,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Strategic Assembly Button
            Button(
                onClick = { viewModel.generateWeeklyMealPlan() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Default.Event, contentDescription = null, tint = PaletteOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "GENERATE STRATEGIST MENU", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mealPlans.isEmpty() && !isGenerating) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(48.dp), tint = SlateLight)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No plan created yet. Trigger strategery.",
                            fontSize = 13.sp,
                            color = SlateLight,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            } else if (isGenerating) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = PaletteRed)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Analyzing inventory & compiling days...",
                            fontSize = 12.sp,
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
                    items(sortedMealPlans) { plan ->
                        MealPlanDayCard(
                            plan = plan,
                            onMealClick = { meal ->
                                selectedMealName = meal
                                viewModel.analyzeMeal(meal)
                                showAnalysisDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Expanded Micro-Nutrition Analysis Dialog
        if (showAnalysisDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAnalysisDialog = false
                    viewModel.clearAnalysis()
                },
                title = {
                    Column {
                        Text(
                            text = "Gastronomic Analytics",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            color = SlateDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedMealName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaletteRed
                        )
                    }
                },
                text = {
                    Box(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                        if (isAnalyzing) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = PaletteGreen)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Analyzing meal dynamics...", fontSize = 11.sp, color = SlateLight, fontStyle = FontStyle.Italic)
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = selectedAnalysis ?: "Analysis unavailable",
                                    fontSize = 13.sp,
                                    color = SlateDark,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showAnalysisDialog = false
                            viewModel.clearAnalysis()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateMedium)
                    ) {
                        Text("Dismiss")
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun MealPlanDayCard(
    plan: MealPlan,
    onMealClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = plan.day.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = SlateLight,
                letterSpacing = 1.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Meals list
            MealAgendaRow(label = "BREAKFAST", meal = plan.breakfast, onClick = { onMealClick(plan.breakfast) })
            Spacer(modifier = Modifier.height(8.dp))
            MealAgendaRow(label = "LUNCH", meal = plan.lunch, onClick = { onMealClick(plan.lunch) })
            Spacer(modifier = Modifier.height(8.dp))
            MealAgendaRow(label = "DINNER", meal = plan.dinner, onClick = { onMealClick(plan.dinner) })
        }
    }
}

@Composable
fun MealAgendaRow(
    label: String,
    meal: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { if (meal.isNotEmpty()) onClick() }
            .background(SlateBackground.copy(alpha = 0.5f))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 7.sp,
                fontWeight = FontWeight.Black,
                color = SlateLight,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = meal.ifEmpty { "Pending strategic requisition" },
                fontSize = 13.sp,
                fontWeight = if (meal.isEmpty()) FontWeight.Normal else FontWeight.Medium,
                fontStyle = if (meal.isEmpty()) FontStyle.Italic else FontStyle.Italic,
                color = if (meal.isEmpty()) SlateLight else SlateDark
            )
        }
        
        if (meal.isNotEmpty()) {
            Icon(
                imageVector = Icons.Default.Analytics,
                contentDescription = "Analysis",
                tint = PaletteGreen,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
