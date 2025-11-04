package com.example.mojoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                HomeScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {
    var screen by remember { mutableStateOf("home") }

    when (screen) {
        "home" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "Welcome to Mojo App!", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = { screen = "meditation" }) { Text("Start Meditation Timer") }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { screen = "mood" }) { Text("Track Your Mood") }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { screen = "history" }) { Text("View Mood History") }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { screen = "journal" }) { Text("Write Journal") }
            }
        }

        "meditation" -> MeditationScreen(onBack = { screen = "home" })
        "mood" -> MoodTrackerScreen(onBack = { screen = "home" })
        "history" -> MoodHistoryScreen(onBack = { screen = "home" })
        "journal" -> JournalScreen(onBack = { screen = "home" })
    }
}

@Composable
fun MeditationScreen(onBack: () -> Unit) {
    var meditationTime by remember { mutableStateOf(300) } // default 5 mins
    var timeLeft by remember { mutableStateOf(meditationTime) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        if (timeLeft == 0) isRunning = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🧘 Meditation Timer", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Set Time: ${meditationTime / 60} min ${meditationTime % 60} sec",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Slider(
            value = meditationTime.toFloat(),
            onValueChange = {
                meditationTime = it.toInt()
                if (!isRunning) timeLeft = meditationTime
            },
            valueRange = 10f..3600f, // 10 seconds → 60 minutes
            steps = 59
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Time Left: ${timeLeft / 60}m ${timeLeft % 60}s",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { isRunning = !isRunning }) {
                Text(if (isRunning) "Pause" else "Start")
            }
            Button(onClick = {
                isRunning = false
                timeLeft = meditationTime
            }) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onBack() }) { Text("Back to Home") }
    }
}

@Composable
fun MoodTrackerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { MoodDatabase.getDatabase(context) }
    val dao = db.moodDao()
    val scope = rememberCoroutineScope()
    var selectedMood by remember { mutableStateOf("Neutral") }
    var selectedEmoji by remember { mutableStateOf("🙂") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("How are you feeling today?", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(32.dp))
        Text(selectedEmoji, style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("😄", "🙂", "😐", "😔", "😢").forEach { emoji ->
                Button(onClick = {
                    selectedEmoji = emoji
                    selectedMood = when (emoji) {
                        "😄" -> "Happy"
                        "🙂" -> "Good"
                        "😐" -> "Neutral"
                        "😔" -> "Sad"
                        "😢" -> "Very Sad"
                        else -> "Neutral"
                    }
                    scope.launch {
                        dao.insertMood(Mood(mood = selectedMood, emoji = selectedEmoji))
                    }
                }) { Text(emoji) }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onBack() }) { Text("Back to Home") }
    }
}

@Composable
fun MoodHistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { MoodDatabase.getDatabase(context) }
    val dao = db.moodDao()
    val moods by dao.getAllMoods().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🧾 Mood History", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        if (moods.isEmpty()) {
            Text("No moods tracked yet.")
        } else {
            moods.forEach { mood ->
                Text("${mood.emoji} ${mood.mood} - " +
                        SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault())
                            .format(Date(mood.timestamp))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onBack() }) { Text("Back to Home") }
    }
}

@Composable
fun JournalScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { JournalDatabase.getDatabase(context) }
    val dao = db.journalDao()
    val scope = rememberCoroutineScope()

    var journalText by remember { mutableStateOf("") }
    val journals by dao.getAllJournals().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📖 Daily Journal", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        BasicTextField(
            value = journalText,
            onValueChange = { journalText = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(8.dp),
            textStyle = TextStyle(fontSize = 18.sp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (journalText.isNotBlank()) {
                scope.launch {
                    dao.insertJournal(Journal(entryText = journalText))
                    journalText = ""
                }
            }
        }) {
            Text("Save Entry")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("📝 Previous Entries:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(8.dp)
        ) {
            items(journals.reversed()) { entry ->
                Text(
                    "${SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))}\n${entry.entryText}"
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        Button(onClick = { onBack() }) { Text("Back to Home") }
    }
}
