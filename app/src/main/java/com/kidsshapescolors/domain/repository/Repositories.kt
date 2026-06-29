package com.kidsshapescolors.domain.repository

import com.kidsshapescolors.domain.model.Achievement
import com.kidsshapescolors.domain.model.ChallengeRecord
import com.kidsshapescolors.domain.model.ChallengeType
import com.kidsshapescolors.domain.model.KidsShapesColorsGame
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.EconomyState
import com.kidsshapescolors.domain.model.PuzzleProfile
import com.kidsshapescolors.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): KidsShapesColorsGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): KidsShapesColorsGame
    suspend fun createTutorialGame(tutorialIndex: Int): KidsShapesColorsGame?
    suspend fun createEndlessGame(wave: Int): KidsShapesColorsGame
    suspend fun saveGame(game: KidsShapesColorsGame): Long
    suspend fun getGame(gameId: Long): KidsShapesColorsGame?
    suspend fun getInProgressGame(): KidsShapesColorsGame?
    fun observeInProgressGame(): Flow<KidsShapesColorsGame?>
    suspend fun completeGame(game: KidsShapesColorsGame): KidsShapesColorsGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KidsShapesColorsLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): KidsShapesColorsGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: KidsShapesColorsGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: KidsShapesColorsGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.kidsshapescolors.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.kidsshapescolors.domain.model.UserPreferences) -> com.kidsshapescolors.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
