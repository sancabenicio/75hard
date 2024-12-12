package com.cmu.a75hard.views

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.cmu.a75hard.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalContext
import com.cmu.a75hard.model.DayDataDao
import com.google.accompanist.permissions.isGranted
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch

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

    val closeStr = stringResource(R.string.close)
    val minStr = stringResource(R.string.min_label)
    val kmStr = stringResource(R.string.km_label)
    val paceStr = stringResource(R.string.pace_min_km_label)
    val kcalStr = stringResource(R.string.kcal_label)
    val stopStr = stringResource(R.string.stop_label)
    val startStr = stringResource(R.string.start_label)
    val preRunWarmupStr = stringResource(R.string.pre_run_warmup)
    val preventInjuryStr = stringResource(R.string.prevent_injury)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = closeStr,
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
            Text(
                text = minStr,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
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
                    Text(
                        text = String.format("%.2f", distance),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = kmStr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = paceStr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$calories",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = kcalStr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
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
                            // Treino parado, salvar dados se necessário
                        } else {
                            // Treino iniciado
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
                        .background(
                            MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        painter = painterResource(id = if (isRunning) R.drawable.ic_stop else R.drawable.ic_flag),
                        contentDescription = if (isRunning) stopStr else startStr,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
                    .clickable { navController.navigate("warmUp") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_exercise),
                    contentDescription = preRunWarmupStr,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = preRunWarmupStr,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = preventInjuryStr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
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
