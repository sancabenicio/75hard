package com.cmu.a75hard

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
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
import com.cmu.a75hard.utils.ThemePreferences
import com.cmu.a75hard.views.*
import com.cmu.a75hard.workers.ScheduleReminder

class MainActivity : ComponentActivity() {

    private lateinit var dayDataDao: DayDataDao
    private lateinit var userDao: UserDao
    private lateinit var themePreferences: ThemePreferences // Instância de ThemePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge mode
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Initialize ThemePreferences
        themePreferences = ThemePreferences(this)

        // Check if Battery Saver is enabled
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val isBatterySaverEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            powerManager.isPowerSaveMode
        } else {
            false
        }

        // Retrieve saved theme preference, unless Battery Saver is enabled
        val isDarkThemeSaved = themePreferences.getThemePreference()
        var isDarkTheme by mutableStateOf(isBatterySaverEnabled || isDarkThemeSaved)

        // Initialize dayDataDao with an instance of the Room database
        val database = MyDatabase.getDatabase(applicationContext)
        dayDataDao = database.dayDataDao()
        userDao = database.userDao()

        // Request notification permission and schedule daily reminders
        requestNotificationPermissionAndScheduleReminder()

        setContent {
            if (::dayDataDao.isInitialized) {
                val navController = rememberNavController()

                _75HardTheme(darkTheme = isDarkTheme) {
                    Scaffold(
                        bottomBar = {
                            val currentRoute by navController.currentBackStackEntryAsState()
                            val currentDestination = currentRoute?.destination?.route

                            if (currentDestination in listOf("accountPage", "dailyTasks", "dailyTasks/{dayNumber}", "weight")) {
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
                                            if (!isBatterySaverEnabled) {
                                                isDarkTheme = newTheme
                                                themePreferences.saveThemePreference(newTheme) // Save theme preference
                                            }
                                        }
                                    )
                                }
                                composable("daySelector") {
                                    DaySelectorScreen(navController, dayDataDao)
                                }
                                composable("dailyTasks/{dayNumber}") { backStackEntry ->
                                    val dayNumber = backStackEntry.arguments?.getString("dayNumber")?.toInt() ?: 1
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
                                composable("RecipeDetailsScreen") {
                                    RecipeDetailsScreen(navController)
                                }
                                composable("RankingScreen") {
                                    RankingScreen(navController)
                                }
                                composable("weight") {
                                    WeightScreen(
                                        navController = navController,
                                        dayDataDao = dayDataDao,
                                        dayNumber = 1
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher = registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                if (isGranted) {
                    ScheduleReminder.scheduleDailyReminder(this)
                } else {
                    // Permission denied, handle accordingly
                }
            }
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            ScheduleReminder.scheduleDailyReminder(this)
        }
    }
}
