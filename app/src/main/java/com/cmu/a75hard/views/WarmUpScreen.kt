package com.cmu.a75hard.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.draw.clip
import com.cmu.a75hard.R



// Data class para representar cada exercício
data class Exercise(
    val id: String,
    val name: String,
    val description: String,
    val imageResId: Int?
)

val warmUpExercises = getTemporaryWarmUpExercises()

// Função temporária para fornecer dados de exercícios de aquecimento
fun getTemporaryWarmUpExercises(): List<Exercise> {
    return listOf(
        Exercise("1", "Bear Crawl", "Duration: 30 seconds", R.drawable.i_bear_crawl ),
        Exercise("2", "Jumping Jacks", "Duration: 20 repetitions", R.drawable.i_jumping_jacks),
        Exercise("3", "Plank", "Duration: 1 minute", R.drawable.i_plank),
        Exercise("4", "Lunge", "Duration: 5 repetitions each leg", R.drawable.i_lunge),
        Exercise("5", "Static Squat", "Duration: 15 seconds", R.drawable.i_static_quat)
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
        // Verifica se o campo `imageResId` não é nulo
        exercise.imageResId?.let { imageResId ->
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = exercise.name,
                modifier = Modifier
                    .size(120.dp) // Ajusta o tamanho da imagem
                    .clip(CircleShape) // Aplica uma forma circular à imagem
            )
        } ?: run {
            // Exibe um texto substituto caso a imagem não esteja disponível
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary), // Usa cor do tema
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Imagem indisponível",
                    color = MaterialTheme.colorScheme.onTertiary, // Texto em contraste com o fundo
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Nome do exercício
        Text(
            text = exercise.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary // Cor primária do tema
        )
        // Descrição do exercício
        Text(
            text = exercise.description,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary // Cor secundária do tema
        )
    }
}


