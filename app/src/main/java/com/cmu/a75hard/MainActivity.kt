// MainActivity.kt
package com.cmu.a75hard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.model.DayDataDao
import com.cmu.a75hard.model.MyDatabase
import com.cmu.a75hard.views.*

class MainActivity : ComponentActivity() {

    private lateinit var dayDataDao: DayDataDao // Instância do DAO para manipulação de dados

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitar o modo edge-to-edge
        window.setDecorFitsSystemWindows(false)

        // Inicialize dayDataDao com uma instância do banco de dados Room
        val database = MyDatabase.getDatabase(applicationContext)
        dayDataDao = database.dayDataDao()

        setContent {
            if (::dayDataDao.isInitialized) {
                val navController = rememberNavController()

                Scaffold(
                    bottomBar = { BottomNavigationBar(navController) }
                ) { paddingValues ->
                    Column(modifier = Modifier.padding(paddingValues)) {
                        NavHost(navController = navController, startDestination = "dailyTasks") {
                            composable("dailyTasks") {
                                DailyTasksScreen(navController, dayDataDao, dayNumber = 1)
                            }
                            composable("progressList") {
                                ProgressListScreen(navController, dayDataDao)
                            }
                            composable("accountPage") {
                                AccountPage(navController)
                            }
                            composable("daySelector") {
                                DaySelectorScreen(navController, dayDataDao)
                            }
                            composable("dailyTasks/{dayNumber}") { backStackEntry ->
                                val dayNumber =
                                    backStackEntry.arguments?.getString("dayNumber")?.toInt() ?: 1
                                DailyTasksScreen(navController, dayDataDao, dayNumber)
                            }
                            composable("outdoorWorkout") {
                                OutdoorWorkoutScreen(navController)
                            }
                            composable("warmUp") {
                                WarmUpScreen(navController)
                            }
                            composable("weight") {
                                WeightScreen(
                                    navController = navController,
                                    dayDataDao = dayDataDao,
                                    dayNumber = 1 // Substitua "1" pelo dia que você deseja exibir
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
