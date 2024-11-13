package com.cmu.a75hard.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack


// Data class para representar cada exercício
data class Exercise(
    val id: String,
    val name: String,
    val description: String,
    val imageResId: Int?
)

// TODO: Substituir esta lista de exercícios temporária pela recuperação dos dados da base de dados quando estiver implementada
val warmUpExercises = getTemporaryWarmUpExercises()

// Função temporária para fornecer dados de exercícios de aquecimento
fun getTemporaryWarmUpExercises(): List<Exercise> {
    return listOf(
        Exercise("1", "Bear Crawl", "Duração: 30 segundos", null), // TODO: Substituir 'null' pela imagem da base de dados
        Exercise("2", "Jumping Jacks", "Duração: 20 repetições", null), // TODO: Substituir 'null' pela imagem da base de dados
        Exercise("3", "Plank", "Duração: 1 minuto", null), // TODO: Substituir 'null' pela imagem da base de dados
        Exercise("4", "Lunge", "Duração: 5 repetições em cada perna", null), // TODO: Substituir 'null' pela imagem da base de dados
        Exercise("5", "Static Squat", "Duração: 15 segundos", null) // TODO: Substituir 'null' pela imagem da base de dados
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarmUpScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Warm-up") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(warmUpExercises) { exercise ->
                ExerciseItem(exercise = exercise)
            }
        }
    }
}

@Composable
fun ExerciseItem(exercise: Exercise) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (exercise.imageResId != null) {
            Image(
                painter = painterResource(id = exercise.imageResId),
                contentDescription = exercise.name,
                modifier = Modifier.size(100.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Imagem indisponível", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = exercise.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = exercise.description, fontSize = 14.sp, color = Color.Gray)
    }
}

