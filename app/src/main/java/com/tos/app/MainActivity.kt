package com.tos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tos.app.ui.screens.*
import com.tos.app.ui.theme.TOSTheme
import com.tos.app.viewmodel.GameViewModel
import com.tos.app.data.GameRepository
import com.tos.app.ui.components.DialogChallengeResult
import com.tos.app.ui.components.DialogEveningCheckup
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TOSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TOSApp()
                }
            }
        }
    }

    @Composable
    fun TOSApp() {
        val repository = remember { GameRepository(this) }
        val viewModel: GameViewModel = viewModel(
            factory = GameViewModel.Factory(repository)
        )

        val scope = rememberCoroutineScope()
        var isInitialized by remember { mutableStateOf(false) }
        var hasGame by remember { mutableStateOf(false) }

        var showModeSelection by remember { mutableStateOf(false) }
        var showBattle by remember { mutableStateOf(false) }
        var showVictory by remember { mutableStateOf(false) }
        var showDefeat by remember { mutableStateOf(false) }
        var showCustom by remember { mutableStateOf(false) }  // ← добавлено
        var wakeUpTime by remember { mutableStateOf("08:00") }
        var sleepTime by remember { mutableStateOf("23:00") }
        var showSleepSettings by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            hasGame = repository.hasActiveGame()
            isInitialized = true
            if (hasGame) {
                viewModel.loadGame()
                showBattle = true
            } else {
                showModeSelection = true
            }
        }

        val gameState by viewModel.gameState.collectAsState()
        val showChallengeDialog by viewModel.showChallengeDialog.collectAsState()
        val showEveningCheckup by viewModel.showEveningCheckup.collectAsState()
        val checkupStats by viewModel.checkupStats.collectAsState()

        LaunchedEffect(gameState) {
            if (gameState?.isVictory == true) {
                showVictory = true
                showBattle = false
            }
            if (gameState?.isDefeat == true) {
                showDefeat = true
                showBattle = false
            }
        }

        when {
            !isInitialized -> {
                CircularProgressIndicator()
            }
            showVictory -> VictoryScreen(
                totalDays = gameState?.currentDay ?: 0,
                totalWins = gameState?.totalWins ?: 0,
                totalFails = gameState?.totalFails ?: 0,
                onRestart = {
                    showVictory = false
                    showModeSelection = true
                    scope.launch {
                        viewModel.resetGame()
                    }
                }
            )
            showSleepSettings -> SleepTimeScreen { wake, sleep ->
                wakeUpTime = wake
                sleepTime = sleep
                showSleepSettings = false
                showModeSelection = true
            }

            showDefeat -> DefeatScreen(
                totalDays = gameState?.currentDay ?: 0,
                totalWins = gameState?.totalWins ?: 0,
                totalFails = gameState?.totalFails ?: 0,
                onRestart = {
                    showDefeat = false
                    showModeSelection = true
                    scope.launch {
                        viewModel.resetGame()
                    }
                }
            )
            showCustom -> CustomModeScreen(
                onBack = { showCustom = false },
                wakeUpTime = wakeUpTime,
                sleepTime = sleepTime
            )
            showModeSelection -> ModeSelectionScreen(
                onStartWarrior = { years, cigs ->
                    viewModel.startNewGame(years, cigs)
                    showModeSelection = false
                    showBattle = true
                },
                onStartStrategist = { _, _ ->
                    // Режим "Стратег" пока не реализован
                },
                onSelectCustom = { showCustom = true }  // ← добавлено
            )
            showBattle && gameState != null -> BattleScreen(
                viewModel = viewModel,
                onVictory = {
                    showVictory = true
                    showBattle = false
                },
                onDefeat = {
                    showDefeat = true
                    showBattle = false
                }
            )
        }

        if (showChallengeDialog) {
            DialogChallengeResult(
                onVictory = { viewModel.onChallengeResult(victory = true) },
                onDefeat = { viewModel.onChallengeResult(victory = false) },
                onCancel = { viewModel.onChallengeResult(victory = false) }
            )
        }

        if (showEveningCheckup) {
            DialogEveningCheckup(
                wins = checkupStats.wins,
                fails = checkupStats.fails,
                currentFieldSS = checkupStats.currentFieldSS,
                onConfirm = { cigarettes ->
                    viewModel.eveningCheckup(cigarettes)
                },
                onSkip = {
                    viewModel.skipEveningCheckup()
                }
            )
        }
    }
}