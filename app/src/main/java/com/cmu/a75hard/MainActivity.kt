package com.cmu.a75hard

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.model.DayDataDao
import com.cmu.a75hard.model.MyDatabase
import com.cmu.a75hard.model.user.UserDao
import com.cmu.a75hard.ui.theme._75HardTheme
import com.cmu.a75hard.views.*
import com.cmu.a75hard.workers.ScheduleReminder

class MainActivity : ComponentActivity() {

    private lateinit var dayDataDao: DayDataDao // Instância do DAO para manipulação de dados
    private lateinit var userDao: UserDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge mode
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Initialize dayDataDao with an instance of the Room database
        val database = MyDatabase.getDatabase(applicationContext)
        dayDataDao = database.dayDataDao()
        userDao = database.userDao()

        // Request notification permission and schedule daily reminders
        requestNotificationPermissionAndScheduleReminder()

        setContent {
            if (::dayDataDao.isInitialized) {
                val navController = rememberNavController()
                var isDarkTheme by remember { mutableStateOf(false) } // Estado para controlar o tema


                _75HardTheme(darkTheme = isDarkTheme) {
                    Scaffold(
                        bottomBar = {
                            val currentRoute by navController.currentBackStackEntryAsState()
                            val currentDestination = currentRoute?.destination?.route

                            // Show BottomNavigationBar only on specific routes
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
                                    DailyTasksScreen(navController, dayDataDao)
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
                                        backStackEntry.arguments?.getString("dayNumber")?.toInt() ?: 1
                                    DailyTasksScreen(navController, dayDataDao)
                                }
                                composable("outdoorWorkout") {
                                    OutdoorWorkoutScreen(navController, dayDataDao)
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
                                composable("recipeListScreen") {
                                    RecipeListScreen(navController)
                                }
                                composable("RecipeDetailsScreen"){
                                    RecipeDetailsScreen(navController)
                                }
                                composable("RankingScreen"){
                                    RankingScreen(navController)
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

    private fun requestNotificationPermissionAndScheduleReminder() {
        // For Android 13 (API level 33) and above, request notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher = registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                if (isGranted) {
                    // Permission granted, schedule the daily reminder
                    ScheduleReminder.scheduleDailyReminder(this)
                } else {
                    // Permission denied, handle accordingly
                    // You may want to inform the user that notifications are disabled
                }
            }
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // For devices below Android 13, schedule the daily reminder directly
            ScheduleReminder.scheduleDailyReminder(this)
        }
    }
}
