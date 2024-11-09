package com.cmu.a75hard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingItem(iconId: Int, label: String, isLogout: Boolean = false) {
    val contentColor = if (isLogout) Color.Red else Color.Black
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp) // Ajuste de espaçamento entre itens
            .background(Color(0xFFF7F7F7), shape = MaterialTheme.shapes.medium) // Fundo mais claro e forma levemente arredondada
            .padding(vertical = 14.dp, horizontal = 16.dp) // Ajuste de padding interno
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = "$label Icon",
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, color = contentColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}