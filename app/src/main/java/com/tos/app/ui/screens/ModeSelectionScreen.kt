package com.tos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun SleepTimeScreen(
    onComplete: (wakeUpTime: String, sleepTime: String) -> Unit
) {
    var wakeUpTime by remember { mutableStateOf("08:00") }
    var sleepTime by remember { mutableStateOf("23:00") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Настройки режима дня", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        // Время подъёма
        Text("Время подъёма", fontSize = 16.sp)
        OutlinedTextField(
            value = wakeUpTime,
            onValueChange = { wakeUpTime = it },
            label = { Text("ЧЧ:ММ") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Время отбоя
        Text("Время отбоя", fontSize = 16.sp)
        OutlinedTextField(
            value = sleepTime,
            onValueChange = { sleepTime = it },
            label = { Text("ЧЧ:ММ") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { onComplete(wakeUpTime, sleepTime) }) {
            Text("ПРОДОЛЖИТЬ")
        }
    }
}

@Composable
fun ModeSelectionScreen(
    onStartWarrior: (smokingYears: Int, cigarettesPerDay: Int) -> Unit,
    onStartStrategist: (smokingYears: Int, cigarettesPerDay: Int) -> Unit,
    onSelectCustom: () -> Unit
) {
    var smokingYears by remember { mutableStateOf("") }
    var cigarettesPerDay by remember { mutableStateOf("") }
    var showWarriorDetails by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок
        Text(
            text = "Take Over Smoking",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Введите данные и выберите режим",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Поля ввода
        OutlinedTextField(
            value = smokingYears,
            onValueChange = { smokingYears = it },
            label = { Text("Стаж курения (лет)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cigarettesPerDay,
            onValueChange = { cigarettesPerDay = it },
            label = { Text("Сигарет в сутки сейчас") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // ==================== РЕЖИМ "ВОИН" ====================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚔️ ВОИН",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF9800)
                    )

                    TextButton(onClick = { showWarriorDetails = true }) {
                        Text("Подробнее", color = Color(0xFFFF9800))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Сражение до победы. Нет ограничений по дням. " +
                            "Твоя стойкость против резервов привычки.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        Button(
            onClick = {
                val years = smokingYears.toIntOrNull()
                val cigs = cigarettesPerDay.toIntOrNull()
                if (years != null && cigs != null && years > 0 && cigs > 0) {
                    onStartWarrior(years, cigs)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF9800)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "ВСТУПИТЬ В БОЙ",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==================== РЕЖИМ "CUSTOM" ====================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "🔧 CUSTOM",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9C27B0)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Полный контроль. Статистика, аскезы, дневник.",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }

        Button(
            onClick = onSelectCustom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "НАСТРОИТЬ",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Диалог с подробным описанием режима "ВОИН"
        if (showWarriorDetails) {
            Dialog(onDismissRequest = { showWarriorDetails = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E1E1E)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "⚔️ ВОИН — подробное описание",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Режим честного боя. Ты не обязан бросать мгновенно — " +
                                    "ты сражаешься до тех пор, пока у тебя есть армия.",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Как это работает:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )

                        Text(
                            text = "• У тебя есть армия Сила Сознания (синие) и армия Сила Привычки (красные)\n" +
                                    "• Каждый раз, когда ты побеждаешь желание — красные теряют солдата\n" +
                                    "• Каждый раз, когда срываешься — синие теряют солдата\n" +
                                    "• У красных есть огромный резерв — в зависимости от стажа курения\n" +
                                    "• У синих резерва нет — его нужно зарабатывать через победы",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Битва продолжается, ПОКА:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )

                        Text(
                            text = "• Ты не уничтожишь ВСЮ армию противника — ПОБЕДА\n" +
                                    "• Или твоя армия не будет полностью разбита — ПОРАЖЕНИЕ",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Нет жёстких сроков. Только твоя стойкость и сила воли.\n" +
                                    "Каждый день — новое сражение. Каждая победа приближает тебя к свободе.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showWarriorDetails = false },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF9800)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ЗАКРЫТЬ")
                        }
                    }
                }
            }
        }
    }
}