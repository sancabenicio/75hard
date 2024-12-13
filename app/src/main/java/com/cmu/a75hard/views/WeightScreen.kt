package com.cmu.a75hard.views

import com.cmu.a75hard.model.DayData.DayDataDao
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import kotlinx.coroutines.launch

@Composable
fun WeightScreen(navController: NavController, dayDataDao: DayDataDao, dayNumber: Int) {
    var showDialog by remember { mutableStateOf(false) }

    val weightStr = stringResource(R.string.weight)
    val recipesStr = stringResource(R.string.recipes)
    val rankingStr = stringResource(R.string.ranking)
    val addDataStr = stringResource(R.string.add_data)

    Scaffold { paddingValues ->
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
                Text(text = weightStr, fontSize = 24.sp)
                Row {
                    IconButton(onClick = { navController.navigate("recipeListScreen") }) {
                        Icon(painter = painterResource(id = R.drawable.ic_diet), contentDescription = recipesStr)
                    }
                    IconButton(onClick = { navController.navigate("RankingScreen") }) {
                        Icon(painter = painterResource(id = R.drawable.ic_trophy), contentDescription = rankingStr)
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
                Text(addDataStr)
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

    val todaysWeightStr = stringResource(R.string.todays_weight)
    val enterWeightStr = stringResource(R.string.enter_weight)
    val saveStr = stringResource(R.string.save)
    val cancelStr = stringResource(R.string.cancel)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(todaysWeightStr) },
        text = {
            Column {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text(enterWeightStr) },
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
                            // Atualizar o peso na base de dados
                            dayDataDao.updateWeightForDay(dayNumber, weightValue)
                        }
                    }
                }
                onDismiss()
            }) {
                Text(saveStr)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(cancelStr)
            }
        }
    )
}


@Composable
fun WeightHistoryChart(dayDataDao: DayDataDao, dayNumber: Int) {
    val weight = remember { mutableStateOf<Float?>(null) }

    val weightForDayStr = stringResource(R.string.weight_for_day)
    val noWeightDataForDayStr = stringResource(R.string.no_weight_data_for_day)

    // Recuperar peso do banco de dados
    LaunchedEffect(dayNumber) {
        weight.value = dayDataDao.getWeightForDay(dayNumber)
    }

    Card(modifier = Modifier
        .fillMaxWidth()
        .height(200.dp)) {
        Text(
            text = if (weight.value != null) {
                String.format(weightForDayStr, dayNumber, weight.value)
            } else {
                String.format(noWeightDataForDayStr, dayNumber)
            }
        )
    }
}
