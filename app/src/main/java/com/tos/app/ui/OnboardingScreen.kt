package com.tos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tos.app.viewmodel.GameViewModel

@Composable
fun OnboardingScreen(
    viewModel: GameViewModel,
    onStart: () -> Unit
) {
    var smokingYears by remember { mutableStateOf("") }
    var cigarettesPerDay by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    var timeMinutes by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "TOS",
            fontSize = 42.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Take Over Smoking",
            fontSize = 32.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Режим «ВОИН»", fontSize = 18.sp)

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = smokingYears,
            onValueChange = { smokingYears = it },
            label = { Text("Стаж курения (лет)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cigarettesPerDay,
            onValueChange = { cigarettesPerDay = it },
            label = { Text("Сигарет в сутки сейчас") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val years = smokingYears.toIntOrNull()
                val cigs = cigarettesPerDay.toIntOrNull()
                if (years != null && cigs != null && years > 0 && cigs > 0) {
                    timeMinutes = ((18.0 / cigs) * 60).toInt()
                    showInfo = true
                    viewModel.startNewGame(years, cigs)
                    onStart()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЧАТЬ БИТВУ", fontSize = 18.sp)
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("О механике вызова") },
            text = {
                Text(
                    "Время на борьбу с желанием: $timeMinutes минут\n\n" +
                            "Чем больше вы курите в день, тем меньше времени на размышление."
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text("ПОНЯЛ")
                }
            }
        )
    }
}