package com.cmu.a75hard.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.components.BottomNavigationBar

@Composable
fun WeightScreen(navController: NavController) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController) // Passa o navController
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Evita sobreposição com a bottomBar
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Weight", fontSize = 24.sp)
                Row {
                    IconButton(onClick = { navController.navigate("recipes") }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Recipes")
                    }
                    IconButton(onClick = { navController.navigate("ranking") }) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Ranking")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Graphs (Placeholder for now)
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Text("History Graph (Placeholder)")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Text("Daily Change Graph (Placeholder)")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Data Button
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Data")
            }
        }

        // Add Data Dialog
        if (showDialog) {
            WeightInputDialog(onDismiss = { showDialog = false })
        }
    }
}

@Composable
fun WeightInputDialog(onDismiss: () -> Unit) {
    var weight by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Today's Weight") },
        text = {
            Column {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Enter Weight") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                // Save weight logic here
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
