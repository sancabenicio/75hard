package com.cmu.a75hard.views

import android.Manifest
import android.annotation.SuppressLint
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.model.DayData.DayData
import com.cmu.a75hard.model.DayData.DayDataDao
import com.cmu.a75hard.model.DayData.WorkoutData
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.isGranted
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OutdoorWorkoutScreen(navController: NavController, dayDataDao: DayDataDao, userId: Int, dayNumber: Int) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    // Estados
    var isRunning by remember { mutableStateOf(false) }
    var timerText by remember { mutableStateOf("00:00:00") }
    var elapsedMillis by remember { mutableStateOf(0L) }
    var distance by remember { mutableStateOf(0.0) }
    var pace by remember { mutableStateOf("00:00") }
    var calories by remember { mutableStateOf(0) }
    var maxSpeed by remember { mutableStateOf(0.0) }
    var lastLocation by remember { mutableStateOf<LatLng?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(39.5, -8.0), 6f)
    }

    val path = remember { mutableStateListOf<LatLng>() }
    val coroutineScope = rememberCoroutineScope()

    // Configuração do GPS
    val locationRequest = LocationRequest.create().apply {
        interval = 2000L
        fastestInterval = 1000L
        priority = Priority.PRIORITY_HIGH_ACCURACY
    }

    // Callback de localização
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.locations.forEach { location ->
                    if (location.latitude in -90.0..90.0 &&
                        location.longitude in -180.0..180.0 &&
                        location.accuracy <= 50
                    ) {
                        val newLocation = LatLng(location.latitude, location.longitude)

                        if (isRunning) {
                            path.add(newLocation)
                            if (lastLocation != null) {
                                val distanceBetween = calculateDistance(lastLocation!!, newLocation)
                                distance += distanceBetween
                                maxSpeed = maxOf(maxSpeed, location.speed.toDouble())
                                calories = (distance * 60).toInt()
                            }
                            lastLocation = newLocation
                        }

                        coroutineScope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(newLocation, 15f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Lógica para iniciar e atualizar o cronômetro
    LaunchedEffect(isRunning) {
        if (isRunning) {
            val startTime = System.currentTimeMillis() - elapsedMillis
            while (isRunning) {
                elapsedMillis = System.currentTimeMillis() - startTime
                timerText = calculateTimeElapsed(startTime)
                pace = if (distance > 0) calculatePace(elapsedMillis, distance) else "00:00"
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    // Solicitar permissão ao carregar a tela
    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // Iniciar atualizações de localização ao conceder permissão
    DisposableEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Outdoor Workout") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Temporizador
            Text(
                text = timerText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Estatísticas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = String.format("%.2f", distance), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "KM", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = pace, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Ritmo (min/km)", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$calories", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "KCAL", fontSize = 12.sp)
                }
            }

            // Mapa
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted),
                    uiSettings = MapUiSettings(myLocationButtonEnabled = true)
                ) {
                    if (path.isNotEmpty()) {
                        Polyline(points = path.toList())
                    }
                }

                // Botão de início/parada
                IconButton(
                    onClick = {
                        isRunning = !isRunning
                        if (!isRunning) {
                            // Salvar dados ao parar o treino
                            coroutineScope.launch {
                                saveWorkoutData(
                                    dayDataDao,
                                    userId,
                                    dayNumber,
                                    elapsedMillis,
                                    maxSpeed,
                                    pace,
                                    calories,
                                    distance
                                )
                            }
                        } else {
                            // Reiniciar o treino
                            path.clear()
                            distance = 0.0
                            calories = 0
                            maxSpeed = 0.0
                            elapsedMillis = 0L
                            lastLocation = null
                        }
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = if (isRunning) R.drawable.ic_stop else R.drawable.ic_flag),
                        contentDescription = if (isRunning) "Stop" else "Start",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

// Função para salvar os dados do treino no banco de dados
suspend fun saveWorkoutData(
    dayDataDao: DayDataDao,
    userId: Int,
    dayNumber: Int,
    duration: Long,
    maxSpeed: Double,
    pace: String,
    caloriesBurned: Int,
    distance: Double
) {
    val workoutData = WorkoutData(
        duration = calculateTimeElapsed(System.currentTimeMillis() - duration),
        maxSpeed = maxSpeed,
        pace = pace,
        caloriesBurned = caloriesBurned,
        distance = distance
    )
    val dayData = dayDataDao.getDayDataForUser(dayNumber, userId) ?: DayData(
        dayNumber = dayNumber,
        userId = userId
    )
    val updatedDayData = dayData.copy(outdoorWorkout = workoutData)
    dayDataDao.insertDayData(updatedDayData)
}


// Funções auxiliares
fun calculateTimeElapsed(startTime: Long): String {
    val elapsedMillis = System.currentTimeMillis() - startTime
    val seconds = (elapsedMillis / 1000) % 60
    val minutes = (elapsedMillis / (1000 * 60) % 60)
    val hours = (elapsedMillis / (1000 * 60 * 60) % 24)
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

fun calculateDistance(start: LatLng, end: LatLng): Float {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(
        start.latitude, start.longitude,
        end.latitude, end.longitude,
        results
    )
    return results[0] / 1000 // Retorna em KM
}

fun calculatePace(elapsedMillis: Long, distance: Double): String {
    val paceInSeconds = elapsedMillis / 1000 / distance
    val minutes = (paceInSeconds / 60).toInt()
    val seconds = (paceInSeconds % 60).toInt()
    return String.format("%02d:%02d", minutes, seconds)
}
