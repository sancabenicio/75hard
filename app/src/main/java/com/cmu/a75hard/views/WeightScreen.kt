package com.cmu.a75hard.views

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.components.ChallengeProgressManager
import com.cmu.a75hard.model.DayData.DayData
import com.cmu.a75hard.model.DayData.DayDataDao
import com.cmu.a75hard.model.user.UserDao
import com.cmu.a75hard.repository.DayDataRepository
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun WeightScreen(
    dayDataDao: DayDataDao,
    userDao: UserDao,
    navController: NavController
) {

    val repository = remember { DayDataRepository(dayDataDao, userDao) }
    val coroutineScope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var reloadChart by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Obter o userId das SharedPreferences
    val sharedPrefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    val userId = sharedPrefs.getInt("userId", -1)

    val challengeProgressManager = remember { ChallengeProgressManager(context) }
    val currentDay = remember { mutableStateOf(challengeProgressManager.currentDay) }

    LaunchedEffect(Unit) {
        if (userId != -1) {
            // Remover a chamada de syncCurrentDayWithDatabase
            // challengeProgressManager.syncCurrentDayWithDatabase(userId, dayDataDao)

            currentDay.value = challengeProgressManager.currentDay
        }
    }


    Scaffold(
        bottomBar = {
            Column {
                AddDataButton { showDialog = true }

            }
        }
    )
    { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Título principal
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weight", fontSize = 24.sp)
                Row {
                    // Botão de Dieta
                    IconButton(onClick = { navController.navigate("recipeListScreen") }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_diet),
                            contentDescription = "Recipes"
                        )
                    }
                    // Botão de Ranking
                    IconButton(onClick = { navController.navigate("RankingScreen") }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trophy),
                            contentDescription = "Ranking"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gráfico de Histórico de Peso
            Text("History", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            WeightHistoryChart(repository, userId, reloadChart)

            Spacer(modifier = Modifier.height(30.dp))

            // Gráfico de Mudança Diária
            Text("Daily Change", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            WeightDailyChangeChart(repository, userId, reloadChart)

            if (showDialog) {
                WeightInputDialog(
                    repository = repository,
                    dayNumber = currentDay.value,
                    onDismiss = {
                        showDialog = false
                        reloadChart = !reloadChart
                    },
                    coroutineScope = coroutineScope
                )
            }
        }
    }
}


@Composable
fun AddDataButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF333333))
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add Data", color = Color.White, fontSize = 16.sp)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.White, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun WeightHistoryChart(repository: DayDataRepository, userId: Int, reload: Boolean) {
    val weights = remember { mutableStateListOf<Entry>() }

    LaunchedEffect(reload) {
        weights.clear()
        if (userId != -1) {
            val weightList = repository.getAllWeightsForUser(userId)
            if (weightList.isNotEmpty()) {
                weights.addAll(weightList.mapIndexed { index, value -> Entry(index.toFloat(), value) })
            }
        }
    }

    if (weights.isNotEmpty()) {
        AndroidView(
            factory = { ctx: Context ->
                LineChart(ctx).apply {
                    val dataSet = LineDataSet(weights, "Weight History").apply {
                        color = android.graphics.Color.DKGRAY
                        valueTextSize = 12f
                        setDrawCircles(true)
                        setDrawValues(false)
                        setDrawFilled(true)
                        mode = LineDataSet.Mode.CUBIC_BEZIER
                        fillColor = android.graphics.Color.LTGRAY
                    }
                    data = LineData(dataSet)
                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                    xAxis.setDrawGridLines(false)
                    axisRight.isEnabled = false
                    legend.isEnabled = false
                    description.isEnabled = false
                    setTouchEnabled(false)
                    invalidate()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
    }
}

@Composable
fun WeightDailyChangeChart(repository: DayDataRepository, userId: Int, reload: Boolean) {
    val changes = remember { mutableStateListOf<BarEntry>() }
    val colors = remember { mutableStateListOf<Int>() }

    LaunchedEffect(reload) {
        changes.clear()
        colors.clear()
        if (userId != -1) {
            val changesList = repository.getDailyWeightChangesForUser(userId)
            if (changesList.isNotEmpty()) {
                changes.addAll(changesList.mapIndexed { index, value -> BarEntry(index.toFloat(), value) })
                colors.addAll(changesList.map { if (it >= 0) android.graphics.Color.GREEN else android.graphics.Color.RED })
            }
        }
    }

    if (changes.isNotEmpty()) {
        AndroidView(
            factory = { ctx: Context ->
                BarChart(ctx).apply {
                    val dataSet = BarDataSet(changes, "Daily Change").apply {
                        valueTextSize = 12f
                        this.colors = colors
                    }
                    data = BarData(dataSet)
                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                    axisRight.isEnabled = false
                    legend.isEnabled = false
                    description.isEnabled = false
                    setTouchEnabled(false)
                    invalidate()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
    } else {
        // Caso não tenha dados suficientes para calcular mudanças
        Text("Not enough data for daily change.", modifier = Modifier.padding(16.dp))
    }
}


@Composable
fun WeightInputDialog(
    repository: DayDataRepository,
    dayNumber: Int,
    onDismiss: () -> Unit,
    coroutineScope: CoroutineScope
) {
    var weight by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    val userId = sharedPrefs.getInt("userId", -1)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter Weight for Day $dayNumber") },
        text = {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Enter weight (kg)") }
            )
        },
        confirmButton = {
            Button(onClick = {
                val weightValue = weight.toFloatOrNull()
                if (weightValue != null && userId != -1) {
                    coroutineScope.launch {
                        val existingDayData = repository.getDayDataForUser(dayNumber, userId)
                        if (existingDayData != null) {
                            repository.updateWeightForDay(dayNumber, weightValue)
                        } else {
                            repository.insertOrUpdateDayData(
                                DayData(dayNumber = dayNumber, userId = userId, weight = weightValue)
                            )
                        }

                        // Atualiza o campo weightLost do utilizador
                        repository.updateWeightLost(userId)
                        onDismiss()
                    }
                }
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
