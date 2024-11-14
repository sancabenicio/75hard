package com.cmu.a75hard.views

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.components.SettingItem
import com.cmu.a75hard.components.SettingItemWithDropdown
import com.cmu.a75hard.components.SettingItemWithToggle

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPage(
    navController: NavController,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit // Callback para alterar o estado do tema
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues -> // Recebe os valores de padding do Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Aplica o padding fornecido pelo Scaffold
                .padding(horizontal = 16.dp, vertical = 8.dp) // Padding adicional para layout
                .verticalScroll(rememberScrollState()) // Habilita rolagem para muitos itens
        ) {
            // Itens de configuração
            SettingItem(iconId = R.drawable.ic_profile, label = "Profile")
            SettingItemWithDropdown(
                iconId = R.drawable.ic_notifications,
                label = "Notifications",
                options = listOf("on", "off")
            )
            SettingItemWithDropdown(
                iconId = R.drawable.ic_language,
                label = "Language",
                options = listOf("English", "Portuguese")
            )
            SettingItem(iconId = R.drawable.ic_feedback, label = "Feedback")
            SettingItemWithToggle(
                iconId = R.drawable.ic_theme,
                label = "Theme",
                isChecked = isDarkTheme,
                onToggleChange = onThemeChange // Usa o callback para alterar o estado
            )
            SettingItem(iconId = R.drawable.ic_logout, label = "Logout", isLogout = true)
        }
    }
}
