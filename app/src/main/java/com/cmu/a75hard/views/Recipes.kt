package com.cmu.a75hard.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(navController: NavController) {
    val recipeName = "Nome Receita"
    val videoId = "1IszT_guI08" // Substitua pelo link do vídeo desejado
    val ingredients = listOf(
        "1 pound penne rigate",
        "1/4 cup olive oil",
        "3 cloves garlic",
        "1 tin chopped tomatoes",
        "1/2 teaspoon red chilli flakes",
        "1/2 italian seasoning",
        "6 leaves basil",
        "sprinkling Parmigiano-Reggiano",
    )
    val preparationSteps = listOf(
        "Bring a large pot of water to a boil. Add kosher salt to the boiling water, then add the pasta. Cook according to the package instructions, about 9 minutes.",
        "In a large skillet over medium-high heat, add the olive oil and heat until the oil starts to shimmer. Add the garlic and cook, stirring, until fragrant, 1 to 2 minutes. Add the chopped tomatoes, red chile flakes, Italian seasoning and salt and pepper to taste. Bring to a boil and cook for 5 minutes. Remove from the heat and add the chopped basil.",
        "Drain the pasta and add it to the sauce. Garnish with Parmigiano-Reggiano flakes and more basil and serve warm.",
    )



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = recipeName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary // Color for back button
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Recipe Video Preview
                VideoPreview(videoId = videoId, lifecycleOwner = LocalLifecycleOwner.current)

                Spacer(modifier = Modifier.height(30.dp))

                // Ingredients Section
                Section(title = "Ingredients") {
                    ingredients.forEach { ingredient ->
                        Text(
                            text = "\u2022 $ingredient",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Preparation Section
                Section(title = "Preparation method") {
                    preparationSteps.forEachIndexed { index, step ->
                        Text(
                            text = "${index + 1}. $step",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun VideoPreview(videoId: String, lifecycleOwner: LifecycleOwner) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)),
        factory = {
            YouTubePlayerView(context = it).apply {
                lifecycleOwner.lifecycle.addObserver(this)

                addYouTubePlayerListener(object : AbstractYouTubePlayerListener(){
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.cueVideo(videoId = videoId, 0f)
                    }
                })
            }
        }
    )
}


@Composable
fun Section(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(navController: NavController) {
    val recipes = listOf(
        "Recipe 1",
        "Recipe 2",
        "Recipe 3",
        "Recipe 4",
        "Recipe 5" // Add more recipe titles as needed
    )

    // State to track dialog visibility
    val showDialog = remember { mutableStateOf(false) }
    // State to track selected categories
    val selectedCategories = remember { mutableStateListOf<String>() }

    // List of categories
    val categories = listOf("Beef", "Breakfast", "Chicken", "Dessert", "Goat", "Lamb", "Miscellaneous", "Pasta", "Pork", "Seafood", "Side", "Starter", "Vegan", "Vegetarian")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recipes",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground // Title text color
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back), // Replace with your back arrow icon
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary // Icon color
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        // Show dialog when Categories button is clicked
                        showDialog.value = true
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filter), // Replace with your filter icon
                            contentDescription = "Categories",
                            tint = MaterialTheme.colorScheme.primary // Icon color
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background, // Top bar background
                    titleContentColor = MaterialTheme.colorScheme.onBackground // Title color
                )
            )
        },
        content = { padding ->
            // Main recipe list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(recipes) { recipe ->
                    RecipeCard(navController) // Call your RecipeCard composable here
                }
            }

            // Dialog for selecting categories
            if (showDialog.value) {
                CategoryDialog(
                    categories = categories,
                    selectedCategories = selectedCategories,
                    onDismiss = { showDialog.value = false }
                )
            }
        }
    )
}


@Composable
fun CategoryDialog(
    categories: List<String>,
    selectedCategories: MutableList<String>,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant // Cor de fundo do diálogo
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 400.dp) // Define a altura máxima do diálogo
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select Categories",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Scrollable list of checkable categories
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f) // Permite que a lista preencha o espaço disponível
                        .verticalScroll(rememberScrollState()) // Habilita o scroll
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        categories.forEach { category ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selectedCategories.contains(category)) {
                                            selectedCategories.remove(category)
                                        } else {
                                            selectedCategories.add(category)
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = selectedCategories.contains(category),
                                    onCheckedChange = {
                                        if (it) {
                                            selectedCategories.add(category)
                                        } else {
                                            selectedCategories.remove(category)
                                        }
                                    }
                                )
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "Cancel", color = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = {
                        // Apply the selected categories (implemente sua lógica de filtro aqui)
                        onDismiss()
                    }) {
                        Text(text = "Apply", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}



@Composable
fun RecipeCard(navController: NavController) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary // Card background
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp) // Fixed height for the card
            .clickable(onClick = { navController.navigate("RecipeDetailsScreen")})
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Section
            Image(
                painter = painterResource(id = R.drawable.receita_teste), // Replace with your image resource
                contentDescription = "Recipe Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
            )

            // Text Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Nome receita",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary, // Title color
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Two-column Ingredients Layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "\u2022 Ingrediente 1",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondary // Ingredients color
                        )
                        Text(
                            text = "\u2022 Ingrediente 2",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Text(
                            text = "\u2022 Ingrediente 3",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "\u2022 Ingrediente 4",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Text(
                            text = "\u2022 Ingrediente 5",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                }

                Text(
                    text = "Neque porro quisquam est qui dolorem ipsum quia dolor sit amet, consectetur, adipisci velit binat silab de construm...",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSecondary, // Description color
                    lineHeight = 18.sp,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

