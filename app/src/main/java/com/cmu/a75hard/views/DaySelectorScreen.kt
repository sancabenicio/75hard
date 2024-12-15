package com.cmu.a75hard.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.model.DayData.DayData
import com.cmu.a75hard.model.DayData.DayDataDao
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySelectorScreen(navController: NavController, dayDataDao: DayDataDao) {
    val daysData = remember { mutableStateListOf<DayData>() }
    val coroutineScope = rememberCoroutineScope()
    var resetProgress by remember { mutableStateOf(false) }
    var lastCompletedDay by remember { mutableStateOf(0) }

    val selectDayStr = stringResource(R.string.select_day)
    val backStr = stringResource(R.string.back)
    val progressResetStr = stringResource(R.string.progress_reset)
    val progressResetMessageStr = stringResource(R.string.progress_reset_message)
    val okStr = stringResource(R.string.ok)

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            daysData.clear()
            daysData.addAll(dayDataDao.getAllDaysData())

            for (day in daysData) {
                // Aqui usamos o campo isCompleted do dayData
                if (!day.isCompleted) {
                    // Caso algum dia anterior não esteja completo,
                    // significa que o progresso foi quebrado.
                    resetProgress = true
                    resetAllDays(dayDataDao)
                    daysData.clear()
                    daysData.addAll(dayDataDao.getAllDaysData())
                    lastCompletedDay = 0
                    break
                }
                lastCompletedDay = day.dayNumber
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectDayStr) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("dailyTasks") }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = backStr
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

                // Lógica de habilitação do clique:
                // - Dias anteriores (<= lastCompletedDay) estão completos e podem ser consultados (readOnly).
                // - O dia atual é lastCompletedDay + 1, pode ser acessado em modo edição (readOnly = false).
                // - Dias futuros > lastCompletedDay + 1 não podem ser acessados.
                val canClick = dayNumber <= lastCompletedDay + 1

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(if (isCompleted) Color.Black else Color.LightGray)
                        .clickable(enabled = canClick) {
                            if (canClick) {
                                val readOnly = if (dayNumber <= lastCompletedDay) "true" else "false"
                                navController.navigate("dailyTasks/$dayNumber?readOnly=$readOnly")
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

    if (resetProgress) {
        AlertDialog(
            onDismissRequest = { resetProgress = false },
            title = { Text(progressResetStr) },
            text = { Text(progressResetMessageStr) },
            confirmButton = {
                Button(onClick = { resetProgress = false }) {
                    Text(okStr)
                }
            }
        )
    }
}

suspend fun resetAllDays(dayDataDao: DayDataDao) {
    dayDataDao.clearAllData()
}
