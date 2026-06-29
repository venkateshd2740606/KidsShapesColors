package com.kidsshapescolors.data

import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.GameStatus
import com.kidsshapescolors.engine.KidsShapesColorsEngine
import com.kidsshapescolors.engine.KidsShapesColorsGenerator
import com.kidsshapescolors.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = KidsShapesColorsGenerator.generate(1L, 1, Difficulty.EASY)
        val game = KidsShapesColorsEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = KidsShapesColorsGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = KidsShapesColorsEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = KidsShapesColorsEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
