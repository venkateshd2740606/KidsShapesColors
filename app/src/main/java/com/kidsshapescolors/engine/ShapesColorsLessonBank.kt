package com.kidsshapescolors.engine

import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.KidsShapesColorsModule
import com.kidsshapescolors.domain.model.LessonItem
import com.kidsshapescolors.domain.model.LessonType

object ShapesColorsLessonBank {

    val shapesFlashcard: List<LessonItem> = listOf(
        item(1, "Circle", "Gola", "⭕"),
        item(2, "Square", "Varg", "⬜"),
        item(3, "Triangle", "Tribhuj", "🔺"),
        item(4, "Rectangle", "Ayat", "▭"),
        item(5, "Star", "Sitara", "⭐"),
        item(6, "Heart", "Dil", "❤️")
    )

    val shapeQuiz: List<LessonItem> = listOf(
        quiz(101, "What shape is a wheel?", "Pahiye ka shape kya hai?", "🛞",
            listOf("Circle", "Square", "Triangle", "Heart"), 0),
        quiz(102, "What shape has 4 equal sides?", "4 barabar sides wala shape?", "⬜",
            listOf("Circle", "Square", "Triangle", "Star"), 1),
        quiz(103, "What shape has 3 corners?", "3 kone wala shape?", "🔺",
            listOf("Circle", "Square", "Triangle", "Heart"), 2),
        quiz(104, "A door is often a ___", "Darwaza ka shape?", "🚪",
            listOf("Circle", "Rectangle", "Triangle", "Star"), 1),
        quiz(105, "What shape do we draw for a star?", "Sitara ka shape?", "⭐",
            listOf("Heart", "Star", "Circle", "Square"), 1),
        quiz(106, "A valentine card often has a ___", "Valentine card par kaun sa shape?", "💌",
            listOf("Heart", "Square", "Triangle", "Rectangle"), 0)
    )

    val shapeMatch: List<LessonItem> = listOf(
        match(201, "Circle", "Gola", "⭕", 1),
        match(202, "Round shape", "Golakar", "🛞", 1),
        match(203, "Square", "Varg", "⬜", 2),
        match(204, "Box shape", "Dabbe jaisa", "📦", 2),
        match(205, "Triangle", "Tribhuj", "🔺", 3),
        match(206, "3-sided shape", "Teen sides", "⛺", 3),
        match(207, "Rectangle", "Ayat", "▭", 4),
        match(208, "Door shape", "Darwaza", "🚪", 4),
        match(209, "Star", "Sitara", "⭐", 5),
        match(210, "Twinkle shape", "Chamakta", "✨", 5),
        match(211, "Heart", "Dil", "❤️", 6),
        match(212, "Love shape", "Pyar", "💕", 6)
    )

    val colorsFlashcard: List<LessonItem> = listOf(
        item(301, "Red", "Laal", "🔴"),
        item(302, "Blue", "Neela", "🔵"),
        item(303, "Yellow", "Peela", "🟡"),
        item(304, "Green", "Hara", "🟢"),
        item(305, "Orange", "Narangi", "🟠"),
        item(306, "Purple", "Baingani", "🟣")
    )

    val colorQuiz: List<LessonItem> = listOf(
        quiz(401, "What color is the sky on a sunny day?", "Dhoop wale din aasman ka rang?", "☀️",
            listOf("Red", "Blue", "Green", "Yellow"), 1),
        quiz(402, "What color is grass?", "Ghaas ka rang kya hai?", "🌿",
            listOf("Red", "Blue", "Green", "Purple"), 2),
        quiz(403, "What color is a banana?", "Kele ka rang kya hai?", "🍌",
            listOf("Red", "Yellow", "Blue", "Green"), 1),
        quiz(404, "What color is a tomato?", "Tamatar ka rang?", "🍅",
            listOf("Red", "Blue", "Yellow", "Purple"), 0),
        quiz(405, "What color is an orange fruit?", "Santra ka rang?", "🍊",
            listOf("Orange", "Purple", "Blue", "Green"), 0),
        quiz(406, "What color are grapes?", "Angoor ka rang?", "🍇",
            listOf("Red", "Purple", "Yellow", "Orange"), 1)
    )

    val colorMatch: List<LessonItem> = listOf(
        match(501, "Red", "Laal", "🔴", 1),
        match(502, "Tomato color", "Tamatar", "🍅", 1),
        match(503, "Blue", "Neela", "🔵", 2),
        match(504, "Sky color", "Aasman", "☀️", 2),
        match(505, "Yellow", "Peela", "🟡", 3),
        match(506, "Banana color", "Kela", "🍌", 3),
        match(507, "Green", "Hara", "🟢", 4),
        match(508, "Grass color", "Ghaas", "🌿", 4),
        match(509, "Orange", "Narangi", "🟠", 5),
        match(510, "Fruit orange", "Santra", "🍊", 5),
        match(511, "Purple", "Baingani", "🟣", 6),
        match(512, "Grape color", "Angoor", "🍇", 6)
    )

    val shapeMissing: List<LessonItem> = listOf(
        missing(601, "This shape is a ___", "Shape ka naam?", "⭕",
            listOf("Circle", "Square", "Triangle", "Star"), 0),
        missing(602, "4 equal sides = ___", "4 sides wala shape", "⬜",
            listOf("Circle", "Square", "Triangle", "Heart"), 1),
        missing(603, "A pizza slice looks like a ___", "Pizza ka tukda", "🍕",
            listOf("Circle", "Square", "Triangle", "Rectangle"), 2)
    )

    val colorMissing: List<LessonItem> = listOf(
        missing(701, "Grass is ___", "Ghaas ka rang", "🌿",
            listOf("Red", "Green", "Blue", "Purple"), 1),
        missing(702, "The sky is ___", "Aasman ka rang", "☀️",
            listOf("Red", "Blue", "Yellow", "Orange"), 1),
        missing(703, "A ripe tomato is ___", "Pakka tamatar", "🍅",
            listOf("Red", "Green", "Blue", "Purple"), 0)
    )

    fun itemsFor(
        module: KidsShapesColorsModule,
        lessonType: LessonType,
        mode: EngineMode
    ): List<LessonItem> = when (module) {
        KidsShapesColorsModule.SHAPES -> when (lessonType) {
            LessonType.SHAPES -> when (mode) {
                EngineMode.FLASHCARD -> shapesFlashcard
                EngineMode.MATCH -> shapeMatch
                EngineMode.MISSING -> shapeMissing
                else -> shapeQuiz
            }
            else -> emptyList()
        }
        KidsShapesColorsModule.COLORS -> when (lessonType) {
            LessonType.COLORS -> when (mode) {
                EngineMode.FLASHCARD -> colorsFlashcard
                EngineMode.MATCH -> colorMatch
                EngineMode.MISSING -> colorMissing
                else -> colorQuiz
            }
            else -> emptyList()
        }
    }

    fun allQuizItems(): List<LessonItem> =
        shapeQuiz + colorQuiz + shapeMissing + colorMissing

    fun byId(id: Int): LessonItem? =
        (shapesFlashcard + shapeQuiz + shapeMatch + colorsFlashcard + colorQuiz +
            colorMatch + shapeMissing + colorMissing).find { it.id == id }

    private fun item(id: Int, en: String, hi: String, emoji: String) =
        LessonItem(id, en, hi, hi, null, null, null, null, emoji)

    private fun quiz(
        id: Int,
        en: String,
        hi: String,
        emoji: String,
        options: List<String>,
        correctIndex: Int
    ) = LessonItem(id, en, hi, hi, null, null, null, null, emoji, options, correctIndex)

    private fun match(id: Int, en: String, hi: String, emoji: String, pairId: Int) =
        LessonItem(id, en, hi, hi, null, null, null, null, emoji, matchPairId = pairId)

    private fun missing(
        id: Int,
        en: String,
        hi: String,
        emoji: String,
        options: List<String>,
        correctIndex: Int
    ) = LessonItem(id, en, hi, hi, null, null, null, null, emoji, options, correctIndex)
}
