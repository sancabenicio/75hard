package com.cmu.a75hard.views


import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cmu.a75hard.components.NavigationBar

@Composable
fun WeightScreen(navigateToRecipes: () -> Unit, navigateToRanking: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { NavigationBar(selected = "Weight") }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Weight", fontSize = 24.sp)
                Row {
                    IconButton(onClick = { navigateToRecipes() }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Recipes")
                    }
                    IconButton(onClick = { navigateToRanking() }) {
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
