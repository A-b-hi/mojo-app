package com.example.mojoapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun MeditationScreen() {
    var selectedTime by remember { mutableStateOf(60) } // user-selected time (seconds)
    var timeLeft by remember { mutableStateOf(selectedTime) }
    var isRunning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🧘 Meditation Timer",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Duration selector
        Text(text = "Select duration: $selectedTime sec")
        Slider(
            value = selectedTime.toFloat(),
            onValueChange = { selectedTime = it.toInt() },
            valueRange = 30f..3600f, // 30 sec – 60 min
            steps = 20,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "$timeLeft seconds left",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            if (!isRunning) timeLeft = selectedTime
            isRunning = !isRunning
        }) {
            Text(if (isRunning) "Pause" else "Start")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            isRunning = false
            timeLeft = selectedTime
        }) {
            Text("Reset")
        }
    }

    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        if (timeLeft == 0) isRunning = false
    }
}
