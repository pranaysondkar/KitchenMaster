package com.example.kitchenmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.kitchenmaster.model.UserProfile
import com.example.kitchenmaster.ui.theme.*
import com.example.kitchenmaster.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()

    var householdSize by remember { mutableStateOf(2) }
    var cookingSkill by remember { mutableStateOf("intermediate") }
    val selectedRestrictions = remember { mutableStateListOf<String>() }

    val allRestrictions = listOf("Gluten-Free", "Vegetarian", "Vegan", "Keto", "High-Protein", "Nut-Free", "Dairy-Free")
    val skillLevels = listOf("beginner", "intermediate", "advanced")

    // Update local state when userProfile loads
    LaunchedEffect(userProfile) {
        userProfile?.let {
            householdSize = it.householdSize
            cookingSkill = it.cookingSkill
            selectedRestrictions.clear()
            selectedRestrictions.addAll(it.dietaryRestrictions)
        }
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
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column {
                Text(
                    text = "Studio Settings",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = SlateDark
                )
                Text(
                    text = "CULINARY PROFILE CONFIGURATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = SlateLight,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Household Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "HOUSEHOLD STRUCTURING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = PaletteRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Total Active Servings", fontSize = 14.sp, color = SlateDark, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (householdSize > 1) householdSize-- }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrement", tint = SlateLight)
                            }
                            Text(text = "$householdSize", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { householdSize++ }) {
                                Icon(Icons.Default.Add, contentDescription = "Increment", tint = SlateLight)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dietary Constraints Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DIETARY PREFERENCES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = PaletteRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allRestrictions.forEach { restriction ->
                            val isChecked = selectedRestrictions.contains(restriction)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isChecked) selectedRestrictions.remove(restriction)
                                        else selectedRestrictions.add(restriction)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = restriction, fontSize = 14.sp, color = SlateDark)
                                Switch(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        if (isChecked) selectedRestrictions.remove(restriction)
                                        else selectedRestrictions.add(restriction)
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PaletteGreen, checkedTrackColor = PaletteGreen.copy(alpha = 0.5f))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cooking Skill Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CHEF COMPETENCY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = PaletteRed,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skillLevels.forEach { skill ->
                            val isSelected = cookingSkill == skill
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) SlateMedium else SlateBackground)
                                    .clickable { cookingSkill = skill }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = skill.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else SlateLight
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Commit Settings Button
            Button(
                onClick = {
                    val updated = UserProfile(
                        uid = userProfile?.uid ?: "",
                        email = userProfile?.email ?: "",
                        householdSize = householdSize,
                        dietaryRestrictions = selectedRestrictions.toList(),
                        cookingSkill = cookingSkill
                    )
                    viewModel.updateProfile(updated)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(text = "COMMIT PROFILE SETTINGS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
