package com.cmu.a75hard.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.cmu.a75hard.R
import com.cmu.a75hard.model.DayDataDao
import kotlinx.coroutines.launch

@Composable
fun ProgressListScreen(navController: NavController, dayDataDao: DayDataDao) {
    val scope = rememberCoroutineScope()
    var progressImages by remember { mutableStateOf<List<DayDataDao.ProgressImage>>(emptyList()) }

    // Carrega os dados de URLs de progresso do banco de dados
    LaunchedEffect(Unit) {
        scope.launch {
            progressImages = dayDataDao.getAllProgressUrls()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Linha com a seta de voltar e o título
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_back), // Certifique-se de ter um ícone de seta
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Your Progress", style = MaterialTheme.typography.titleLarge)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            items(progressImages) { progressImage ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = progressImage.progressPictureUrl, // URL da imagem
                        contentDescription = "Progress picture for Day ${progressImage.dayNumber}",
                        placeholder = painterResource(R.drawable.ic_gallery),
                        error = painterResource(R.drawable.ic_gallery),
                        modifier = Modifier.size(100.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Day ${progressImage.dayNumber}", // Dia associado à foto
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
