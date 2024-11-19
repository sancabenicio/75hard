package com.cmu.a75hard.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.model.DayData
import com.cmu.a75hard.model.DayDataDao
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySelectorScreen(navController: NavController, dayDataDao: DayDataDao) {
    val daysData = remember { mutableStateListOf<DayData>() }
    val coroutineScope = rememberCoroutineScope()
    var resetProgress by remember { mutableStateOf(false) }
    var lastCompletedDay by remember { mutableStateOf(0) } // Tracks the last sequentially completed day

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            daysData.clear()
            daysData.addAll(dayDataDao.getAllDaysData())

            // Verifies if there's a missed day (not sequentially completed)
            for (day in daysData) {
                if (!isDayCompleted(day)) {
                    resetProgress = true
                    resetAllDays(dayDataDao)
                    daysData.clear()
                    daysData.addAll(dayDataDao.getAllDaysData())
                    lastCompletedDay = 0 // Reset the progress
                    break
                }
                lastCompletedDay = day.dayNumber // Updates the last sequentially completed day
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Day") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("dailyTasks") }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back), // Certifique-se de ter um ícone de seta
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = paddingValues,
            modifier = Modifier.padding(16.dp)
        ) {
            items(75) { index ->
                val dayNumber = index + 1
                val dayData = daysData.find { it.dayNumber == dayNumber }
                val isCompleted = dayData?.isCompleted == true

                // Enables clicking on days up to the last completed + 1
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(if (isCompleted) Color.Black else Color.LightGray)
                        .clickable(enabled = dayNumber <= lastCompletedDay + 1) {
                            if (dayNumber <= lastCompletedDay + 1) {
                                navController.navigate("dailyTasks/$dayNumber")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayNumber.toString(),
                        color = if (isCompleted) Color.White else Color.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }

    // Dialog shown when progress is reset
    if (resetProgress) {
        AlertDialog(
            onDismissRequest = { resetProgress = false },
            title = { Text("Progress Reset") },
            text = { Text("You missed a day. Your progress has been reset to day 1.") },
            confirmButton = {
                Button(onClick = { resetProgress = false }) {
                    Text("OK")
                }
            }
        )
    }
}

// Checks if all tasks for a day are completed
fun isDayCompleted(dayData: DayData): Boolean {
    return dayData.indoorWorkout != null && dayData.outdoorWorkout != null &&
            dayData.diet && dayData.reading && dayData.waterIntake > 0.0 &&
            dayData.progressPictureUrl != null && dayData.noAlcohol
}

// Resets all day data in the database
suspend fun resetAllDays(dayDataDao: DayDataDao) {
    dayDataDao.clearAllData()
}
