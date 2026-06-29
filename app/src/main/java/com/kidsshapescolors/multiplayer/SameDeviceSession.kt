package com.kidsshapescolors.multiplayer

import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.MultiplayerMode
import com.kidsshapescolors.domain.model.MultiplayerSession
import com.kidsshapescolors.domain.model.KidsShapesColorsGame
import com.kidsshapescolors.engine.KidsShapesColorsEngine
import com.kidsshapescolors.engine.KidsShapesColorsGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SameDeviceSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerOneGame: KidsShapesColorsGame? = null
    private var playerTwoGame: KidsShapesColorsGame? = null
    private var activePlayer = 1
    private var playerOneName = "Player 1"
    private var playerTwoName = "Player 2"

    fun start(playerOne: String, playerTwo: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerOneName = playerOne
        playerTwoName = playerTwo
        val level = KidsShapesColorsGenerator.generateMultiplayer(seed, 1, difficulty)
        val game = KidsShapesColorsEngine.createInitialGame(level)
        playerOneGame = game
        playerTwoGame = game
        activePlayer = 1
        publishSession(difficulty, seed, isActive = true)
    }

    fun getActiveGame(): KidsShapesColorsGame? = if (activePlayer == 1) playerOneGame else playerTwoGame

    fun applyAnswer(optionIndex: Int): KidsShapesColorsGame? {
        val game = getActiveGame() ?: return null
        if (!KidsShapesColorsEngine.canAnswer(game)) return game
        var updated = KidsShapesColorsEngine.submitAnswer(game, optionIndex)
        if (updated == game) return updated
        updated = KidsShapesColorsEngine.advanceQuiz(updated)

        if (updated.isCompleted) {
            val session = _session.value ?: return updated
            val roundWinnerIsPlayerOne = activePlayer == 1 &&
                updated.score >= (playerTwoGame?.score ?: 0)
            val roundWinnerIsPlayerTwo = activePlayer == 2 &&
                updated.score > (playerOneGame?.score ?: 0)
            val newLocalScore = session.localScore + if (roundWinnerIsPlayerOne) 1 else 0
            val newRemoteScore = session.remoteScore + if (roundWinnerIsPlayerTwo) 1 else 0
            val newLevel = KidsShapesColorsGenerator.generateMultiplayer(
                session.seed + newLocalScore + newRemoteScore,
                newLocalScore + newRemoteScore + 1,
                session.difficulty
            )
            val newGame = KidsShapesColorsEngine.createInitialGame(newLevel)
            playerOneGame = newGame
            playerTwoGame = newGame
            activePlayer = if (roundWinnerIsPlayerOne) 2 else 1
            _session.value = session.copy(
                localScore = newLocalScore,
                remoteScore = newRemoteScore,
                activePlayerName = if (activePlayer == 1) playerOneName else playerTwoName
            )
            return updated
        }

        playerOneGame = updated
        playerTwoGame = updated
        activePlayer = if (activePlayer == 1) 2 else 1
        publishSession(
            difficulty = _session.value?.difficulty ?: Difficulty.MEDIUM,
            seed = _session.value?.seed ?: System.currentTimeMillis(),
            isActive = true
        )
        return updated
    }

    fun end() {
        _session.value = null
        playerOneGame = null
        playerTwoGame = null
        activePlayer = 1
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerOneName,
            remotePlayerName = playerTwoName,
            activePlayerName = if (activePlayer == 1) playerOneName else playerTwoName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
