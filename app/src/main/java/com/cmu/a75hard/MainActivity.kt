package com.cmu.a75hard

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract.Profile
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.ui.theme._75HardTheme
import com.cmu.a75hard.views.AccountPage
import com.cmu.a75hard.views.DailyTasksScreen
import com.cmu.a75hard.views.FeedbackScreen
import com.cmu.a75hard.views.LoginScreen
import com.cmu.a75hard.views.OutdoorWorkoutScreen
import com.cmu.a75hard.views.ProfileScreen
import com.cmu.a75hard.views.RecipeListScreen
import com.cmu.a75hard.views.SignUpScreen
import com.cmu.a75hard.views.WarmUpScreen

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitar o modo edge-to-edge
        window.setDecorFitsSystemWindows(false)

        setContent {
            MainActivityContent()
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainActivityContent() {
    var isDarkTheme by remember { mutableStateOf(true) } // Estado para controlar o tema
    val navController = rememberNavController()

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
        ) {
            NavHost(navController = navController, startDestination = "loginScreen") {
                composable("accountPage") {
                    AccountPage(
                        navController = navController,
                        isDarkTheme = isDarkTheme,
                        onThemeChange = { newTheme ->
                            isDarkTheme = newTheme
                        }
                    )
                }
                composable("dailyTasks") {
                    DailyTasksScreen(navController)
                }
                composable("loginScreen") {
                    LoginScreen(navController)
                }
                composable("SignUpScreen") {
                    SignUpScreen(navController)
                }
                composable("outdoorWorkout") {
                    OutdoorWorkoutScreen(navController)
                }
                composable("warmUp") {
                    WarmUpScreen(navController)
                }
                composable("feedbackScreen") {
                    FeedbackScreen(navController)
                }
                composable("profileScreen") {
                    ProfileScreen(navController)
                }
                composable("weight") {

                }
                composable("RecipeListScreen") {
                    RecipeListScreen(navController)
                }
            }
        }
    }
}
