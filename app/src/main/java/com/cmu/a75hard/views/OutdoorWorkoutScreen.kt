package com.cmu.a75hard.views

import android.Manifest
import android.annotation.SuppressLint
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import com.cmu.a75hard.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import com.google.accompanist.permissions.isGranted
import com.google.android.gms.location.*
import kotlinx.coroutines.launch
import android.location.Location
import com.cmu.a75hard.model.DayData
import com.cmu.a75hard.model.DayDataDao
import com.cmu.a75hard.model.WorkoutData
import com.google.android.gms.maps.CameraUpdateFactory
import kotlinx.coroutines.tasks.await



@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OutdoorWorkoutScreen(navController: NavController, dayDataDao: DayDataDao) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    var isRunning by remember { mutableStateOf(false) }
    var timerText by remember { mutableStateOf("00:00:00") }
    var distance by remember { mutableStateOf(0.0) }
    var pace by remember { mutableStateOf("00:00") }
    var calories by remember { mutableStateOf(0) }
    var startTime by remember { mutableStateOf<Long?>(null) }
    var maxSpeed by remember { mutableStateOf(0.0) }

    val cameraPositionState = rememberCameraPositionState()
    val path = remember { mutableStateListOf<LatLng>() }
    val scope = rememberCoroutineScope()

    val locationRequest = LocationRequest.create().apply {
        interval = 5000L
        fastestInterval = 2000L
        priority = Priority.PRIORITY_HIGH_ACCURACY
    }

    // Obter a localização atual do usuário ao abrir a tela
    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            try {
                val locationResult = fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
                if (locationResult != null) {
                    val latLng = LatLng(locationResult.latitude, locationResult.longitude)
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 15f)
                    // Log para depuração
                    android.util.Log.d("OutdoorWorkoutScreen", "Localização atual: ${latLng.latitude}, ${latLng.longitude}")
                } else {
                    // Se a localização for nula, informe o usuário ou tente novamente
                    android.util.Log.d("OutdoorWorkoutScreen", "Localização atual é nula.")
                }
            } catch (e: Exception) {
                // Tratar exceção
                android.util.Log.e("OutdoorWorkoutScreen", "Erro ao obter a localização atual", e)
            }
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val locations = locationResult.locations
                if (locations.isNotEmpty()) {
                    val latestLocation = locations.last()
                    val latLng = LatLng(latestLocation.latitude, latestLocation.longitude)
                    path.add(latLng)
                    // Atualiza a posição da câmera para a localização mais recente
                    scope.launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLng(latLng),
                            1_000
                        )
                    }

                    // Atualiza a distância
                    distance = calculateTotalDistance(path)

                    // Atualiza o ritmo
                    if (startTime != null && distance > 0) {
                        val elapsedMillis = System.currentTimeMillis() - startTime!!
                        val elapsedMinutes = elapsedMillis / (1000 * 60).toDouble()
                        val paceValue = elapsedMinutes / distance // minutos por km
                        val paceMinutes = paceValue.toInt()
                        val paceSeconds = ((paceValue - paceMinutes) * 60).toInt()
                        pace = String.format("%02d:%02d", paceMinutes, paceSeconds)
                    }

                    // Atualiza as calorias
                    val userWeight = 70.0 // Em kg, obtenha este valor dos dados do usuário
                    calories = (userWeight * distance * 1.036).toInt()

                    // Atualiza a velocidade máxima
                    val speed = latestLocation.speed * 3.6 // Converter m/s para km/h
                    if (speed > maxSpeed) {
                        maxSpeed = speed
                    }

                    // Log para depuração
                    android.util.Log.d("OutdoorWorkoutScreen", "Nova localização: ${latLng.latitude}, ${latLng.longitude}")
                }
            }
        }
    }

    LaunchedEffect(isRunning, locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            if (isRunning) {
                startTime = System.currentTimeMillis()
                // Inicia as atualizações de localização
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
                // Inicia o temporizador
                while (isRunning) {
                    delay(1000L)
                    timerText = calculateTimeElapsed(startTime!!)
                }
            } else if (!isRunning && startTime != null) {
                // Treino parado, salvar dados
                fusedLocationClient.removeLocationUpdates(locationCallback)
                // Cria uma instância de WorkoutData com os dados coletados
                val workoutData = WorkoutData(
                    duration = timerText,
                    maxSpeed = maxSpeed,
                    pace = pace,
                    caloriesBurned = calories,
                    distance = distance
                )
                // Salva os dados no banco de dados
                scope.launch {
                    saveWorkoutData(dayDataDao, workoutData)
                }
                // Limpa os dados
                startTime = null
            }
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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
            Text(text = timerText, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Text(text = "MIN", fontSize = 12.sp, color = Color.Gray)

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
                    Text(text = "RITMO (MIN/KM)", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$calories", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "KCAL", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted)
                ) {
                    if (path.isNotEmpty()) {
                        Polyline(
                            points = path.toList()
                        )
                    }
                }
                IconButton(
                    onClick = {
                        isRunning = !isRunning
                        if (!isRunning) {
                            // Treino parado, salvar dados
                            // A lógica de salvamento será tratada no LaunchedEffect acima
                        } else {
                            // Treino iniciado, limpar dados anteriores
                            path.clear()
                            distance = 0.0
                            pace = "00:00"
                            calories = 0
                            maxSpeed = 0.0
                            timerText = "00:00:00"
                        }
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color.Red, shape = CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = if (isRunning) R.drawable.ic_stop else R.drawable.ic_flag),
                        contentDescription = if (isRunning) "Parar" else "Iniciar",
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
                    .clickable { navController.navigate("warmUp") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_exercise),
                    contentDescription = "Aquecimento pré-corrida",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "Aquecimento pré-corrida", fontWeight = FontWeight.Bold)
                    Text(text = "Essencial para prevenir lesões", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

suspend fun saveWorkoutData(dayDataDao: DayDataDao, workoutData: WorkoutData) {
    // Obter o número do dia atual
    val dayNumber = getCurrentDayNumber()
    // Obter o registro existente ou criar um novo
    var dayData = dayDataDao.getDayData(dayNumber)
    if (dayData == null) {
        dayData = DayData(dayNumber = dayNumber)
    }
    // Atualizar o treino ao ar livre
    val updatedDayData = dayData.copy(outdoorWorkout = workoutData)
    // Inserir ou atualizar o registro no banco de dados
    dayDataDao.insertDayData(updatedDayData)
}

fun getCurrentDayNumber(): Int {
    // Implementar lógica para obter o número do dia atual do desafio
    // Por exemplo, calcular a diferença entre a data de início e a data atual
    // Aqui, vamos usar um valor fixo como exemplo
    return 1
}

fun calculateTimeElapsed(startTime: Long): String {
    val elapsedMillis = System.currentTimeMillis() - startTime
    val seconds = (elapsedMillis / 1000) % 60
    val minutes = (elapsedMillis / (1000 * 60) % 60)
    val hours = (elapsedMillis / (1000 * 60 * 60) % 24)
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

fun calculateTotalDistance(path: List<LatLng>): Double {
    var totalDistance = 0.0
    for (i in 0 until path.size - 1) {
        val start = path[i]
        val end = path[i + 1]
        val results = FloatArray(1)
        Location.distanceBetween(
            start.latitude, start.longitude,
            end.latitude, end.longitude,
            results
        )
        totalDistance += results[0]
    }
    return totalDistance / 1000.0 // Converter para quilômetros
}
