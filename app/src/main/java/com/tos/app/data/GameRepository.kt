package com.tos.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.tos.app.model.GameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tos_game")

class GameRepository(private val context: Context) {

    private val gson = Gson()
    private val GAME_STATE_KEY = stringPreferencesKey("game_state")

    suspend fun saveGame(state: GameState) {
        val json = gson.toJson(state)
        context.dataStore.edit { preferences ->
            preferences[GAME_STATE_KEY] = json
        }
    }

    fun loadGameFlow(): Flow<GameState?> {
        return context.dataStore.data.map { preferences ->
            val json = preferences[GAME_STATE_KEY]
            if (json != null) {
                gson.fromJson(json, GameState::class.java)
            } else null
        }
    }

    suspend fun loadGame(): GameState? {
        return loadGameFlow().first()
    }

    suspend fun hasActiveGame(): Boolean {
        return loadGame() != null
    }

    suspend fun deleteGame() {
        context.dataStore.edit { preferences ->
            preferences.remove(GAME_STATE_KEY)
        }
    }

    suspend fun newGame(smokingYears: Int, cigarettesPerDay: Int): GameState {
        val now = System.currentTimeMillis()
        val reserveSPMax = cigarettesPerDay.toDouble() * (smokingYears * 12)

        return GameState(
            startDate = now,
            smokingYears = smokingYears,
            cigarettesPerDay = cigarettesPerDay,
            fieldSS = cigarettesPerDay,
            fieldSP = cigarettesPerDay,
            reserveSS = 0.0,
            reserveSP = reserveSPMax,
            reserveSPMax = reserveSPMax,
            levelSS = 0,
            levelSP = 0,
            currentDay = 1,
            winsToday = 0,
            failsToday = 0,
            totalWins = 0,
            totalFails = 0,
            lastRegenDate = now,
            lastCheckupDate = now - 86400000
        )
    }
}