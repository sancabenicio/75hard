package com.cmu.a75hard.views

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(navController: NavController) {
    val rankingData = listOf(
        Triple(1, "John", 979),
        Triple(2, "Mike", 756),
        Triple(3, "Kayla", 678),
        Triple(4, "Walter", 465),
        Triple(5, "Britney", 315),
        Triple(6, "Kevin", 156),
        Triple(7, "Mike", 756),
        Triple(8, "Kayla", 678),
        Triple(9, "Walter", 465),
        Triple(10, "Britney", 315),
        Triple(11, "Kevin", 156),
        Triple(12, "Mike", 756),
        Triple(13, "Kayla", 678),
        Triple(14, "Walter", 465),
        Triple(15, "Britney", 315),
        Triple(16, "Kevin", 156)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Ranking", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back), // Substitua pelo ícone correto
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors( // Alterado de smallTopAppBarColors para topAppBarColors
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Position",
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = "Name",
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Points",
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }

                // Data Rows
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(rankingData) { (position, name, points) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(if (position == 7) Color.LightGray else Color.Transparent)
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = position.toString(),
                                modifier = Modifier.weight(1f),
                                color = Color.Black,
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = name,
                                modifier = Modifier.weight(1f),
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = points.toString(),
                                modifier = Modifier.weight(1f),
                                color = Color.Black,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    )
}
