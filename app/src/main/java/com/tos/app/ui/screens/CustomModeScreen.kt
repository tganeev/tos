package com.tos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*
import com.tos.app.ui.screens.DayLogScreen

// ВАЖНО: НЕ объявляйте HourlyRecord здесь! Он уже есть в DayLogScreen.kt

data class CustomDayRecord(
    val date: Date,
    var cigarettesSmoked: Int = 0,
    var abstentions: Int = 0,
    var consciousnessChange: Int = 0,
    var habitChange: Int = 0,
    var asceticHours: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomModeScreen(
    onBack: () -> Unit,
    wakeUpTime: String = "08:00",
    sleepTime: String = "23:00"
) {
    // Состояния
    var consciousnessPower by remember { mutableStateOf(0) }
    var asceticPower by remember { mutableStateOf(48) }
    var habitPower by remember { mutableStateOf(0) }
    var smokingYears by remember { mutableStateOf(10) }
    var cigarettesPerDay by remember { mutableStateOf(13) }
    var smokingInterval by remember { mutableStateOf("1 час 30 минут") }

    var showAsceticDialog by remember { mutableStateOf(false) }
    var showDayLog by remember { mutableStateOf(false) }
    var showDictionary by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    // Обновление интервала
    LaunchedEffect(cigarettesPerDay, wakeUpTime, sleepTime) {
        val wakeHour = wakeUpTime.substringBefore(":").toInt()
        val sleepHour = sleepTime.substringBefore(":").toInt()
        val awakeHours = if (sleepHour > wakeHour) {
            sleepHour - wakeHour
        } else {
            (24 - wakeHour) + sleepHour
        }

        if (cigarettesPerDay > 0 && awakeHours > 0) {
            val intervalMinutes = (awakeHours * 60) / cigarettesPerDay
            val hours = intervalMinutes / 60
            val minutes = intervalMinutes % 60
            smokingInterval = when {
                hours > 0 && minutes > 0 -> "$hours час ${minutes} минут"
                hours > 0 -> "$hours час"
                else -> "$minutes минут"
            }
        } else {
            smokingInterval = "—"
        }
    }

    // Данные таблицы
    var records by remember {
        mutableStateOf(
            mutableListOf(
                CustomDayRecord(Date(2026, 4, 16), 0, 0, 0, 0, 24),
                CustomDayRecord(Date(2026, 4, 17), 0, 0, 0, 0, 24),
                CustomDayRecord(Date(2026, 4, 18), 13, 0, 5, 13, 2),
                CustomDayRecord(Date(2026, 4, 19), 14, -1, 0, 0, 0),
                CustomDayRecord(Date(2026, 4, 20), 5, 8, 0, 0, 0),
                CustomDayRecord(Date(2026, 4, 21), 3, 10, 0, 0, 0),
                CustomDayRecord(Date(2026, 4, 22), 1, 12, 0, 0, 0),
                CustomDayRecord(Date(2026, 4, 23), 23, -10, -5, 23, 6),
                CustomDayRecord(Date(2026, 4, 24), 6, 7, 0, 0, 0),
                CustomDayRecord(Date(2026, 4, 25), 0, 0, 0, 0, 16)
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Take Over Smoking — CUSTOM", fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { showDictionary = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Словарь")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ==================== ВЕРХНЯЯ ЧАСТЬ: ПОКАЗАТЕЛИ ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.4f)
                    .padding(12.dp)
            ) {
                // Первая панель
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Сила сознания", fontSize = 11.sp, color = Color.Gray)
                            Text("$consciousnessPower", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2A6BFF))
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Сила аскезы", fontSize = 11.sp, color = Color.Gray)
                            Text("$asceticPower часов", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Сила привычки", fontSize = 11.sp, color = Color.Gray)
                            Text("$habitPower", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Вторая панель: Стаж, Кол-во сигарет (кликабельно), Промежуток
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Стаж курения", fontSize = 11.sp, color = Color.Gray)
                            Text("$smokingYears лет", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        // КЛИКАБЕЛЬНОЕ "Кол-во сигарет"
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                showDayLog = true
                            }
                        ) {
                            Text("Кол-во сигарет", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                "$cigarettesPerDay",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Промежуток между курением", fontSize = 11.sp, color = Color.Gray)
                            Text(smokingInterval, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // ==================== СРЕДНЯЯ ЧАСТЬ: ТАБЛИЦА ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.45f)
                    .padding(horizontal = 12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        // Заголовки таблицы
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF2A2A2A))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Text("Date", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                            Text("Кол-во\nсигарет", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.9f))
                            Text("Кол-во\nвоздержаний", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(0.9f))
                            Text("Сила\nсознания", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2A6BFF), modifier = Modifier.weight(0.8f))
                            Text("Сила\nпривычки", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE53935), modifier = Modifier.weight(0.8f))
                            Text("Аскеза", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800), modifier = Modifier.weight(0.8f))
                        }

                        // Список записей
                        LazyColumn {
                            items(records) { record ->
                                // Кликабельная строка таблицы для выбора даты
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            // При клике на строку открываем DayLog для этой даты
                                            showDayLog = true
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(dateFormat.format(record.date), fontSize = 10.sp, color = Color.White, modifier = Modifier.weight(1f))
                                    Text(record.cigarettesSmoked.toString(), fontSize = 10.sp, color = Color.White, modifier = Modifier.weight(0.9f))
                                    Text(record.abstentions.toString(), fontSize = 10.sp, color = Color.White, modifier = Modifier.weight(0.9f))
                                    Text(
                                        if (record.consciousnessChange > 0) "+${record.consciousnessChange}" else record.consciousnessChange.toString(),
                                        fontSize = 10.sp,
                                        color = if (record.consciousnessChange > 0) Color(0xFF2A6BFF) else Color.Gray,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Text(
                                        if (record.habitChange > 0) "+${record.habitChange}" else record.habitChange.toString(),
                                        fontSize = 10.sp,
                                        color = if (record.habitChange > 0) Color(0xFFE53935) else Color.Gray,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Text(
                                        if (record.asceticHours > 0) "${record.asceticHours}ч" else "",
                                        fontSize = 10.sp,
                                        color = Color(0xFFFF9800),
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                                Divider(color = Color.Gray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            // ==================== НИЖНЯЯ ЧАСТЬ: КНОПКИ ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.15f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            // Логика нажатия "Покурить"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53935)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .padding(8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ПОКУРИТЬ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showAsceticDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF9800)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .padding(8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ВЗЯТЬ АСКЕЗУ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Диалог выбора аскезы
    if (showAsceticDialog) {
        AlertDialog(
            onDismissRequest = { showAsceticDialog = false },
            title = { Text("Взять аскезу") },
            text = { Text("Выберите продолжительность аскезы:") },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            asceticPower = 4
                            showAsceticDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) { Text("4 часа") }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            asceticPower = 8
                            showAsceticDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) { Text("8 часа") }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            asceticPower = 48
                            showAsceticDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) { Text("48 часов") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAsceticDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // ==================== DayLog ЭКРАН ====================
    if (showDayLog) {
        DayLogScreen(
            date = Date(), // текущая дата, можно передать выбранную дату из таблицы
            cigarettesPerDay = cigarettesPerDay,
            wakeUpTime = wakeUpTime,
            sleepTime = sleepTime,
            onBack = { showDayLog = false }
        )
    }

    // Словарь состояний
    if (showDictionary) {
        DictionaryScreen(onBack = { showDictionary = false })
    }
}