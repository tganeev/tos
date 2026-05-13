package com.tos.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tos.app.data.GameRepository
import com.tos.app.model.GameState
import com.tos.app.utils.TimeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _showChallengeDialog = MutableStateFlow(false)
    val showChallengeDialog: StateFlow<Boolean> = _showChallengeDialog.asStateFlow()

    private val _showEveningCheckup = MutableStateFlow(false)
    val showEveningCheckup: StateFlow<Boolean> = _showEveningCheckup.asStateFlow()

    private val _checkupStats = MutableStateFlow(CheckupStats(0, 0, 0))
    val checkupStats: StateFlow<CheckupStats> = _checkupStats.asStateFlow()

    data class CheckupStats(
        val wins: Int,
        val fails: Int,
        val currentFieldSS: Int
    )

    init {
        viewModelScope.launch {
            repository.loadGameFlow().collect { game ->
                game?.let {
                    checkAndRegenerate(it)
                }
                _gameState.value = game
            }
        }
    }

    fun startNewGame(smokingYears: Int, cigarettesPerDay: Int) {
        viewModelScope.launch {
            val newGame = repository.newGame(smokingYears, cigarettesPerDay)
            repository.saveGame(newGame)
            _gameState.value = newGame
        }
    }

    fun loadGame() {
        viewModelScope.launch {
            val game = repository.loadGame()
            game?.let {
                checkAndRegenerate(it)
                _gameState.value = it
            }
        }
    }

    fun startChallenge() {
        _showChallengeDialog.value = false
        // Симуляция таймера — в реальности таймер запускается в UI
    }

    fun onChallengeResult(victory: Boolean) {
        val state = _gameState.value ?: return

        val delta = (state.levelSS - state.levelSP).coerceAtLeast(0)

        val newState = if (victory) {
            state.copy(
                fieldSP = (state.fieldSP - 1).coerceAtLeast(0),
                reserveSS = state.reserveSS + (1 + delta),
                levelSS = state.levelSS + 1,
                winsToday = state.winsToday + 1,
                totalWins = state.totalWins + 1
            )
        } else {
            state.copy(
                fieldSS = (state.fieldSS - 1).coerceAtLeast(0),
                levelSP = state.levelSP + 1,
                failsToday = state.failsToday + 1,
                totalFails = state.totalFails + 1
            )
        }

        _gameState.value = newState
        viewModelScope.launch {
            repository.saveGame(newState)
        }
        _showChallengeDialog.value = false
    }

    fun eveningCheckup(cigarettesClaimed: Int) {
        val state = _gameState.value ?: return

        val fails = state.failsToday
        val newReserveSP = when {
            cigarettesClaimed == fails -> state.reserveSP
            cigarettesClaimed > fails -> {
                (state.reserveSP - (cigarettesClaimed - fails) * 2.0).coerceAtLeast(0.0)
            }
            else -> {
                state.reserveSP + (fails - cigarettesClaimed).toDouble()
            }
        }

        val newState = state.copy(
            reserveSP = newReserveSP,
            lastCheckupDate = System.currentTimeMillis()
        )

        _gameState.value = newState
        viewModelScope.launch {
            repository.saveGame(newState)
        }
        _showEveningCheckup.value = false
    }

    fun skipEveningCheckup() {
        val state = _gameState.value ?: return

        val penalty = (state.winsToday - state.fieldSS).coerceAtLeast(0)

        var newReserveSS = state.reserveSS
        var newFieldSS = state.fieldSS

        if (penalty > 0) {
            val fromReserve = penalty.coerceAtMost(state.reserveSS.toInt())
            newReserveSS = state.reserveSS - fromReserve
            newFieldSS = (state.fieldSS - (penalty - fromReserve)).coerceAtLeast(0)
        }

        val newState = state.copy(
            reserveSS = newReserveSS,
            fieldSS = newFieldSS,
            lastCheckupDate = System.currentTimeMillis()
        )

        _gameState.value = newState
        viewModelScope.launch {
            repository.saveGame(newState)
        }
        _showEveningCheckup.value = false
    }

    private fun checkAndRegenerate(state: GameState) {
        if (TimeCalculator.shouldRegenerate(state.lastRegenDate)) {
            val needed = state.fieldSPMax - state.fieldSP
            val newReserveSP = (state.reserveSP - needed).coerceAtLeast(0.0)

            val newState = state.copy(
                fieldSP = state.fieldSPMax,
                reserveSP = newReserveSP,
                currentDay = state.currentDay + 1,
                winsToday = 0,
                failsToday = 0,
                lastRegenDate = System.currentTimeMillis()
            )

            _gameState.value = newState
            viewModelScope.launch {
                repository.saveGame(newState)
            }
        }

        // Проверка вечерней сверки
        if (TimeCalculator.isTimeForEveningCheckup() &&
            state.lastCheckupDate < System.currentTimeMillis() - 24 * 60 * 60 * 1000) {
            _checkupStats.value = CheckupStats(
                wins = state.winsToday,
                fails = state.failsToday,
                currentFieldSS = state.fieldSS
            )
            _showEveningCheckup.value = true
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            repository.deleteGame()
            _gameState.value = null
        }
    }

    class Factory(private val repository: GameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository) as T
        }
    }
}