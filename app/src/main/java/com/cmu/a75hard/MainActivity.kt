package com.cmu.a75hard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cmu.a75hard.views.AccountPage


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {


            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "accountPage") {
                composable(
                    route = "accountPage"  //isto pode ter o mm nome que o ficheiro é apenas para demonstrar que não é necessário
                ) {
                    AccountPage(navController)
                }

            }

        }
    }
}

