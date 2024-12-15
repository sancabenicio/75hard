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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.model.DayData.DayDataDao
import com.cmu.a75hard.model.MyDatabase
import com.cmu.a75hard.model.user.UserDao
import com.cmu.a75hard.ui.theme._75HardTheme
import com.cmu.a75hard.utils.LanguagePreferences
import com.cmu.a75hard.utils.LocaleManager
import com.cmu.a75hard.utils.ThemePreferences
import com.cmu.a75hard.viewmodel.AuthViewModel
import com.cmu.a75hard.viewmodel.FirestoreViewModel
import com.cmu.a75hard.views.*
import com.cmu.a75hard.workers.ScheduleReminder

class MainActivity : ComponentActivity() {
    private lateinit var dayDataDao: DayDataDao
    private lateinit var userDao: UserDao
    private lateinit var themePreferences: ThemePreferences
    lateinit var languagePreferences: LanguagePreferences
    private var currentLanguage by mutableStateOf("en")

    override fun attachBaseContext(newBase: Context) {
        val tempPrefs = LanguagePreferences(newBase)
        val lang = tempPrefs.getLanguagePreference()
        val context = LocaleManager.updateBaseContextLocale(newBase, lang)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializações das preferências
        themePreferences = ThemePreferences(this)
        languagePreferences = LanguagePreferences(this)

        currentLanguage = languagePreferences.getLanguagePreference()

        // Enable edge-to-edge mode
        WindowCompat.setDecorFitsSystemWindows(window, false)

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

        // Initialize dayDataDao and userDao
        val database = MyDatabase.getDatabase(applicationContext)
        dayDataDao = database.dayDataDao()
        userDao = database.userDao()

        // Request notification permission and schedule daily reminders
        requestNotificationPermissionAndScheduleReminder()

        // Verifica se existe um `userId` salvo
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("userId", -1)
        val startDestination = if (userId != -1) "dailyTasks" else "loginScreen"

        setContent {
            // Cria os ViewModels
            val firestoreViewModel = provideFirestoreViewModel()
            val authViewModel = provideAuthViewModel(userDao, firestoreViewModel)
            val navController = rememberNavController()

            // Determina a tela inicial com base no estado de autenticação
            val startDestination = if (authViewModel.isUserLoggedIn(applicationContext)) {
                "dailyTasks"
            } else {
                "loginScreen"
            }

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
                            startDestination = startDestination // Agora baseado no estado do AuthViewModel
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
                                            themePreferences.saveThemePreference(newTheme)
                                        }
                                    },
                                    authViewModel = authViewModel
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
                                LoginScreen(navController, authViewModel)
                            }
                            composable("SignUpScreen") {
                                SignUpScreen(navController, authViewModel)
                            }
                            composable("feedbackScreen") {
                                FeedbackScreen(navController, firestoreViewModel)
                            }
                            composable("profileScreen") {
                                ProfileScreen(
                                    navController = navController,
                                    userDao = userDao,
                                    firestoreViewModel = firestoreViewModel // Adiciona o FirestoreViewModel aqui
                                )
                            }
                            composable("recipeListScreen") {
                                RecipeListScreen(navController, remember { mutableStateOf("Beef") })
                            }
                            composable("RecipeDetailsScreen/{mealId}") { backStackEntry ->
                                val mealId = backStackEntry.arguments?.getString("mealId")
                                if (mealId != null) {
                                    RecipeDetailsScreen(navController, mealId)
                                }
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

    fun updateLanguage(languageCode: String) {
        languagePreferences.saveLanguagePreference(languageCode)
        recreate()
    }

    private fun provideFirestoreViewModel(): FirestoreViewModel {
        return ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(FirestoreViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return FirestoreViewModel() as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        )[FirestoreViewModel::class.java]
    }

    private fun provideAuthViewModel(userDao: UserDao, firestoreViewModel: FirestoreViewModel): AuthViewModel {
        return ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return AuthViewModel(userDao, firestoreViewModel) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        )[AuthViewModel::class.java]
    }

    private fun requestNotificationPermissionAndScheduleReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher = registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                if (isGranted) {
                    ScheduleReminder.scheduleDailyReminder(this)
                }
            }
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            ScheduleReminder.scheduleDailyReminder(this)
        }
    }
}
