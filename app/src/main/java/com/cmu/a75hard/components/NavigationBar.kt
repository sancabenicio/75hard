package com.cmu.a75hard.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.cmu.a75hard.R

@Composable
fun BottomNavigationBar(navController: NavController) {
    NavigationBar(
        containerColor = Color(0xFFF7F7F7)
    ) {
        NavigationBarItem(
            icon = { Icon(painter = painterResource(id = R.drawable.ic_today), contentDescription = "Today") },
            label = { Text("Today") },
            selected = false,
            onClick = { navController.navigate("dailyTasks") } // Navega para DailyTasksScreen
        )
        NavigationBarItem(
            icon = { Icon(painter = painterResource(id = R.drawable.ic_weight), contentDescription = "Weight") },
            label = { Text("Weight") },
            selected = false,
            onClick = { navController.navigate("WeightScreen") }
        )
        NavigationBarItem(
            icon = { Icon(painter = painterResource(id = R.drawable.ic_settings), contentDescription = "Settings") },
            label = { Text("Settings") },
            selected = false, // Defina a seleção conforme necessário
            onClick = { navController.navigate("accountPage") } // Navega para AccountPage
        )
    }
}
