package com.tos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tos.app.model.ArmyMatrix
import com.tos.app.model.ChallengeTimer
import com.tos.app.ui.components.ArmyMatrixView
import com.tos.app.ui.components.ReserveView
import com.tos.app.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattleScreen(
    viewModel: GameViewModel,
    onVictory: () -> Unit,
    onDefeat: () -> Unit
) {
    val gameState by viewModel.gameState.collectAsState()
    var timer by remember { mutableStateOf<ChallengeTimer?>(null) }
    var timerActive by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableStateOf(0) }
    var advice by remember { mutableStateOf("") }

    val currentState = gameState

    LaunchedEffect(currentState?.isVictory, currentState?.isDefeat) {
        if (currentState?.isVictory == true) onVictory()
        if (currentState?.isDefeat == true) onDefeat()
    }

    val daysUntilVictory = remember(currentState) {
        if (currentState != null && currentState.reserveSP > 0) {
            val n = currentState.cigarettesPerDay.toDouble()
            val days = (currentState.reserveSP / n).toInt()
            days.coerceAtLeast(1)
        } else {
            0
        }
    }

    if (currentState == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Take Over Smoking",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Режим: ВОИН",
                            fontSize = 16.sp,
                            color = Color(0xFFFF9800)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ДЕНЬ
            Text(
                text = "ДЕНЬ ${currentState.currentDay}",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            // Оставшиеся дни до победы
            if (daysUntilVictory > 0 && currentState.reserveSPMax != currentState.reserveSP) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⏳ До победы ~ $daysUntilVictory дней",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Уровни генералов
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "⭐ Уровень СС: ${currentState.levelSS}",
                    fontSize = 14.sp,
                    color = Color(0xFF2A6BFF)
                )
                Text(
                    text = "⭐ Уровень СП: ${currentState.levelSP}",
                    fontSize = 14.sp,
                    color = Color(0xFFE53935)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Матрицы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ArmyMatrixView(
                    title = "СС (СИНИЕ)",
                    matrix = ArmyMatrix(
                        currentState.cigarettesPerDay,
                        currentState.fieldSS
                    ),
                    color = Color(0xFF2A6BFF)
                )

                ArmyMatrixView(
                    title = "СП (КРАСНЫЕ)",
                    matrix = ArmyMatrix(
                        currentState.cigarettesPerDay,
                        currentState.fieldSP
                    ),
                    color = Color(0xFFE53935)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Резервы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ReserveView(
                    title = "Резерв СС",
                    current = currentState.reserveSS.toInt(),
                    max = 999,
                    color = Color(0xFF2A6BFF)
                )
                ReserveView(
                    title = "Резерв СП",
                    current = currentState.reserveSP.toInt(),
                    max = currentState.reserveSPMax.toInt(),
                    color = Color(0xFFE53935)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Кнопка вызова
            if (!timerActive) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "появилось желание покурить?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val totalSecs = currentState.getChallengeTimeSeconds()
                            remainingSeconds = totalSecs
                            advice = ChallengeTimer.getAdvice()
                            timerActive = true
                            timer = ChallengeTimer().apply {
                                start(totalSecs)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("БРОСИТЬ ВЫЗОВ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⏰ ВЫЗОВ АКТИВЕН", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                        LaunchedEffect(timer) {
                            while (timerActive && remainingSeconds > 0) {
                                delay(1000)
                                remainingSeconds--
                                if (remainingSeconds <= 0) {
                                    timerActive = false
                                    viewModel.onChallengeResult(victory = true)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            String.format("%02d:%02d:%02d", remainingSeconds / 3600, (remainingSeconds % 3600) / 60, remainingSeconds % 60),
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(advice, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                timer?.stop()
                                timerActive = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text("ОТМЕНИТЬ ВЫЗОВ")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "📊 Побед: ${currentState.winsToday}  |  Поражений: ${currentState.failsToday}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}