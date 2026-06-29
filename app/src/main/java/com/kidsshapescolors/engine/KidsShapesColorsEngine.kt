package com.kidsshapescolors.engine

import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.GameStatus
import com.kidsshapescolors.domain.model.KidsShapesColorsGame
import com.kidsshapescolors.domain.model.KidsShapesColorsLevel
import com.kidsshapescolors.domain.model.LessonItem

object KidsShapesColorsEngine {

    private fun EngineMode.isAnswerMode(): Boolean =
        this == EngineMode.QUIZ || this == EngineMode.MISSING

    fun createInitialGame(level: KidsShapesColorsLevel): KidsShapesColorsGame {
        val quizSize = if (level.mode.isAnswerMode()) level.items.size else 0
        return KidsShapesColorsGame(
            level = level,
            quizAnswers = List(quizSize) { null },
            eliminatedOptions = List(quizSize) { emptySet() }
        )
    }

    fun validateLevel(level: KidsShapesColorsLevel): Boolean {
        if (level.items.isEmpty()) return false
        return when (level.mode) {
            EngineMode.QUIZ, EngineMode.MISSING -> level.items.all { item ->
                item.options.size == KidsShapesColorsLevel.OPTIONS_PER_QUESTION &&
                    item.correctIndex in 0 until KidsShapesColorsLevel.OPTIONS_PER_QUESTION
            }
            EngineMode.FLASHCARD -> true
            EngineMode.MATCH -> {
                val pairIds = level.items.mapNotNull { it.matchPairId }
                pairIds.size == level.items.size &&
                    pairIds.groupingBy { it }.eachCount().all { it.value == 2 }
            }
        }
    }

    fun currentItem(game: KidsShapesColorsGame): LessonItem? = game.currentItem

    // --- FLASHCARD ---

    fun canNextFlashcard(game: KidsShapesColorsGame): Boolean =
        !game.isCompleted && game.level.mode == EngineMode.FLASHCARD &&
            game.flashcardIndex < game.level.items.size - 1

    fun canPrevFlashcard(game: KidsShapesColorsGame): Boolean =
        !game.isCompleted && game.level.mode == EngineMode.FLASHCARD && game.flashcardIndex > 0

    fun nextItem(game: KidsShapesColorsGame): KidsShapesColorsGame {
        if (game.isCompleted) return game
        return when (game.level.mode) {
            EngineMode.FLASHCARD -> advanceFlashcard(game, forward = true)
            EngineMode.QUIZ, EngineMode.MISSING -> advanceQuiz(game)
            EngineMode.MATCH -> game
        }
    }

    fun prevItem(game: KidsShapesColorsGame): KidsShapesColorsGame {
        if (game.isCompleted || game.level.mode != EngineMode.FLASHCARD) return game
        return advanceFlashcard(game, forward = false)
    }

    private fun advanceFlashcard(game: KidsShapesColorsGame, forward: Boolean): KidsShapesColorsGame {
        val index = game.flashcardIndex
        val newViewed = game.viewedFlashcards + index
        val newIndex = if (forward) index + 1 else index - 1
        val atEnd = forward && index >= game.level.items.size - 1
        val allViewed = newViewed.size >= game.level.items.size
        val now = System.currentTimeMillis()
        return game.copy(
            flashcardIndex = newIndex.coerceIn(0, game.level.items.size - 1),
            viewedFlashcards = newViewed,
            moves = game.moves + 1,
            status = if (atEnd && allViewed) GameStatus.COMPLETED else game.status,
            completedAt = if (atEnd && allViewed) now else game.completedAt,
            lastPlayedAt = now
        )
    }

    // --- QUIZ ---

    fun canAnswer(game: KidsShapesColorsGame): Boolean =
        !game.isCompleted && game.level.mode.isAnswerMode() &&
            !game.awaitingAdvance && game.currentItemIndex < game.level.items.size &&
            game.quizAnswers.getOrNull(game.currentItemIndex) == null

    fun advanceQuiz(game: KidsShapesColorsGame): KidsShapesColorsGame {
        if (!game.awaitingAdvance || !game.level.mode.isAnswerMode()) return game
        val nextIndex = game.currentItemIndex + 1
        val allAnswered = nextIndex >= game.level.items.size
        val now = System.currentTimeMillis()
        return game.copy(
            currentItemIndex = if (allAnswered) game.currentItemIndex else nextIndex,
            awaitingAdvance = false,
            lastAnswerCorrect = null,
            status = if (allAnswered) GameStatus.COMPLETED else game.status,
            completedAt = if (allAnswered) now else game.completedAt,
            lastPlayedAt = now
        )
    }

    fun isCorrect(game: KidsShapesColorsGame, itemIndex: Int, optionIndex: Int): Boolean {
        val item = game.level.items.getOrNull(itemIndex) ?: return false
        return optionIndex == item.correctIndex
    }

    fun submitAnswer(game: KidsShapesColorsGame, optionIndex: Int): KidsShapesColorsGame {
        if (!canAnswer(game)) return game
        val itemIndex = game.currentItemIndex
        if (optionIndex !in 0 until KidsShapesColorsLevel.OPTIONS_PER_QUESTION) return game
        if (optionIndex in game.eliminatedOptions[itemIndex]) return game

        val correct = isCorrect(game, itemIndex, optionIndex)
        val newScore = game.score + if (correct) 1 else 0
        val newStreak = if (correct) game.streak + 1 else 0
        val newBestStreak = maxOf(game.bestStreak, newStreak)

        val newAnswers = game.quizAnswers.toMutableList()
        newAnswers[itemIndex] = optionIndex
        val now = System.currentTimeMillis()

        return game.copy(
            quizAnswers = newAnswers,
            score = newScore,
            streak = newStreak,
            bestStreak = newBestStreak,
            moves = game.moves + 1,
            awaitingAdvance = true,
            lastAnswerCorrect = correct,
            lastPlayedAt = now
        )
    }

    fun selectAnswer(game: KidsShapesColorsGame, optionIndex: Int): KidsShapesColorsGame =
        submitAnswer(game, optionIndex)

    // --- MATCH ---

    fun selectMatchCard(game: KidsShapesColorsGame, cardIndex: Int): KidsShapesColorsGame {
        if (game.isCompleted || game.level.mode != EngineMode.MATCH) return game
        if (cardIndex !in game.level.items.indices) return game
        val item = game.level.items[cardIndex]
        val pairId = item.matchPairId ?: return game
        if (pairId in game.matchedPairs) return game

        val selected = game.selectedMatchCard
        val now = System.currentTimeMillis()

        if (selected == null) {
            return game.copy(selectedMatchCard = cardIndex, lastPlayedAt = now)
        }
        if (selected == cardIndex) {
            return game.copy(selectedMatchCard = null, lastPlayedAt = now)
        }

        val firstItem = game.level.items[selected]
        val firstPairId = firstItem.matchPairId
        if (firstPairId == pairId) {
            val newMatched = game.matchedPairs + pairId
            val allPairIds = game.level.items.mapNotNull { it.matchPairId }.toSet()
            val won = newMatched.size == allPairIds.size
            return game.copy(
                matchedPairs = newMatched,
                selectedMatchCard = null,
                moves = game.moves + 1,
                score = game.score + 1,
                streak = game.streak + 1,
                bestStreak = maxOf(game.bestStreak, game.streak + 1),
                status = if (won) GameStatus.COMPLETED else game.status,
                completedAt = if (won) now else game.completedAt,
                lastPlayedAt = now,
                lastAnswerCorrect = true
            )
        }

        return game.copy(
            selectedMatchCard = null,
            moves = game.moves + 1,
            streak = 0,
            lastAnswerCorrect = false,
            lastPlayedAt = now
        )
    }

    fun checkMatch(game: KidsShapesColorsGame, firstIndex: Int, secondIndex: Int): Boolean {
        val first = game.level.items.getOrNull(firstIndex)?.matchPairId ?: return false
        val second = game.level.items.getOrNull(secondIndex)?.matchPairId ?: return false
        return first == second && firstIndex != secondIndex
    }

    // --- Common ---

    fun isWon(game: KidsShapesColorsGame): Boolean = game.isCompleted

    fun isQuizFinished(game: KidsShapesColorsGame): Boolean =
        game.isCompleted ||
            (game.awaitingAdvance && game.currentItemIndex >= game.level.items.size - 1)

    fun canApplyHint(game: KidsShapesColorsGame): Boolean = when (game.level.mode) {
        EngineMode.QUIZ, EngineMode.MISSING -> canApplyQuizHint(game)
        EngineMode.MATCH -> canApplyMatchHint(game)
        EngineMode.FLASHCARD -> false
    }

    private fun canApplyQuizHint(game: KidsShapesColorsGame): Boolean {
        if (!canAnswer(game)) return false
        val item = currentItem(game) ?: return false
        val eliminated = game.eliminatedOptions[game.currentItemIndex]
        val wrongOptions = (0 until KidsShapesColorsLevel.OPTIONS_PER_QUESTION)
            .filter { it != item.correctIndex && it !in eliminated }
        return wrongOptions.isNotEmpty()
    }

    private fun canApplyMatchHint(game: KidsShapesColorsGame): Boolean {
        if (game.isCompleted) return false
        val allPairIds = game.level.items.mapNotNull { it.matchPairId }.toSet()
        return game.revealedPairIds.size < allPairIds.size
    }

    fun applyHint(game: KidsShapesColorsGame): KidsShapesColorsGame = when (game.level.mode) {
        EngineMode.QUIZ, EngineMode.MISSING -> applyQuizHint(game)
        EngineMode.MATCH -> applyMatchHint(game)
        EngineMode.FLASHCARD -> game
    }

    private fun applyQuizHint(game: KidsShapesColorsGame): KidsShapesColorsGame {
        if (!canApplyQuizHint(game)) return game
        val item = currentItem(game) ?: return game
        val itemIndex = game.currentItemIndex
        val eliminated = game.eliminatedOptions[itemIndex]
        val wrongToEliminate = (0 until KidsShapesColorsLevel.OPTIONS_PER_QUESTION)
            .first { it != item.correctIndex && it !in eliminated }

        val newEliminated = game.eliminatedOptions.toMutableList()
        newEliminated[itemIndex] = eliminated + wrongToEliminate

        return game.copy(
            eliminatedOptions = newEliminated,
            hintsUsed = game.hintsUsed + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    private fun applyMatchHint(game: KidsShapesColorsGame): KidsShapesColorsGame {
        if (!canApplyMatchHint(game)) return game
        val allPairIds = game.level.items.mapNotNull { it.matchPairId }.toSet()
        val unrevealed = allPairIds - game.revealedPairIds - game.matchedPairs
        val pairToReveal = unrevealed.firstOrNull() ?: return game
        return game.copy(
            revealedPairIds = game.revealedPairIds + pairToReveal,
            hintsUsed = game.hintsUsed + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun optimalScore(game: KidsShapesColorsGame): Int = when (game.level.mode) {
        EngineMode.QUIZ, EngineMode.MISSING -> game.level.items.size
        EngineMode.MATCH -> game.level.items.mapNotNull { it.matchPairId }.toSet().size
        EngineMode.FLASHCARD -> game.level.items.size
    }

    fun formatP2PMove(itemIndex: Int, optionIndex: Int): String =
        "answer:$itemIndex:$optionIndex"

    fun parseP2PMove(payload: String): Pair<Int, Int>? {
        if (!payload.startsWith("answer:")) return null
        val parts = payload.removePrefix("answer:").split(":")
        if (parts.size != 2) return null
        val itemIndex = parts[0].toIntOrNull() ?: return null
        val optionIndex = parts[1].toIntOrNull() ?: return null
        return itemIndex to optionIndex
    }

    fun applyRemoteAnswer(game: KidsShapesColorsGame, itemIndex: Int, optionIndex: Int): KidsShapesColorsGame {
        if (itemIndex != game.currentItemIndex) return game
        return submitAnswer(game, optionIndex)
    }

    fun botAnswer(game: KidsShapesColorsGame, accuracy: Float = 0.75f): Int? {
        val item = currentItem(game) ?: return null
        if (!game.level.mode.isAnswerMode()) return null
        val eliminated = game.eliminatedOptions[game.currentItemIndex]
        val available = (0 until KidsShapesColorsLevel.OPTIONS_PER_QUESTION).filter { it !in eliminated }
        if (available.isEmpty()) return null
        return if (kotlin.random.Random.nextFloat() < accuracy) {
            item.correctIndex
        } else {
            available.filter { it != item.correctIndex }.randomOrNull() ?: item.correctIndex
        }
    }
}
