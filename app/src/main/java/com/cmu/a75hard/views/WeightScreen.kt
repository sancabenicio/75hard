package com.cmu.a75hard.views

import com.cmu.a75hard.model.DayDataDao
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.components.BottomNavigationBar
import kotlinx.coroutines.launch

@Composable
fun WeightScreen(navController: NavController, dayDataDao: DayDataDao, dayNumber: Int) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Weight", fontSize = 24.sp)
                Row {
                    IconButton(onClick = { navController.navigate("recipes") }) {
                        Icon(painter = painterResource(id = R.drawable.ic_diet), contentDescription = "Recipes")
                    }
                    IconButton(onClick = { navController.navigate("ranking") }) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Ranking")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Histórico de Peso
            WeightHistoryChart(dayDataDao = dayDataDao, dayNumber = dayNumber)

            Spacer(modifier = Modifier.height(16.dp))

            // Botão Adicionar Dados
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Data")
            }
        }

        // Diálogo de Entrada de Peso
        if (showDialog) {
            WeightInputDialog(dayDataDao = dayDataDao, dayNumber = dayNumber, onDismiss = { showDialog = false })
        }
    }
}


@Composable
fun WeightInputDialog(dayDataDao: DayDataDao, dayNumber: Int, onDismiss: () -> Unit) {
    var weight by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Today's Weight") },
        text = {
            Column {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Enter Weight") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (weight.isNotEmpty()) {
                    val weightValue = weight.toFloatOrNull()
                    if (weightValue != null) {
                        coroutineScope.launch {
                            // Atualizar o peso no banco de dados
                            dayDataDao.updateWeightForDay(dayNumber, weightValue)
                        }
                    }
                }
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Composable
fun WeightHistoryChart(dayDataDao: DayDataDao, dayNumber: Int) {
    val weight = remember { mutableStateOf<Float?>(null) }

    // Recuperar peso do banco de dados
    LaunchedEffect(dayNumber) {
        weight.value = dayDataDao.getWeightForDay(dayNumber)
    }

    Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        Text(
            text = if (weight.value != null) {
                "Weight for Day $dayNumber: ${weight.value} kg"
            } else {
                "No weight data for Day $dayNumber"
            }
        )
    }
}

