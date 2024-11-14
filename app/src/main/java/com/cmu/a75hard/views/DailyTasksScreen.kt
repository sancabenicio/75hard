package com.cmu.a75hard.views

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.model.DayData
import com.cmu.a75hard.model.DayDataDao
import com.cmu.a75hard.model.WorkoutData
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyTasksScreen(navController: NavController, dayDataDao: DayDataDao, dayNumber: Int) {
    val scope = rememberCoroutineScope()
    var dayData by remember { mutableStateOf<DayData?>(null) }
    var showCameraDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Launchers para abrir a câmera e a galeria
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            scope.launch {
                dayData?.let {
                    val updatedData = it.copy(progressPictureUrl = currentPhotoUri?.toString())
                    dayDataDao.insertDayData(updatedData)
                    dayData = updatedData // Atualiza o estado da UI
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            scope.launch {
                dayData?.let {
                    val updatedData = it.copy(progressPictureUrl = uri.toString())
                    dayDataDao.insertDayData(updatedData)
                    dayData = updatedData // Atualiza o estado da UI
                }
            }
        }
    }

    LaunchedEffect(dayNumber) {
        dayData = dayDataDao.getDayData(dayNumber) ?: DayData(dayNumber)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Day $dayNumber") },
                actions = {
                    IconButton(onClick = { navController.navigate("progressList") }) {
                        Icon(painter = painterResource(id = R.drawable.ic_camera), contentDescription = "View Progress Photos")
                    }
                    IconButton(onClick = { navController.navigate("daySelector") }) {
                        Icon(painter = painterResource(id = R.drawable.ic_calendar), contentDescription = "Calendar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            dayData?.let { data ->
                val tasks = listOf(
                    TaskData(R.drawable.ic_indoor_workout, "Indoor Workout", "45-minute workout", data.indoorWorkout != null),
                    TaskData(R.drawable.ic_outdoor_workout, "Outdoor Workout", "45-minute workout", data.outdoorWorkout != null, showPlayButton = true),
                    TaskData(R.drawable.ic_diet, "Diet", "Strict diet", data.diet),
                    TaskData(R.drawable.ic_reading, "Reading", "Read 10 pages", data.reading),
                    TaskData(R.drawable.ic_water, "Water", "Drink 3.7 liters of water", data.waterIntake > 0.0),
                    TaskData(R.drawable.ic_progress_picture, "Progress Picture", "Take a progress picture", data.progressPictureUrl != null, showCameraIcon = true),
                    TaskData(R.drawable.ic_no_alcohol, "No Alcohol", "No alcohol or cheat meals", data.noAlcohol)
                )

                tasks.forEach { task ->
                    DailyTaskItem(
                        iconId = task.iconId,
                        title = task.title,
                        description = task.description,
                        isCompleted = task.isCompleted,
                        showPlayButton = task.showPlayButton,
                        showCameraIcon = task.showCameraIcon,
                        onPlayClick = {
                            if (task.title == "Outdoor Workout") {
                                navController.navigate("outdoorWorkout")
                            }
                        },
                        onCameraClick = { showCameraDialog = true },
                        onToggle = { completed ->
                            scope.launch {
                                dayData = updateTask(data, task.title, completed)
                                dayData?.let { updatedData -> dayDataDao.insertDayData(updatedData) }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showCameraDialog) {
        AlertDialog(
            onDismissRequest = { showCameraDialog = false },
            title = { Text("Progress Picture") },
            text = { Text("Escolha uma opção para adicionar a foto de progresso") },
            confirmButton = {
                TextButton(onClick = {
                    showCameraDialog = false
                    openCamera(context, cameraLauncher)
                }) {
                    Text("Tirar uma Foto")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCameraDialog = false
                    openGallery(galleryLauncher)
                }) {
                    Text("Escolher da Galeria")
                }
            }
        )
    }
}

// Variável para armazenar o URI da foto atual
private var currentPhotoUri: Uri? = null

fun openCamera(context: Context, cameraLauncher: ActivityResultLauncher<Uri>) {
    val photoFile = createImageFile(context)
    currentPhotoUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
    cameraLauncher.launch(currentPhotoUri)
}

fun openGallery(galleryLauncher: ActivityResultLauncher<String>) {
    galleryLauncher.launch("image/*")
}

private fun createImageFile(context: Context): File {
    val imageFileName = "progress_image_${System.currentTimeMillis()}.jpg"
    val storageDir = context.getExternalFilesDir(null)
    return File.createTempFile(imageFileName, ".jpg", storageDir)
}

// Data class para representar uma tarefa diária
data class TaskData(
    val iconId: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val showPlayButton: Boolean = false,
    val showCameraIcon: Boolean = false
)

@Composable
fun DailyTaskItem(
    iconId: Int,
    title: String,
    description: String,
    isCompleted: Boolean,
    showPlayButton: Boolean = false,
    showCameraIcon: Boolean = false,
    onPlayClick: () -> Unit = {},
    onCameraClick: () -> Unit = {},
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconId),
            contentDescription = "$title Icon",
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = description, fontSize = 14.sp, color = Color.Gray)
        }

        when {
            showPlayButton -> {
                IconButton(onClick = onPlayClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_play_circle),
                        contentDescription = "Play"
                    )
                }
            }
            showCameraIcon -> {
                IconButton(onClick = onCameraClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = "Camera"
                    )
                }
            }
            else -> {
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = { onToggle(it) }
                )
            }
        }
    }
}

private fun updateTask(data: DayData, title: String, completed: Boolean): DayData {
    return when (title) {
        "Diet" -> data.copy(diet = completed)
        "Reading" -> data.copy(reading = completed)
        "Water" -> data.copy(waterIntake = if (completed) 3.7 else 0.0)
        "No Alcohol" -> data.copy(noAlcohol = completed)
        "Indoor Workout" -> data.copy(indoorWorkout = if (completed) data.indoorWorkout ?: WorkoutData("45 min", 0.0, "0:00", 0, 0.0) else null)
        "Outdoor Workout" -> data.copy(outdoorWorkout = if (completed) data.outdoorWorkout ?: WorkoutData("45 min", 0.0, "0:00", 0, 0.0) else null)
        else -> data
    }
}
