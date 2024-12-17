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
    var resetProgressDialog by remember { mutableStateOf(false) }
    var lastCompletedDay by remember { mutableStateOf(0) }
    var progressChecked by remember { mutableStateOf(false) } // Verifica progresso apenas uma vez

    val selectDayStr = stringResource(R.string.select_day)
    val backStr = stringResource(R.string.back)
    val progressResetStr = stringResource(R.string.progress_reset)
    val progressResetMessageStr = stringResource(R.string.progress_reset_message)
    val okStr = stringResource(R.string.ok)

    // Carrega os dados e identifica o último dia completado
    LaunchedEffect(Unit) {
        if (!progressChecked) {
            coroutineScope.launch {
                daysData.clear()
                daysData.addAll(dayDataDao.getAllDaysData())

                for (day in daysData) {
                    if (!day.isCompleted) {
                        break
                    }
                    lastCompletedDay = day.dayNumber
                }
                progressChecked = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectDayStr) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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

                // Somente o dia atual (lastCompletedDay + 1) é clicável
                val isCurrentDay = dayNumber == lastCompletedDay + 1

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(
                            when {
                                isCompleted -> Color.Black // Dias completados
                                isCurrentDay -> Color.Yellow // Dia atual (destacado)
                                else -> Color.LightGray // Outros dias
                            }
                        )
                        .clickable(enabled = isCurrentDay) {
                            navController.navigate("dailyTasks/$dayNumber?readOnly=false")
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

    if (resetProgressDialog) {
        AlertDialog(
            onDismissRequest = { resetProgressDialog = false },
            title = { Text(progressResetStr) },
            text = { Text(progressResetMessageStr) },
            confirmButton = {
                Button(onClick = {
                    resetProgressDialog = false
                    coroutineScope.launch {
                        resetAllDays(dayDataDao)
                        daysData.clear()
                        daysData.addAll(dayDataDao.getAllDaysData())
                        lastCompletedDay = 0
                    }
                }) {
                    Text(okStr)
                }
            },
            dismissButton = {
                Button(onClick = { resetProgressDialog = false }) {
                    Text(backStr)
                }
            }
        )
    }
}

suspend fun resetAllDays(dayDataDao: DayDataDao) {
    dayDataDao.clearAllData()
}
