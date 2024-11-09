package com.cmu.a75hard.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.components.BottomNavigationBar
import com.cmu.a75hard.components.SettingItem
import com.cmu.a75hard.components.SettingItemWithDropdown


@Composable
fun AccountPage(
    navController: NavController
) {
    Scaffold(
        bottomBar = {
            BottomNavigationBar() // Define a barra de navegação fixa na parte inferior
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Adiciona padding interno para evitar sobreposição com a bottomBar
                .padding(horizontal = 16.dp, vertical = 8.dp) // Padding adicional para layout
                .verticalScroll(rememberScrollState()) // Habilita rolagem para muitos itens
        ) {
            // Título
            Text(
                text = "Settings",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Itens de configuração
            SettingItem(iconId = R.drawable.ic_profile, label = "Profile")
            SettingItemWithDropdown(iconId = R.drawable.ic_notifications, label = "Notifications", options = listOf("on", "off"))
            SettingItemWithDropdown(iconId = R.drawable.ic_language, label = "Language", options = listOf("English", "Portuguese"))
            SettingItem(iconId = R.drawable.ic_feedback, label = "Feedback")
            SettingItemWithDropdown(iconId = R.drawable.ic_theme, label = "Theme", options = listOf("Light", "Dark"))
            SettingItem(iconId = R.drawable.ic_logout, label = "Logout", isLogout = true)
        }
    }
}
