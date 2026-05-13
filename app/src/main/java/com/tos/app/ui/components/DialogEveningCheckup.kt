package com.tos.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun DialogEveningCheckup(
    wins: Int,
    fails: Int,
    currentFieldSS: Int,
    onConfirm: (Int) -> Unit,
    onSkip: () -> Unit
) {
    var cigarettes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onSkip) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📅 ИТОГИ ДНЯ", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Сколько сигарет выкурил на сегодня?")
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = cigarettes,
                    onValueChange = { cigarettes = it },
                    label = { Text("Количество") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "📊 В игре: Побед = $wins, Срывов = $fails",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("Поле СС сейчас = $currentFieldSS", style = MaterialTheme.typography.bodySmall)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "⚠️ Помни: Честность дает силу, а ложь ее забирает",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = {
                        val value = cigarettes.toIntOrNull() ?: 0
                        onConfirm(value)
                    }) {
                        Text("ПОДТВЕРДИТЬ")
                    }
                    Button(onClick = onSkip) {
                        Text("ОТМЕНИТЬ")
                    }
                }
            }
        }
    }
}