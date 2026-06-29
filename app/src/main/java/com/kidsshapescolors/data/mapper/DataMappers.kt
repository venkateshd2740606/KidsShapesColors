package com.kidsshapescolors.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kidsshapescolors.data.local.database.entity.AchievementEntity
import com.kidsshapescolors.data.local.database.entity.ChallengeEntity
import com.kidsshapescolors.data.local.database.entity.EconomyEntity
import com.kidsshapescolors.data.local.database.entity.GameEntity
import com.kidsshapescolors.data.local.database.entity.ProfileEntity
import com.kidsshapescolors.data.local.database.entity.StatsEntity
import com.kidsshapescolors.domain.model.Achievement
import com.kidsshapescolors.domain.model.ChallengeRecord
import com.kidsshapescolors.domain.model.ChallengeType
import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.EconomyState
import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.GameStatus
import com.kidsshapescolors.domain.model.KidsShapesColorsGame
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.KidsShapesColorsModule
import com.kidsshapescolors.domain.model.LessonItem
import com.kidsshapescolors.domain.model.LessonType
import com.kidsshapescolors.domain.model.PuzzleArchetype
import com.kidsshapescolors.domain.model.PuzzleProfile
import com.kidsshapescolors.domain.model.PuzzleProfileMetrics
import com.kidsshapescolors.domain.model.SkillCategory
import com.kidsshapescolors.domain.model.UserStats

object DataMappers {
    private val gson = Gson()
    private val intSetListType = object : TypeToken<List<Set<Int>>>() {}.type
    private val intNullableListType = object : TypeToken<List<Int?>>() {}.type
    private val lessonItemListType = object : TypeToken<List<LessonItem>>() {}.type

    fun toEntity(game: KidsShapesColorsGame): GameEntity {
        val gameState = GameStateJson(
            currentItemIndex = game.currentItemIndex,
            flashcardIndex = game.flashcardIndex,
            quizAnswers = game.quizAnswers,
            eliminatedOptions = game.eliminatedOptions.map { it.toList() },
            matchedPairs = game.matchedPairs.toList(),
            selectedMatchCard = game.selectedMatchCard,
            revealedPairIds = game.revealedPairIds.toList(),
            viewedFlashcards = game.viewedFlashcards.toList(),
            score = game.score,
            streak = game.streak,
            bestStreak = game.bestStreak,
            awaitingAdvance = game.awaitingAdvance,
            lastAnswerCorrect = game.lastAnswerCorrect
        )
        return GameEntity(
            id = game.id,
            seed = game.level.seed,
            levelNumber = game.level.levelNumber,
            difficulty = game.level.difficulty.name,
            status = game.status.name,
            tubeStateJson = gson.toJson(gameState),
            selectedTubeId = game.currentItemIndex,
            moves = game.moves,
            hintsUsed = game.hintsUsed,
            elapsedSeconds = game.elapsedSeconds,
            createdAt = game.createdAt,
            lastPlayedAt = game.lastPlayedAt,
            completedAt = game.completedAt,
            isTutorial = game.level.isTutorial,
            isEndless = game.level.isEndless,
            challengeType = game.level.challengeType?.name,
            challengeKey = game.level.challengeKey,
            levelJson = gson.toJson(
                LevelJson(
                    module = game.level.module.name,
                    lessonType = game.level.lessonType.name,
                    mode = game.level.mode.name,
                    items = game.level.items
                )
            ),
            coinsEarned = game.coinsEarned,
            xpEarned = game.xpEarned
        )
    }

    fun fromEntity(entity: GameEntity): KidsShapesColorsGame {
        val levelJson = gson.fromJson(entity.levelJson, LevelJson::class.java)
        val gameState = runCatching {
            gson.fromJson(entity.tubeStateJson, GameStateJson::class.java)
        }.getOrNull()

        val items: List<LessonItem> = levelJson?.items
            ?: gson.fromJson(entity.levelJson, lessonItemListType)
            ?: emptyList()

        val level = if (levelJson != null && levelJson.module != null) {
            KidsShapesColorsLevel(
                id = entity.id,
                seed = entity.seed,
                levelNumber = entity.levelNumber,
                difficulty = Difficulty.valueOf(entity.difficulty),
                module = KidsShapesColorsModule.valueOf(levelJson.module),
                lessonType = LessonType.valueOf(levelJson.lessonType ?: LessonType.SHAPES.name),
                mode = EngineMode.valueOf(levelJson.mode ?: EngineMode.QUIZ.name),
                items = items,
                isTutorial = entity.isTutorial,
                isEndless = entity.isEndless,
                challengeType = entity.challengeType?.let { ChallengeType.valueOf(it) },
                challengeKey = entity.challengeKey
            )
        } else {
            KidsShapesColorsLevel(
                id = entity.id,
                seed = entity.seed,
                levelNumber = entity.levelNumber,
                difficulty = Difficulty.valueOf(entity.difficulty),
                module = KidsShapesColorsModule.SHAPES,
                lessonType = LessonType.SHAPES,
                mode = EngineMode.QUIZ,
                items = items,
                isTutorial = entity.isTutorial,
                isEndless = entity.isEndless,
                challengeType = entity.challengeType?.let { ChallengeType.valueOf(it) },
                challengeKey = entity.challengeKey
            )
        }

        return if (gameState != null) {
            KidsShapesColorsGame(
                id = entity.id,
                level = level,
                status = GameStatus.valueOf(entity.status),
                currentItemIndex = gameState.currentItemIndex,
                flashcardIndex = gameState.flashcardIndex,
                quizAnswers = gameState.quizAnswers,
                eliminatedOptions = gameState.eliminatedOptions.map { it.toSet() },
                matchedPairs = gameState.matchedPairs.toSet(),
                selectedMatchCard = gameState.selectedMatchCard,
                revealedPairIds = gameState.revealedPairIds.toSet(),
                viewedFlashcards = gameState.viewedFlashcards.toSet(),
                score = gameState.score,
                streak = gameState.streak,
                bestStreak = gameState.bestStreak,
                awaitingAdvance = gameState.awaitingAdvance,
                lastAnswerCorrect = gameState.lastAnswerCorrect,
                hintsUsed = entity.hintsUsed,
                moves = entity.moves,
                elapsedSeconds = entity.elapsedSeconds,
                createdAt = entity.createdAt,
                lastPlayedAt = entity.lastPlayedAt,
                completedAt = entity.completedAt,
                coinsEarned = entity.coinsEarned,
                xpEarned = entity.xpEarned
            )
        } else {
            KidsShapesColorsGame(
                id = entity.id,
                level = level,
                status = GameStatus.valueOf(entity.status),
                currentItemIndex = entity.selectedTubeId.coerceAtLeast(0),
                hintsUsed = entity.hintsUsed,
                moves = entity.moves,
                elapsedSeconds = entity.elapsedSeconds,
                createdAt = entity.createdAt,
                lastPlayedAt = entity.lastPlayedAt,
                completedAt = entity.completedAt,
                coinsEarned = entity.coinsEarned,
                xpEarned = entity.xpEarned
            )
        }
    }

    fun toStatsEntity(stats: UserStats): StatsEntity = StatsEntity(
        gamesPlayed = stats.gamesPlayed,
        gamesWon = stats.gamesWon,
        gamesAbandoned = stats.gamesAbandoned,
        totalPlayTimeSeconds = stats.totalPlayTimeSeconds,
        fastestTimeBeginner = stats.fastestTimeBeginner,
        fastestTimeEasy = stats.fastestTimeEasy,
        fastestTimeMedium = stats.fastestTimeMedium,
        fastestTimeHard = stats.fastestTimeHard,
        fastestTimeExpert = stats.fastestTimeExpert,
        fastestTimeMaster = stats.fastestTimeMaster,
        currentStreak = stats.currentStreak,
        longestStreak = stats.longestStreak,
        lastPlayedDate = stats.lastPlayedDate,
        xpPoints = stats.xpPoints,
        level = stats.level,
        hintsUsedTotal = stats.hintsUsedTotal,
        perfectGames = stats.perfectGames,
        poursTotal = stats.poursTotal,
        endlessHighScore = stats.endlessHighScore,
        totalCorrectAnswers = stats.totalCorrectAnswers,
        bestQuizScore = stats.bestQuizScore
    )

    fun fromStatsEntity(entity: StatsEntity?): UserStats {
        if (entity == null) return UserStats()
        return UserStats(
            gamesPlayed = entity.gamesPlayed,
            gamesWon = entity.gamesWon,
            gamesAbandoned = entity.gamesAbandoned,
            totalPlayTimeSeconds = entity.totalPlayTimeSeconds,
            fastestTimeBeginner = entity.fastestTimeBeginner,
            fastestTimeEasy = entity.fastestTimeEasy,
            fastestTimeMedium = entity.fastestTimeMedium,
            fastestTimeHard = entity.fastestTimeHard,
            fastestTimeExpert = entity.fastestTimeExpert,
            fastestTimeMaster = entity.fastestTimeMaster,
            currentStreak = entity.currentStreak,
            longestStreak = entity.longestStreak,
            lastPlayedDate = entity.lastPlayedDate,
            xpPoints = entity.xpPoints,
            level = entity.level,
            hintsUsedTotal = entity.hintsUsedTotal,
            perfectGames = entity.perfectGames,
            poursTotal = entity.poursTotal,
            endlessHighScore = entity.endlessHighScore,
            totalCorrectAnswers = entity.totalCorrectAnswers,
            bestQuizScore = entity.bestQuizScore
        )
    }

    fun toChallengeEntity(record: ChallengeRecord): ChallengeEntity = ChallengeEntity(
        key = record.key,
        type = record.type.name,
        seed = record.seed,
        difficulty = record.difficulty.name,
        isCompleted = record.isCompleted,
        completionTime = record.completionTime,
        moves = record.moves,
        rewardCoins = record.rewardCoins,
        rewardXp = record.rewardXp,
        streakDay = record.streakDay
    )

    fun fromChallengeEntity(entity: ChallengeEntity): ChallengeRecord = ChallengeRecord(
        key = entity.key,
        type = ChallengeType.valueOf(entity.type),
        seed = entity.seed,
        difficulty = Difficulty.valueOf(entity.difficulty),
        isCompleted = entity.isCompleted,
        completionTime = entity.completionTime,
        moves = entity.moves,
        rewardCoins = entity.rewardCoins,
        rewardXp = entity.rewardXp,
        streakDay = entity.streakDay
    )

    fun toEconomyEntity(state: EconomyState): EconomyEntity = EconomyEntity(
        coins = state.coins,
        totalCoinsEarned = state.totalCoinsEarned,
        totalCoinsSpent = state.totalCoinsSpent,
        unlockedThemes = gson.toJson(state.unlockedThemeIds.toList())
    )

    fun fromEconomyEntity(entity: EconomyEntity?): EconomyState {
        if (entity == null) return EconomyState()
        val type = object : TypeToken<List<String>>() {}.type
        val unlocked: List<String> = gson.fromJson(entity.unlockedThemes, type) ?: emptyList()
        return EconomyState(
            coins = entity.coins,
            totalCoinsEarned = entity.totalCoinsEarned,
            totalCoinsSpent = entity.totalCoinsSpent,
            unlockedThemeIds = unlocked.toSet()
        )
    }

    fun mergeAchievement(def: Achievement, entity: AchievementEntity?): Achievement =
        def.copy(
            isUnlocked = entity?.isUnlocked ?: false,
            unlockedAt = entity?.unlockedAt,
            progress = entity?.progress ?: 0
        )

    fun toProfileEntity(profile: PuzzleProfile): ProfileEntity = ProfileEntity(
        gamesAnalyzed = profile.metrics.gamesAnalyzed,
        totalSolveTimeSeconds = profile.metrics.totalSolveTimeSeconds,
        totalMoves = profile.metrics.totalMoves,
        totalOptimalMoves = profile.metrics.totalOptimalMoves,
        totalHintsUsed = profile.metrics.totalHintsUsed,
        fastCompletions = profile.metrics.fastCompletions,
        slowCompletions = profile.metrics.slowCompletions,
        perfectCompletions = profile.metrics.perfectCompletions,
        complexChainWins = profile.metrics.complexChainWins,
        inefficientWins = profile.metrics.inefficientWins,
        hintHeavyWins = profile.metrics.hintHeavyWins,
        archetype = profile.archetype.name,
        strength = profile.strength.name,
        weakness = profile.weakness.name,
        adaptiveColorModifier = profile.adaptiveColorModifier
    )

    fun fromProfileEntity(entity: ProfileEntity?): PuzzleProfile {
        if (entity == null) return PuzzleProfile()
        val metrics = PuzzleProfileMetrics(
            gamesAnalyzed = entity.gamesAnalyzed,
            totalSolveTimeSeconds = entity.totalSolveTimeSeconds,
            totalMoves = entity.totalMoves,
            totalOptimalMoves = entity.totalOptimalMoves,
            totalHintsUsed = entity.totalHintsUsed,
            fastCompletions = entity.fastCompletions,
            slowCompletions = entity.slowCompletions,
            perfectCompletions = entity.perfectCompletions,
            complexChainWins = entity.complexChainWins,
            inefficientWins = entity.inefficientWins,
            hintHeavyWins = entity.hintHeavyWins
        )
        return PuzzleProfile(
            metrics = metrics,
            archetype = runCatching { PuzzleArchetype.valueOf(entity.archetype) }
                .getOrDefault(PuzzleArchetype.EXPLORER),
            strength = runCatching { SkillCategory.valueOf(entity.strength) }
                .getOrDefault(SkillCategory.PATTERN_RECOGNITION),
            weakness = runCatching { SkillCategory.valueOf(entity.weakness) }
                .getOrDefault(SkillCategory.TIME_PRESSURE),
            adaptiveColorModifier = entity.adaptiveColorModifier
        )
    }

    data class LevelJson(
        val module: String? = null,
        val lessonType: String? = null,
        val mode: String? = null,
        val items: List<LessonItem> = emptyList()
    )

    data class GameStateJson(
        val currentItemIndex: Int = 0,
        val flashcardIndex: Int = 0,
        val quizAnswers: List<Int?> = emptyList(),
        val eliminatedOptions: List<List<Int>> = emptyList(),
        val matchedPairs: List<Int> = emptyList(),
        val selectedMatchCard: Int? = null,
        val revealedPairIds: List<Int> = emptyList(),
        val viewedFlashcards: List<Int> = emptyList(),
        val score: Int = 0,
        val streak: Int = 0,
        val bestStreak: Int = 0,
        val awaitingAdvance: Boolean = false,
        val lastAnswerCorrect: Boolean? = null
    )
}
