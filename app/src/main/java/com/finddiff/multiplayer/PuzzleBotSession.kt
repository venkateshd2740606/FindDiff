package com.finddiff.multiplayer

import com.finddiff.domain.model.FindDiffGame
import com.finddiff.domain.model.Difficulty
import com.finddiff.domain.model.MultiplayerMode
import com.finddiff.domain.model.MultiplayerSession
import com.finddiff.engine.FindDiffEngine
import com.finddiff.engine.FindDiffGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: FindDiffGame? = null
    private var botGame: FindDiffGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = FindDiffGenerator.generate(seed, 1, difficulty)
        val game = FindDiffEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): FindDiffGame? = playerGame

    fun applyPlayerTap(x: Float, y: Float): FindDiffGame? {
        val game = playerGame ?: return null
        val updated = FindDiffEngine.onTap(game, x, y)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): FindDiffGame? {
        val game = botGame ?: return null
        val hintId = FindDiffEngine.getHintMove(game) ?: return game
        val spot = game.level.diffSpots.find { it.id == hintId } ?: return game
        val updated = FindDiffEngine.onTap(game, spot.x, spot.y)
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = FindDiffGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = FindDiffEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
