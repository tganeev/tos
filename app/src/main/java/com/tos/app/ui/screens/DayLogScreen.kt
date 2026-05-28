package com.tos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*

data class HourlyRecord(
    val hour: Int,
    var event: String = "",
    var status: String = "Не подтверждено",
    var physical: String = "",
    var emotional: String = "",
    var cognitive: String = "",
    var triggers: String = "",
    var behavioral: String = "",
    var cigarettesSmokedInPeriod: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayLogScreen(
    date: Date,
    cigarettesPerDay: Int,
    wakeUpTime: String,
    sleepTime: String,
    onBack: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    // Расчёт часов бодрствования
    val wakeUpHour = wakeUpTime.substringBefore(":").toInt()
    val sleepHour = sleepTime.substringBefore(":").toInt()
    val awakeHours = if (sleepHour > wakeUpHour) {
        sleepHour - wakeUpHour
    } else {
        (24 - wakeUpHour) + sleepHour
    }

    // Количество сигарет в час
    val cigarettesPerHour = cigarettesPerDay.toFloat() / awakeHours

    // Автоматическое заполнение событий
    var currentCigaretteCount = 0f

    val hours = remember {
        mutableStateListOf<HourlyRecord>().apply {
            for (hour in 0..23) {
                var event = ""
                var cigarettesInPeriod = 0

                if (hour >= wakeUpHour && hour < sleepHour) {
                    currentCigaretteCount += cigarettesPerHour
                    cigarettesInPeriod = currentCigaretteCount.toInt()
                    currentCigaretteCount -= cigarettesInPeriod

                    if (cigarettesInPeriod > 0) {
                        event = cigarettesInPeriod.toString()
                    } else if (cigarettesInPeriod == 0 && hour == wakeUpHour) {
                        event = "0"
                    } else {
                        event = ""
                    }
                } else {
                    event = "Сон"
                    cigarettesInPeriod = 0
                }

                add(HourlyRecord(
                    hour = hour,
                    event = event,
                    cigarettesSmokedInPeriod = cigarettesInPeriod
                ))
            }
        }
    }

    var selectedRecordIndex by remember { mutableStateOf<Int?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var eventRecordIndex by remember { mutableStateOf<Int?>(null) }
    var confirmRecordIndex by remember { mutableStateOf<Int?>(null) }

    // Ширина статических колонок (Time, Событие, Статус)
    val staticColumnWidths = listOf<Dp>(50.dp, 100.dp, 60.dp)
    val staticTotalWidth = staticColumnWidths[0] + staticColumnWidths[1] + staticColumnWidths[2]

    // Ширина динамических колонок
    val dynamicColumnWidths = listOf<Dp>(140.dp, 140.dp, 140.dp, 140.dp, 140.dp)
    val dynamicTotalWidth = dynamicColumnWidths[0] + dynamicColumnWidths[1] +
            dynamicColumnWidths[2] + dynamicColumnWidths[3] +
            dynamicColumnWidths[4]

    // ScrollState для синхронизации прокрутки заголовков и строк
    val scrollState = rememberScrollState()

    val physicalOptions = listOf(
        "сухость во рту",
        "лёгкая нервозность в теле",
        "ощущение недостатка привычного",
        "лёгкое головокружение",
        "усиление аппетита",
        "учащение пульса",
        "желание взять сигарету"
    )

    val emotionalOptions = listOf(
        "раздражительность, вспыльчивость",
        "тревожность, беспокойство",
        "чувство дискомфорта",
        "нетерпение",
        "подавленность или апатия",
        "ощущение скуки"
    )

    val cognitiveOptions = listOf(
        "навязчивые мысли о сигарете",
        "подсчёт времени с последней сигареты",
        "поиск повода покурить",
        "мысленное проигрывание сценария",
        "трудности с концентрацией",
        "снижение продуктивности"
    )

    val triggersOptions = listOf(
        "стресс, нервное напряжение",
        "завершение действия",
        "общение с курящими",
        "привычные места",
        "кофе, алкоголь, еда",
        "скука, пауза",
        "усталость"
    )

    val behavioralOptions = listOf(
        "суетливость",
        "автоматические движения",
        "поиск сигарет",
        "стремление выйти на улицу",
        "раздражение"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Дневник: ${dateFormat.format(date)}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ==================== ФИКСИРОВАННЫЕ ЗАГОЛОВКИ ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2A2A2A))
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.width(staticTotalWidth), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(staticColumnWidths[0]), contentAlignment = Alignment.Center) {
                        Text("Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(modifier = Modifier.width(staticColumnWidths[1]), contentAlignment = Alignment.Center) {
                        Text("Событие", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(modifier = Modifier.width(staticColumnWidths[2]), contentAlignment = Alignment.Center) {
                        Text("Статус", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .width(dynamicTotalWidth),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(dynamicColumnWidths[0]), contentAlignment = Alignment.Center) {
                        Text("Физиологические", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    }
                    Box(modifier = Modifier.width(dynamicColumnWidths[1]), contentAlignment = Alignment.Center) {
                        Text("Эмоциональные", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                    }
                    Box(modifier = Modifier.width(dynamicColumnWidths[2]), contentAlignment = Alignment.Center) {
                        Text("Когнитивные", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
                    }
                    Box(modifier = Modifier.width(dynamicColumnWidths[3]), contentAlignment = Alignment.Center) {
                        Text("Триггеры", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9C27B0))
                    }
                    Box(modifier = Modifier.width(dynamicColumnWidths[4]), contentAlignment = Alignment.Center) {
                        Text("Поведенческие", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                    }
                }
            }

            // ==================== ПРОКРУЧИВАЕМЫЕ СТРОКИ ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                hours.forEachIndexed { index, record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Статические колонки
                        Row(
                            modifier = Modifier.width(staticTotalWidth),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Time
                            Box(
                                modifier = Modifier.width(staticColumnWidths[0]),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${record.hour}:00", fontSize = 12.sp, color = Color.White)
                            }

                            // Событие (кликабельное)
                            Box(
                                modifier = Modifier
                                    .width(staticColumnWidths[1])
                                    .clickable {
                                        eventRecordIndex = index
                                        showEventDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    when {
                                        record.event == "Сон" -> "😴 Сон"
                                        record.event == "Аскеза" -> "🙏 Аскеза"
                                        record.event.isNotEmpty() && record.event.toIntOrNull() != null -> "🚬 ${record.event}"
                                        else -> "—"
                                    },
                                    fontSize = 12.sp,
                                    color = when {
                                        record.event == "Сон" -> Color.Gray
                                        record.event == "Аскеза" -> Color(0xFF9C27B0)
                                        record.event.toIntOrNull() != null && record.event.toInt() > 0 -> Color(0xFFFF9800)
                                        else -> Color.Gray
                                    }
                                )
                            }

                            // Статус (эмодзи, кликабельный) - жёлтый знак вопроса
                            Box(
                                modifier = Modifier
                                    .width(staticColumnWidths[2])
                                    .clickable {
                                        confirmRecordIndex = index
                                        showConfirmDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (record.status == "Подтверждено") {
                                    Text("✅", fontSize = 18.sp)
                                } else {
                                    Text("❓", fontSize = 18.sp, color = Color(0xFFFFC107))
                                }
                            }
                        }

                        // Динамические колонки
                        Row(
                            modifier = Modifier
                                .horizontalScroll(scrollState)
                                .width(dynamicTotalWidth)
                                .clickable {
                                    selectedRecordIndex = index
                                    showEditDialog = true
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(dynamicColumnWidths[0]), contentAlignment = Alignment.Center) {
                                Text(record.physical.ifEmpty { "—" }, fontSize = 11.sp, color = Color(0xFF4CAF50))
                            }
                            Box(modifier = Modifier.width(dynamicColumnWidths[1]), contentAlignment = Alignment.Center) {
                                Text(record.emotional.ifEmpty { "—" }, fontSize = 11.sp, color = Color(0xFFFF9800))
                            }
                            Box(modifier = Modifier.width(dynamicColumnWidths[2]), contentAlignment = Alignment.Center) {
                                Text(record.cognitive.ifEmpty { "—" }, fontSize = 11.sp, color = Color(0xFF2196F3))
                            }
                            Box(modifier = Modifier.width(dynamicColumnWidths[3]), contentAlignment = Alignment.Center) {
                                Text(record.triggers.ifEmpty { "—" }, fontSize = 11.sp, color = Color(0xFF9C27B0))
                            }
                            Box(modifier = Modifier.width(dynamicColumnWidths[4]), contentAlignment = Alignment.Center) {
                                Text(record.behavioral.ifEmpty { "—" }, fontSize = 11.sp, color = Color(0xFFE53935))
                            }
                        }
                    }
                    Divider(color = Color.Gray.copy(alpha = 0.3f), thickness = 0.5.dp)
                }
            }
        }
    }

    // Диалог выбора события (кол-во сигарет или Аскеза)
    if (showEventDialog && eventRecordIndex != null) {
        var inputCigarettes by remember { mutableStateOf("") }
        val record = hours[eventRecordIndex!!]

        AlertDialog(
            onDismissRequest = { showEventDialog = false },
            title = { Text("Выбор события") },
            text = {
                Column {
                    Text("Выберите действие для периода ${record.hour}:00")
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            hours[eventRecordIndex!!] = hours[eventRecordIndex!!].copy(
                                event = "Аскеза"
                            )
                            showEventDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🙏 Аскеза")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Или", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = inputCigarettes,
                        onValueChange = { inputCigarettes = it },
                        label = { Text("Количество сигарет") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = inputCigarettes.toIntOrNull()
                        if (count != null && count > 0) {
                            hours[eventRecordIndex!!] = hours[eventRecordIndex!!].copy(
                                event = count.toString()
                            )
                        }
                        showEventDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Установить")
                }
            },
            dismissButton = {
                Button(onClick = { showEventDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Диалог подтверждения статуса
    if (showConfirmDialog && confirmRecordIndex != null) {
        val record = hours[confirmRecordIndex!!]
        val eventText = when {
            record.event == "Сон" -> "спали"
            record.event == "Аскеза" -> "соблюдали аскезу"
            record.event.isNotEmpty() && record.event.toIntOrNull() != null -> "выкурили ${record.event} сигарет(ы)"
            else -> "не было желания покурить"
        }

        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Подтверждение") },
            text = { Text("Подтвердить, что вы $eventText в период ${record.hour}:00?") },
            confirmButton = {
                Button(
                    onClick = {
                        hours[confirmRecordIndex!!] = hours[confirmRecordIndex!!].copy(
                            status = "Подтверждено"
                        )
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Да")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showConfirmDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Нет")
                }
            }
        )
    }

    // Диалог редактирования записи (выбор состояний)
    if (showEditDialog && selectedRecordIndex != null) {
        val currentRecord = hours[selectedRecordIndex!!]
        var localPhysical by remember { mutableStateOf(currentRecord.physical) }
        var localEmotional by remember { mutableStateOf(currentRecord.emotional) }
        var localCognitive by remember { mutableStateOf(currentRecord.cognitive) }
        var localTriggers by remember { mutableStateOf(currentRecord.triggers) }
        var localBehavioral by remember { mutableStateOf(currentRecord.behavioral) }

        Dialog(onDismissRequest = { showEditDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "${currentRecord.hour}:00 — Выбор состояний",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DropdownMenuField(
                        label = "Физиологические ощущения",
                        options = physicalOptions,
                        selectedValue = localPhysical,
                        onValueSelected = { localPhysical = it }
                    )

                    DropdownMenuField(
                        label = "Эмоциональные состояния",
                        options = emotionalOptions,
                        selectedValue = localEmotional,
                        onValueSelected = { localEmotional = it }
                    )

                    DropdownMenuField(
                        label = "Когнитивные проявления",
                        options = cognitiveOptions,
                        selectedValue = localCognitive,
                        onValueSelected = { localCognitive = it }
                    )

                    DropdownMenuField(
                        label = "Ситуативные триггеры",
                        options = triggersOptions,
                        selectedValue = localTriggers,
                        onValueSelected = { localTriggers = it }
                    )

                    DropdownMenuField(
                        label = "Поведенческие реакции",
                        options = behavioralOptions,
                        selectedValue = localBehavioral,
                        onValueSelected = { localBehavioral = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(onClick = { showEditDialog = false }) {
                            Text("Отмена")
                        }
                        Button(
                            onClick = {
                                val index = selectedRecordIndex!!
                                hours[index] = hours[index].copy(
                                    physical = localPhysical,
                                    emotional = localEmotional,
                                    cognitive = localCognitive,
                                    triggers = localTriggers,
                                    behavioral = localBehavioral
                                )
                                showEditDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                        ) {
                            Text("Сохранить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownMenuField(
    label: String,
    options: List<String>,
    selectedValue: String,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Text("▼", fontSize = 16.sp, color = Color.Gray)
                }
            },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 13.sp) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}