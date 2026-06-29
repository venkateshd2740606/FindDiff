package com.finddiff.domain.repository

import com.finddiff.domain.model.Achievement
import com.finddiff.domain.model.ChallengeRecord
import com.finddiff.domain.model.ChallengeType
import com.finddiff.domain.model.FindDiffGame
import com.finddiff.domain.model.FindDiffLevel
import com.finddiff.domain.model.Difficulty
import com.finddiff.domain.model.EconomyState
import com.finddiff.domain.model.PuzzleProfile
import com.finddiff.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): FindDiffGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): FindDiffGame
    suspend fun createTutorialGame(tutorialIndex: Int): FindDiffGame?
    suspend fun createEndlessGame(wave: Int): FindDiffGame
    suspend fun saveGame(game: FindDiffGame): Long
    suspend fun getGame(gameId: Long): FindDiffGame?
    suspend fun getInProgressGame(): FindDiffGame?
    fun observeInProgressGame(): Flow<FindDiffGame?>
    suspend fun completeGame(game: FindDiffGame): FindDiffGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): FindDiffLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): FindDiffGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: FindDiffGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: FindDiffGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.finddiff.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.finddiff.domain.model.UserPreferences) -> com.finddiff.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
