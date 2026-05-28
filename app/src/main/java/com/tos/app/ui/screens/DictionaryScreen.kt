package com.tos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StateCategory(
    val name: String,
    val items: List<String>,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(onBack: () -> Unit) {
    val categories = listOf(
        StateCategory(
            "Физиологические ощущения",
            listOf(
                "сухость во рту",
                "лёгкая нервозность в теле, внутреннее напряжение",
                "ощущение «недостатка» чего‑то привычного в организме",
                "возможно лёгкое головокружение или слабость",
                "усиление аппетита",
                "учащение пульса или лёгкое повышение давления",
                "желание совершить привычное действие — взять сигарету"
            ),
            Color(0xFF4CAF50)
        ),
        StateCategory(
            "Эмоциональные состояния",
            listOf(
                "раздражительность, вспыльчивость",
                "тревожность, беспокойство без явной причины",
                "чувство дискомфорта, «неуюта»",
                "нетерпение, желание поскорее «снять» это состояние",
                "подавленность или лёгкая апатия",
                "ощущение скуки или незаполненности паузы"
            ),
            Color(0xFFFF9800)
        ),
        StateCategory(
            "Когнитивные (мыслительные) проявления",
            listOf(
                "навязчивые мысли о сигарете: образы, запахи",
                "подсчёт времени с последней сигареты",
                "поиск «повода» покурить",
                "мысленное «проигрывание» сценария курения",
                "трудности с концентрацией внимания",
                "снижение продуктивности, отвлечение"
            ),
            Color(0xFF2196F3)
        ),
        StateCategory(
            "Ситуативные триггеры",
            listOf(
                "стресс, нервное напряжение, конфликт",
                "завершение какого‑либо действия",
                "общение с курящими людьми, вид других курящих",
                "привычные места или ситуации",
                "употребление кофе, алкоголя, еды",
                "скука, отсутствие занятий, пауза в делах",
                "усталость, желание «перезагрузиться»"
            ),
            Color(0xFF9C27B0)
        ),
        StateCategory(
            "Поведенческие реакции",
            listOf(
                "суетливость, невозможность усидеть на месте",
                "автоматические движения, имитирующие курение",
                "поиск сигарет, зажигалки",
                "стремление выйти на улицу или в курилку",
                "раздражение из‑за невозможности покурить"
            ),
            Color(0xFFE53935)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Словарь состояний") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(categories) { category ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = category.color.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = category.name,
                            fontSize = 18.sp,
                            color = category.color
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        category.items.forEach { item ->
                            Text(
                                text = "• $item",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}