// MainActivity.kt
package com.cmu.a75hard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.model.DayDataDao
import com.cmu.a75hard.model.MyDatabase
import com.cmu.a75hard.model.user.UserDao
import com.cmu.a75hard.model.weightMeasurement.WeightMeasurementDao
import com.cmu.a75hard.ui.theme._75HardTheme
import com.cmu.a75hard.views.*

class MainActivity : ComponentActivity() {

    private lateinit var dayDataDao: DayDataDao // Instância do DAO para manipulação de dados
    private lateinit var userDao: UserDao
    private lateinit var weightMeasurementDao: WeightMeasurementDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitar o modo edge-to-edge
        window.setDecorFitsSystemWindows(false)



        // Inicialize dayDataDao com uma instância do banco de dados Room
        val database = MyDatabase.getDatabase(applicationContext)
        dayDataDao = database.dayDataDao()
        userDao = database.userDao()
        weightMeasurementDao = database.weightMeasurementDao()

        setContent {
            if (::dayDataDao.isInitialized) {
                val navController = rememberNavController()
                var isDarkTheme by remember { mutableStateOf(false) } // Estado para controlar o tema


                _75HardTheme(darkTheme = isDarkTheme) {
                    Scaffold(
                        bottomBar = {
                            val currentRoute by navController.currentBackStackEntryAsState()
                            val currentDestination = currentRoute?.destination?.route

                            // Mostrar BottomNavigationBar apenas em rotas específicas
                            if (currentDestination in listOf("accountPage", "dailyTasks", "weight")) {
                                BottomNavigationBar(
                                    navController = navController,
                                    currentRoute = currentDestination
                                )
                            }
                        }
                    ) { paddingValues ->
                        Column(modifier = Modifier.padding(paddingValues)) {
                            NavHost(
                                navController = navController,
                                startDestination = "loginScreen"
                            ) {
                                composable("dailyTasks") {
                                    DailyTasksScreen(navController, dayDataDao, dayNumber = 1)
                                }
                                composable("progressList") {
                                    ProgressListScreen(navController, dayDataDao)
                                }
                                composable("accountPage") {
                                    AccountPage(
                                        navController = navController,
                                        isDarkTheme = isDarkTheme,
                                        onThemeChange = { newTheme ->
                                            isDarkTheme = newTheme
                                        }
                                    )
                                }
                                composable("daySelector") {
                                    DaySelectorScreen(navController, dayDataDao)
                                }
                                composable("dailyTasks/{dayNumber}") { backStackEntry ->
                                    val dayNumber =
                                        backStackEntry.arguments?.getString("dayNumber")?.toInt()
                                            ?: 1
                                    DailyTasksScreen(navController, dayDataDao, dayNumber)
                                }
                                composable("outdoorWorkout") {
                                    OutdoorWorkoutScreen(navController)
                                }
                                composable("warmUp") {
                                    WarmUpScreen(navController)
                                }
                                composable("loginScreen") {
                                    LoginScreen(navController, userDao)
                                }
                                composable("SignUpScreen") {
                                    SignUpScreen(navController, userDao)
                                }
                                composable("feedbackScreen") {
                                    FeedbackScreen(navController)
                                }
                                composable("profileScreen") {
                                    ProfileScreen(navController)
                                }
                                composable("RecipeListScreen") {
                                    RecipeListScreen(navController)
                                }
                                composable("RecipeDetailsScreen"){
                                    RecipeDetailsScreen(navController)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
