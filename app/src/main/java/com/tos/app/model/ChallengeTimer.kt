package com.tos.app.model

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TimerState(
    val isActive: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0
)

class ChallengeTimer {

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    fun start(totalSeconds: Int) {
        job?.cancel()
        _state.value = TimerState(
            isActive = true,
            remainingSeconds = totalSeconds,
            totalSeconds = totalSeconds
        )

        job = scope.launch {
            while (_state.value.remainingSeconds > 0) {
                delay(1000)
                _state.value = _state.value.copy(
                    remainingSeconds = _state.value.remainingSeconds - 1
                )
            }
            _state.value = TimerState()
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _state.value = TimerState()
    }

    fun getFormattedTime(): String {
        val seconds = _state.value.remainingSeconds
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, secs)
    }

    companion object {
        fun getAdvice(): String {
            val advices = listOf(
                "Сделай 5 глубоких вдохов",
                "Выпей стакан воды",
                "Пройди 100 шагов",
                "Почисти зубы",
                "Пожуй жвачку",
                "Отвлекись на 2 минуты",
                "Помассируй руки",
                "Сделай растяжку",
                "Вымой посуду",
                "Погладь кота/собаку",
                "Позвони другу",
                "Посчитай от 100 до 0"
            )
            return advices.random()
        }
    }
}