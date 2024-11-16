package com.cmu.a75hard.views

import android.Manifest
import android.location.Geocoder
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.google.accompanist.permissions.isGranted
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale


// Data class for holding task information
data class TaskData(
    val iconId: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean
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
    onToggle: () -> Unit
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
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = description, fontSize = 14.sp, color = Color.Gray)
        }

        // Exibe o botão de play, ícone de câmera ou checkbox conforme a condição
        when {
            showPlayButton -> {
                IconButton(onClick = onPlayClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_play_circle),
                        contentDescription = "Play",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            showCameraIcon -> {
                IconButton(onClick = onCameraClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = "Camera",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            else -> {
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = { onToggle() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyTasksScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Day 34", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Handle image capture */ }) {
                        Icon(painter = painterResource(id = R.drawable.ic_gallery),
                            contentDescription = "Gallery",
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = { /* Handle calendar */ }) {
                        Icon(painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = "Calendar",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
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
            val tasks = listOf(
                TaskData(R.drawable.ic_indoor_workout, "Indoor Workout", "45-minute workout", true),
                TaskData(R.drawable.ic_outdoor_workout, "Outdoor Workout", "45-minute workout", false),
                TaskData(R.drawable.ic_diet, "Diet", "Strict diet", false),
                TaskData(R.drawable.ic_reading, "Reading", "Read 10 pages", true),
                TaskData(R.drawable.ic_water, "Water", "Drink 3.7 liters of water", false),
                TaskData(R.drawable.ic_gallery, "Progress Picture", "Take a progress picture", false),
                TaskData(R.drawable.ic_no_alcohol, "No Alcohol", "No alcohol or cheat meals", true)
            )

            tasks.forEach { task ->
                val (isCompleted, setCompleted) = remember { mutableStateOf(task.isCompleted) }

                DailyTaskItem(
                    iconId = task.iconId,
                    title = task.title,
                    description = task.description,
                    isCompleted = isCompleted,
                    showPlayButton = task.title == "Outdoor Workout",
                    showCameraIcon = task.title == "Progress Picture",
                    onPlayClick = {
                        if (task.title == "Outdoor Workout") {
                            navController.navigate("outdoorWorkout")
                        }
                    },
                    onCameraClick = { /* Handle camera click */ },
                    onToggle = { setCompleted(!isCompleted) }
                )
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OutdoorWorkoutScreen(navController: NavController) {
    val context = LocalContext.current
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-34.0, 151.0), 15f) // Configuração inicial
    }

    var isRunning by remember { mutableStateOf(false) }
    var pathPoints by remember { mutableStateOf(mutableListOf<LatLng>()) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var startTime by remember { mutableStateOf(0L) }
    var timerText by remember { mutableStateOf("00:00:00") }
    var distance by remember { mutableStateOf(0.0) }
    var pace by remember { mutableStateOf("00:00") }
    var calories by remember { mutableStateOf(0) }

    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    suspend fun updateLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                val newPoint = LatLng(it.latitude, it.longitude)

                // Atualiza a posição do usuário e adiciona o ponto ao trajeto
                userLocation = newPoint
                pathPoints.add(newPoint)

                // Move a câmera para a nova posição do usuário
                cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(newPoint, 15f))
            }
        }
    }

    LaunchedEffect(isRunning) {
        if (isRunning && locationPermissionState.status.isGranted) {
            startTime = System.currentTimeMillis()
            while (isRunning) {
                updateLocation()
                delay(1000L)
                timerText = calculateTimeElapsed(startTime)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = "Close"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Timer principal
            Text(
                text = timerText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = "MIN",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = String.format("%.2f", distance), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "KM", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = pace, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "PACE(MIN/KM)", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$calories", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "KCAL", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    if (pathPoints.isNotEmpty()) {
                        Polyline(
                            points = pathPoints,
                            color = Color.Red,
                            width = 5f
                        )
                    }

                    // Marcador para a localização atual do usuário
                    userLocation?.let {
                        val markerState = rememberMarkerState(position = it)
                        Marker(
                            state = markerState,
                            title = "Your Location",
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        isRunning = !isRunning
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.BottomCenter)
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.8f)),
                ) {
                    Icon(
                        painter = painterResource(id = if (isRunning) R.drawable.ic_stop else R.drawable.ic_flag),
                        contentDescription = if (isRunning) "Stop" else "Start",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
                    .clickable { navController.navigate("warmUp") }, // Navegação ao clicar
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_exercise),
                    contentDescription = "Pre-run warm up",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "Pre-run warm up", fontWeight = FontWeight.Bold)
                    Text(text = "Essential to prevent injuries", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        }
    }


fun calculateTimeElapsed(startTime: Long): String {
    val elapsedMillis = System.currentTimeMillis() - startTime
    val seconds = (elapsedMillis / 1000) % 60
    val minutes = (elapsedMillis / (1000 * 60) % 60)
    val hours = (elapsedMillis / (1000 * 60 * 60) % 24)
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
