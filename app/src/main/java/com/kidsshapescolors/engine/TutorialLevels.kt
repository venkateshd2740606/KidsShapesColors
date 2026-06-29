package com.kidsshapescolors.engine

import com.kidsshapescolors.domain.model.Difficulty
import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.KidsShapesColorsModule
import com.kidsshapescolors.domain.model.LessonType

object TutorialLevels {

    val all: List<KidsShapesColorsLevel> = listOf(
        shapesFlashcardTutorial(),
        colorsQuizTutorial(),
        shapesMatchTutorial(),
        colorsFlashcardTutorial(),
        shapesQuizTutorial()
    )

    fun getTutorialLevel(index: Int): KidsShapesColorsLevel? = all.getOrNull(index)

    private fun shapesFlashcardTutorial(): KidsShapesColorsLevel = KidsShapesColorsLevel(
        seed = 1L,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        module = KidsShapesColorsModule.SHAPES,
        lessonType = LessonType.SHAPES,
        mode = EngineMode.FLASHCARD,
        items = ShapesColorsLessonBank.shapesFlashcard.take(4),
        isTutorial = true
    )

    private fun colorsQuizTutorial(): KidsShapesColorsLevel = KidsShapesColorsLevel(
        seed = 2L,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        module = KidsShapesColorsModule.COLORS,
        lessonType = LessonType.COLORS,
        mode = EngineMode.QUIZ,
        items = ShapesColorsLessonBank.colorQuiz.take(3),
        isTutorial = true
    )

    private fun shapesMatchTutorial(): KidsShapesColorsLevel = KidsShapesColorsLevel(
        seed = 3L,
        levelNumber = 3,
        difficulty = Difficulty.BEGINNER,
        module = KidsShapesColorsModule.SHAPES,
        lessonType = LessonType.SHAPES,
        mode = EngineMode.MATCH,
        items = ShapesColorsLessonBank.shapeMatch.take(6),
        isTutorial = true
    )

    private fun colorsFlashcardTutorial(): KidsShapesColorsLevel = KidsShapesColorsLevel(
        seed = 4L,
        levelNumber = 4,
        difficulty = Difficulty.BEGINNER,
        module = KidsShapesColorsModule.COLORS,
        lessonType = LessonType.COLORS,
        mode = EngineMode.FLASHCARD,
        items = ShapesColorsLessonBank.colorsFlashcard.take(4),
        isTutorial = true
    )

    private fun shapesQuizTutorial(): KidsShapesColorsLevel = KidsShapesColorsLevel(
        seed = 5L,
        levelNumber = 5,
        difficulty = Difficulty.BEGINNER,
        module = KidsShapesColorsModule.SHAPES,
        lessonType = LessonType.SHAPES,
        mode = EngineMode.QUIZ,
        items = ShapesColorsLessonBank.shapeQuiz.take(4),
        isTutorial = true
    )
}
