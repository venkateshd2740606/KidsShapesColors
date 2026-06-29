package com.kidsshapescolors.engine

import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.GenerationProfile
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.KidsShapesColorsModule
import com.kidsshapescolors.domain.model.LessonItem
import com.kidsshapescolors.domain.model.LessonType
import kotlin.random.Random

object KidsShapesColorsGenerator {

    private data class LevelSpec(
        val module: KidsShapesColorsModule,
        val lessonType: LessonType,
        val mode: EngineMode
    )

    private val campaignSchedule: List<LevelSpec> = listOf(
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.FLASHCARD),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.QUIZ),
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.MATCH),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.FLASHCARD),
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.QUIZ),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.MATCH),
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.MISSING),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.QUIZ),
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.QUIZ),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.FLASHCARD),
        LevelSpec(KidsShapesColorsModule.SHAPES, LessonType.SHAPES, EngineMode.MATCH),
        LevelSpec(KidsShapesColorsModule.COLORS, LessonType.COLORS, EngineMode.MISSING)
    )

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): KidsShapesColorsLevel {
        val random = Random(seed)
        val specIndex = (levelNumber - 1 + generationProfile.moduleSpreadModifier)
            .mod(campaignSchedule.size)
            .let { if (it < 0) it + campaignSchedule.size else it }
        val spec = campaignSchedule[specIndex]
        val itemCount = itemCountFor(difficulty, spec.mode)
        val items = selectItems(seed, spec.module, spec.lessonType, spec.mode, itemCount, random)
        return KidsShapesColorsLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            module = spec.module,
            lessonType = spec.lessonType,
            mode = spec.mode,
            items = items,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): KidsShapesColorsLevel = generate(seed, levelNumber, difficulty)

    fun generateMultiplayer(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): KidsShapesColorsLevel {
        val quizSpecs = campaignSchedule.filter { it.mode == EngineMode.QUIZ || it.mode == EngineMode.MISSING }
        val random = Random(seed)
        val spec = quizSpecs[random.nextInt(quizSpecs.size)]
        val items = selectItems(seed, spec.module, spec.lessonType, spec.mode, KidsShapesColorsLevel.CAMPAIGN_ITEMS, random)
        return KidsShapesColorsLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            module = spec.module,
            lessonType = spec.lessonType,
            mode = EngineMode.QUIZ,
            items = items
        )
    }

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Kids Shapes & Colors\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    fun selectItems(
        seed: Long,
        module: KidsShapesColorsModule,
        lessonType: LessonType,
        mode: EngineMode,
        count: Int,
        random: Random = Random(seed)
    ): List<LessonItem> {
        val pool = ShapesColorsLessonBank.itemsFor(module, lessonType, mode)
        if (pool.isEmpty()) return emptyList()
        if (mode == EngineMode.MATCH) {
            val pairCount = (count / 2).coerceAtLeast(1)
            val pairIds = pool.mapNotNull { it.matchPairId }.distinct().shuffled(random)
            val selectedPairs = pairIds.take(pairCount.coerceAtMost(pairIds.size))
            return pool.filter { it.matchPairId in selectedPairs }.shuffled(random)
        }
        val shuffled = pool.shuffled(random)
        val selected = shuffled.take(count.coerceAtMost(shuffled.size))
        return selected.map { shuffleOptions(it, random.nextLong()) }
    }

    fun shuffleOptions(item: LessonItem, shuffleSeed: Long): LessonItem {
        if (item.options.size != KidsShapesColorsLevel.OPTIONS_PER_QUESTION) return item
        val random = Random(shuffleSeed)
        val indices = item.options.indices.shuffled(random)
        val shuffledOptions = indices.map { item.options[it] }
        val newCorrectIndex = indices.indexOf(item.correctIndex)
        return item.copy(options = shuffledOptions, correctIndex = newCorrectIndex)
    }

    private fun itemCountFor(difficulty: Difficulty, mode: EngineMode): Int = when (mode) {
        EngineMode.MATCH -> 6
        EngineMode.FLASHCARD -> when (difficulty) {
            Difficulty.BEGINNER -> 4
            Difficulty.EASY -> 5
            Difficulty.MEDIUM, Difficulty.HARD -> 6
            else -> 5
        }
        EngineMode.QUIZ, EngineMode.MISSING -> KidsShapesColorsLevel.CAMPAIGN_ITEMS
    }
}
