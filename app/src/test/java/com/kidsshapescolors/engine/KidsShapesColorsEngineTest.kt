package com.kidsshapescolors.engine

import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.LearningLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KidsShapesColorsEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(KidsShapesColorsEngine.validateLevel(level))
    }

    @Test
    fun submitAnswer_correctAnswer_increasesScoreAndStreak() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = KidsShapesColorsEngine.createInitialGame(level)
        val item = game.currentItem!!
        val updated = KidsShapesColorsEngine.submitAnswer(game, item.correctIndex)
        assertEquals(1, updated.score)
        assertEquals(1, updated.streak)
        assertEquals(1, updated.moves)
    }

    @Test
    fun submitAnswer_wrongAnswer_resetsStreak() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = KidsShapesColorsEngine.createInitialGame(level)
        val item = game.currentItem!!
        val wrongOption = (0 until 4).first { it != item.correctIndex }
        val updated = KidsShapesColorsEngine.submitAnswer(game, wrongOption)
        assertEquals(0, updated.score)
        assertEquals(0, updated.streak)
    }

    @Test
    fun completeQuiz_marksGameCompleted() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        var game = KidsShapesColorsEngine.createInitialGame(level)
        repeat(level.items.size) {
            val item = game.currentItem!!
            game = KidsShapesColorsEngine.submitAnswer(game, item.correctIndex)
            game = KidsShapesColorsEngine.advanceQuiz(game)
        }
        assertTrue(game.isCompleted)
        assertEquals(level.items.size, game.score)
    }

    @Test
    fun generatedLevel_isValid() {
        val level = KidsShapesColorsGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(KidsShapesColorsEngine.validateLevel(level))
        assertTrue(level.items.isNotEmpty())
    }

    @Test
    fun generator_sameSeed_producesSameItems() {
        val a = KidsShapesColorsGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = KidsShapesColorsGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.items.map { it.id }, b.items.map { it.id })
    }

    @Test
    fun applyHint_eliminatesWrongOption() {
        val level = KidsShapesColorsGenerator.generate(42L, 1, Difficulty.EASY)
        if (level.mode != EngineMode.QUIZ) return
        val game = KidsShapesColorsEngine.createInitialGame(level)
        assertTrue(KidsShapesColorsEngine.canApplyHint(game))
        val updated = KidsShapesColorsEngine.applyHint(game)
        assertEquals(1, updated.hintsUsed)
        val eliminated = updated.eliminatedOptions[updated.currentItemIndex]
        assertEquals(1, eliminated.size)
        val item = updated.currentItem!!
        assertFalse(eliminated.contains(item.correctIndex))
    }

    @Test
    fun matchMode_pairsMatch() {
        val level = TutorialLevels.getTutorialLevel(2)!!
        assertEquals(EngineMode.MATCH, level.mode)
        var game = KidsShapesColorsEngine.createInitialGame(level)
        val pairs = level.items.groupBy { it.matchPairId }
        pairs.values.forEach { pairItems ->
            val indices = pairItems.map { item -> level.items.indexOf(item) }
            game = KidsShapesColorsEngine.selectMatchCard(game, indices[0])
            game = KidsShapesColorsEngine.selectMatchCard(game, indices[1])
        }
        assertTrue(game.isCompleted)
    }

    @Test
    fun flashcardMode_completesAfterViewingAll() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertEquals(EngineMode.FLASHCARD, level.mode)
        var game = KidsShapesColorsEngine.createInitialGame(level)
        repeat(level.items.size - 1) {
            game = KidsShapesColorsEngine.nextItem(game)
        }
        game = KidsShapesColorsEngine.nextItem(game)
        assertTrue(game.isCompleted)
    }

    @Test
    fun p2pMoveFormat_roundTrips() {
        val payload = KidsShapesColorsEngine.formatP2PMove(2, 3)
        assertEquals("answer:2:3", payload)
        val parsed = KidsShapesColorsEngine.parseP2PMove(payload)
        assertNotNull(parsed)
        assertEquals(2, parsed!!.first)
        assertEquals(3, parsed.second)
    }

    @Test
    fun shapesColorsLessonBank_hasShapesAndColors() {
        assertTrue(ShapesColorsLessonBank.shapesFlashcard.size >= 6)
        assertTrue(ShapesColorsLessonBank.colorsFlashcard.size >= 6)
        assertTrue(ShapesColorsLessonBank.shapeQuiz.isNotEmpty())
        assertTrue(ShapesColorsLessonBank.colorQuiz.isNotEmpty())
    }

    @Test
    fun campaign_hasAtLeast12Levels() {
        assertTrue(KidsShapesColorsGenerator.generate(1L, 1, Difficulty.EASY).levelNumber == 1)
        assertTrue(KidsShapesColorsGenerator.generate(1L, 12, Difficulty.EASY).levelNumber == 12)
    }

    @Test
    fun missingLessons_hasItems() {
        assertTrue(ShapesColorsLessonBank.shapeMissing.size >= 3)
        assertTrue(ShapesColorsLessonBank.colorMissing.size >= 3)
    }

    @Test
    fun missingMode_selectAnswer_increasesScore() {
        val level = KidsShapesColorsLevel(
            seed = 99L,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            module = com.kidsshapescolors.domain.model.KidsShapesColorsModule.SHAPES,
            lessonType = com.kidsshapescolors.domain.model.LessonType.SHAPES,
            mode = EngineMode.MISSING,
            items = ShapesColorsLessonBank.shapeMissing.take(3)
        )
        assertTrue(KidsShapesColorsEngine.validateLevel(level))
        val game = KidsShapesColorsEngine.createInitialGame(level)
        val item = game.currentItem!!
        val updated = KidsShapesColorsEngine.selectAnswer(game, item.correctIndex)
        assertEquals(1, updated.score)
        assertTrue(updated.awaitingAdvance)
    }

    @Test
    fun completeMissingMode_marksGameCompleted() {
        val level = KidsShapesColorsLevel(
            seed = 100L,
            levelNumber = 1,
            difficulty = Difficulty.EASY,
            module = com.kidsshapescolors.domain.model.KidsShapesColorsModule.COLORS,
            lessonType = com.kidsshapescolors.domain.model.LessonType.COLORS,
            mode = EngineMode.MISSING,
            items = ShapesColorsLessonBank.colorMissing.take(3)
        )
        var game = KidsShapesColorsEngine.createInitialGame(level)
        repeat(level.items.size) {
            val item = game.currentItem!!
            game = KidsShapesColorsEngine.selectAnswer(game, item.correctIndex)
            game = KidsShapesColorsEngine.advanceQuiz(game)
        }
        assertTrue(game.isCompleted)
        assertEquals(level.items.size, game.score)
    }

    @Test
    fun lessonItem_hasHindiLabel() {
        val item = ShapesColorsLessonBank.shapesFlashcard.first()
        assertEquals("Gola", item.hindiLabelOrPrompt())
    }

    @Test
    fun missingLesson_hasPrompt() {
        val item = ShapesColorsLessonBank.shapeMissing.first()
        assertTrue(item.missingPrompt(LearningLanguage.ENGLISH).isNotEmpty())
    }

    @Test
    fun learningLanguage_hasSixOptions() {
        assertEquals(6, LearningLanguage.entries.size)
    }
}
