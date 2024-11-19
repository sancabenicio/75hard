package com.cmu.a75hard.views

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.cmu.a75hard.model.DayDataDao
import com.google.accompanist.permissions.isGranted

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OutdoorWorkoutScreen(navController: NavController, dayDataDao: DayDataDao) {
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    var isRunning by remember { mutableStateOf(false) }
    var timerText by remember { mutableStateOf("00:00:00") }
    var distance by remember { mutableStateOf(0.0) }
    var pace by remember { mutableStateOf("00:00") }
    var calories by remember { mutableStateOf(0) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-34.0, 151.0), 15f)
    }

    LaunchedEffect(isRunning) {
        if (isRunning && locationPermissionState.status.isGranted) {
            val startTime = System.currentTimeMillis()
            while (isRunning) {
                delay(1000L)
                timerText = calculateTimeElapsed(startTime)
            }
        } else if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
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
                    Text(text = "PACE(MIN/KM)", fontSize = 12.sp, color = Color.Gray)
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
                    cameraPositionState = cameraPositionState
                )
                IconButton(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color.Red, shape = CircleShape)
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
                    .clickable { navController.navigate("warmUp") },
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
