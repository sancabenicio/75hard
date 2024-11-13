package com.cmu.a75hard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.views.AccountPage
import com.cmu.a75hard.views.DailyTasksScreen
import com.cmu.a75hard.views.OutdoorWorkoutScreen
import com.cmu.a75hard.views.WarmUpScreen // Importa a tela correta para aquecimento

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitar o modo edge-to-edge
        window.setDecorFitsSystemWindows(false)

        setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "accountPage") {
                composable("accountPage") {
                    AccountPage(navController)
                }
                composable("dailyTasks") {
                    DailyTasksScreen(navController)
                }
                composable("outdoorWorkout") {
                    OutdoorWorkoutScreen(navController)
                }
                composable("warmUp") {  // Definindo a rota warmUp
                    WarmUpScreen(navController)  // Chame a função correta para a tela de aquecimento
                }
            }
        }
    }
}
