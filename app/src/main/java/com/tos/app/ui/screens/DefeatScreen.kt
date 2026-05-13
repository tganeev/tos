package com.tos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DefeatScreen(
    totalDays: Int,
    totalWins: Int,
    totalFails: Int,
    onRestart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("💀 ПОРАЖЕНИЕ 💀", fontSize = 32.sp, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Армия сознания разбита...", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("СТАТИСТИКА", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Дней продержался: $totalDays")
                Text("Всего побед: $totalWins")
                Text("Всего срывов: $totalFails")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onRestart) {
            Text("РЕВАНШ")
        }
    }
}