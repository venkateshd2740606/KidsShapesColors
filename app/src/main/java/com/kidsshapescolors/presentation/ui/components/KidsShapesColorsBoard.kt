package com.kidsshapescolors.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidsshapescolors.R
import androidx.compose.ui.graphics.Color
import com.kidsshapescolors.domain.model.EngineMode
import com.kidsshapescolors.domain.model.KidsShapesColorsGame
import com.kidsshapescolors.domain.model.LearningLanguage
import com.kidsshapescolors.engine.KidsShapesColorsEngine

private val missingOptionColors = listOf(
    Color(0xFFFF8A65),
    Color(0xFF64B5F6),
    Color(0xFF81C784),
    Color(0xFFBA68C8)
)

@Composable
fun KidsShapesColorsBoard(
    game: KidsShapesColorsGame,
    reducedMotion: Boolean,
    learningLanguage: LearningLanguage = LearningLanguage.ENGLISH,
    onAnswerClick: (Int) -> Unit = {},
    onMatchCardClick: (Int) -> Unit = {},
    onFlashcardNext: () -> Unit = {},
    onFlashcardPrev: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.color_sort)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModuleBadge(game.level.module.displayName)
            LessonTypeChip(game.level.lessonType.displayName)
        }

        val progress = when (game.level.mode) {
            EngineMode.FLASHCARD -> (game.flashcardIndex + 1).toFloat() / game.level.items.size
            EngineMode.QUIZ, EngineMode.MISSING ->
                (game.currentItemIndex.toFloat() / game.level.items.size).coerceIn(0f, 1f)
            EngineMode.MATCH -> game.matchedPairs.size.toFloat() /
                game.level.items.mapNotNull { it.matchPairId }.toSet().size.coerceAtLeast(1)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ScoreBadge(label = stringResource(R.string.score), value = game.score.toString())
            ScoreBadge(
                label = stringResource(R.string.streak),
                value = game.streak.toString(),
                highlight = game.streak > 0
            )
        }

        when (game.level.mode) {
            EngineMode.FLASHCARD -> FlashcardView(game, learningLanguage, onFlashcardNext, onFlashcardPrev)
            EngineMode.QUIZ -> QuizView(game, onAnswerClick)
            EngineMode.MISSING -> MissingView(game, learningLanguage, onAnswerClick)
            EngineMode.MATCH -> MatchView(game, onMatchCardClick)
        }

        if (game.isCompleted) {
            StarRewardBanner()
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun FlashcardView(
    game: KidsShapesColorsGame,
    learningLanguage: LearningLanguage,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val item = game.level.items.getOrNull(game.flashcardIndex) ?: return
    val subtitle = item.localizedLabel(learningLanguage) ?: item.promptHi
    LargeCard(emoji = item.emoji, title = item.promptEn, subtitle = subtitle)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrev,
            enabled = KidsShapesColorsEngine.canPrevFlashcard(game)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        Text(
            text = stringResource(
                R.string.question_progress,
                game.flashcardIndex + 1,
                game.level.items.size
            ),
            style = MaterialTheme.typography.labelLarge
        )
        IconButton(
            onClick = onNext,
            enabled = KidsShapesColorsEngine.canNextFlashcard(game) || game.flashcardIndex == game.level.items.size - 1
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(R.string.next_level))
        }
    }

    if (game.flashcardIndex == game.level.items.size - 1 && !game.isCompleted) {
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.puzzle_solved))
        }
    }
}

@Composable
private fun QuizView(game: KidsShapesColorsGame, onAnswerClick: (Int) -> Unit) {
    val item = game.currentItem ?: return
    val itemIndex = game.currentItemIndex
    val eliminated = game.eliminatedOptions.getOrElse(itemIndex) { emptySet() }
    val wasAnswered = game.quizAnswers.getOrNull(itemIndex) != null || game.awaitingAdvance
    val selectedAnswer = game.quizAnswers.getOrNull(itemIndex)

    Text(
        text = stringResource(R.string.question_progress, itemIndex + 1, game.level.items.size),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )

    LargeCard(emoji = item.emoji, title = item.promptEn, subtitle = item.promptHi)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item.options.forEachIndexed { index, option ->
            val isEliminated = index in eliminated
            val showResult = wasAnswered
            val isCorrect = index == item.correctIndex
            AnswerOption(
                label = option,
                enabled = !isEliminated && !wasAnswered,
                eliminated = isEliminated,
                showCorrect = showResult && isCorrect,
                showWrong = showResult && selectedAnswer == index && !isCorrect,
                onClick = { onAnswerClick(index) }
            )
        }
    }
}

@Composable
private fun MissingView(
    game: KidsShapesColorsGame,
    learningLanguage: LearningLanguage,
    onAnswerClick: (Int) -> Unit
) {
    val item = game.currentItem ?: return
    val itemIndex = game.currentItemIndex
    val eliminated = game.eliminatedOptions.getOrElse(itemIndex) { emptySet() }
    val wasAnswered = game.quizAnswers.getOrNull(itemIndex) != null || game.awaitingAdvance
    val selectedAnswer = game.quizAnswers.getOrNull(itemIndex)
    val showStarFeedback = wasAnswered && game.lastAnswerCorrect == true
    val localizedHint = when (learningLanguage) {
        LearningLanguage.ENGLISH -> null
        LearningLanguage.HINDI -> item.promptHi
        else -> item.localizedLabel(learningLanguage)
    }

    Text(
        text = stringResource(R.string.missing_prompt_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )

    Text(
        text = stringResource(R.string.question_progress, itemIndex + 1, game.level.items.size),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = item.emoji, fontSize = 64.sp)
            MissingPromptText(prompt = item.promptEn)
            localizedHint?.let { hint ->
                Text(
                    text = hint,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showStarFeedback) {
                Row(horizontalArrangement = Arrangement.Center) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item.options.forEachIndexed { index, option ->
            val isEliminated = index in eliminated
            val showResult = wasAnswered
            val isCorrect = index == item.correctIndex
            MissingAnswerOption(
                label = option,
                accentColor = missingOptionColors[index % missingOptionColors.size],
                enabled = !isEliminated && !wasAnswered,
                eliminated = isEliminated,
                showCorrect = showResult && isCorrect,
                showWrong = showResult && selectedAnswer == index && !isCorrect,
                onClick = { onAnswerClick(index) }
            )
        }
    }
}

@Composable
private fun MissingPromptText(prompt: String) {
    val parts = prompt.split("_")
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        parts.forEachIndexed { index, part ->
            if (part.isNotEmpty()) {
                Text(
                    text = part,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            if (index < parts.lastIndex) {
                Text(
                    text = "_",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MissingAnswerOption(
    label: String,
    accentColor: Color,
    enabled: Boolean,
    eliminated: Boolean,
    showCorrect: Boolean,
    showWrong: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        showCorrect -> MaterialTheme.colorScheme.primaryContainer
        showWrong -> MaterialTheme.colorScheme.errorContainer
        eliminated -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
        else -> accentColor.copy(alpha = 0.22f)
    }
    val borderColor = when {
        showCorrect -> MaterialTheme.colorScheme.primary
        showWrong -> MaterialTheme.colorScheme.error
        else -> accentColor
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled) { onClick() }
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (eliminated) "— $label" else label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (eliminated) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            if (showCorrect) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchView(game: KidsShapesColorsGame, onMatchCardClick: (Int) -> Unit) {
    Text(
        text = stringResource(R.string.match_pairs),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        game.level.items.forEachIndexed { index, item ->
            val pairId = item.matchPairId ?: return@forEachIndexed
            val isMatched = pairId in game.matchedPairs
            val isSelected = game.selectedMatchCard == index
            val isRevealed = pairId in game.revealedPairIds
            val faceUp = isMatched || isSelected || isRevealed
            MatchCard(
                emoji = if (faceUp) item.emoji else "❓",
                label = if (faceUp) item.promptEn else "???",
                matched = isMatched,
                selected = isSelected,
                onClick = { if (!isMatched) onMatchCardClick(index) }
            )
        }
    }
}

@Composable
private fun LargeCard(emoji: String, title: String, subtitle: String?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = emoji, fontSize = 72.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MatchCard(
    emoji: String,
    label: String,
    matched: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        matched -> MaterialTheme.colorScheme.primary
        selected -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    }
    val backgroundColor = when {
        matched -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        selected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(enabled = !matched) { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 32.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun StarRewardBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp).padding(horizontal = 4.dp)
                )
            }
            Text(
                text = stringResource(R.string.congratulations),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun ModuleBadge(module: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = module,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun LessonTypeChip(label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun ScoreBadge(label: String, value: String, highlight: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AnswerOption(
    label: String,
    enabled: Boolean,
    eliminated: Boolean,
    showCorrect: Boolean,
    showWrong: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        showCorrect -> MaterialTheme.colorScheme.primaryContainer
        showWrong -> MaterialTheme.colorScheme.errorContainer
        eliminated -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = when {
        showCorrect -> MaterialTheme.colorScheme.primary
        showWrong -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled) { onClick() }
            .padding(16.dp)
    ) {
        Text(
            text = if (eliminated) "— $label" else label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (eliminated) {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
