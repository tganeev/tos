package com.tos.app.model

import java.util.Date

data class GameState(
    val startDate: Long,
    val smokingYears: Int,
    val cigarettesPerDay: Int,
    var fieldSS: Int,
    var fieldSP: Int,
    var reserveSS: Double,
    var reserveSP: Double,
    val reserveSPMax: Double,
    var levelSS: Int,
    var levelSP: Int,
    var currentDay: Int,
    var winsToday: Int,
    var failsToday: Int,
    var totalWins: Int,
    var totalFails: Int,
    var lastRegenDate: Long,
    var lastCheckupDate: Long
) {
    val isVictory: Boolean
        get() = reserveSP <= 0 && fieldSP <= 0

    val isDefeat: Boolean
        get() = fieldSS <= 0 && reserveSS <= 0

    val fieldSSMax: Int
        get() = cigarettesPerDay

    val fieldSPMax: Int
        get() = cigarettesPerDay

    val daysLeft: Int
        get() = (120 - currentDay).coerceAtLeast(0)

    fun getBonusDelta(): Int {
        return (levelSS - levelSP).coerceAtLeast(0)
    }

    fun getPenaltyDelta(): Int {
        return (levelSP - levelSS).coerceAtLeast(0)
    }

    fun getChallengeTimeSeconds(): Int {
        val hours = 18.0 / cigarettesPerDay
        return (hours * 3600).toInt()
    }
}