package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalStrings
import com.example.model.Difficulty
import com.example.model.QuestionType
import com.example.model.QuizConfig
import com.example.model.Subject
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.EthioGlassCard
import com.example.ui.components.FuturisticProgressRing
import com.example.ui.theme.LocalEthioColors
import com.example.ui.viewmodel.ActiveQuizSession
import com.example.ui.viewmodel.AiTaskState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    config: QuizConfig,
    genState: AiTaskState<Unit>,
    activeSession: ActiveQuizSession?,
    onConfigChange: ((QuizConfig) -> QuizConfig) -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetSession: () -> Unit
) {
    if (activeSession == null) {
        QuizSetupView(
            config = config,
            genState = genState,
            onConfigChange = onConfigChange,
            onGenerateQuiz = onGenerateQuiz
        )
    } else if (!activeSession.isSubmitted) {
        BackHandler { onResetSession() }
        QuizRunnerView(
            session = activeSession,
            onSelectAnswer = onSelectAnswer,
            onNavigateQuestion = onNavigateQuestion,
            onSubmitQuiz = onSubmitQuiz
        )
    } else {
        BackHandler { onResetSession() }
        QuizResultReviewView(
            session = activeSession,
            onNewQuiz = onResetSession
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizSetupView(
    config: QuizConfig,
    genState: AiTaskState<Unit>,
    onConfigChange: ((QuizConfig) -> QuizConfig) -> Unit,
    onGenerateQuiz: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = strings.quizGeneratorTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (genState is AiTaskState.Error) {
            ErrorRetryCard(message = genState.message, onRetry = onGenerateQuiz)
        }

        EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
            // Grade 9-12
            Text(
                text = strings.selectGrade,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (9..12).forEach { g ->
                    FilterChip(
                        selected = config.grade == g,
                        onClick = { onConfigChange { it.copy(grade = g) } },
                        label = { Text("${strings.gradeWord} $g") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Subject (all 9)
            Text(
                text = strings.selectSubject,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Subject.entries.forEach { subj ->
                    FilterChip(
                        selected = config.subject == subj,
                        onClick = { onConfigChange { it.copy(subject = subj) } },
                        label = { Text(strings.subjectName(subj)) },
                        leadingIcon = {
                            Icon(
                                subj.icon,
                                contentDescription = null,
                                tint = subj.color,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Units 1-10
            Text(
                text = "${strings.selectUnit}: ${strings.unitPrefix} ${config.unit}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..10).forEach { unit ->
                    FilterChip(
                        selected = config.unit == unit,
                        onClick = { onConfigChange { it.copy(unit = unit) } },
                        label = { Text("${strings.unitPrefix} $unit") }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Question count 5-30
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.questionCountLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${config.questionCount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.accentBlue,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = config.questionCount.toFloat(),
                onValueChange = { val rounded = it.roundToInt().coerceIn(5, 30); onConfigChange { c -> c.copy(questionCount = rounded) } },
                valueRange = 5f..30f,
                steps = 24
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(5, 10, 15, 20, 30).forEach { count ->
                    FilterChip(
                        selected = config.questionCount == count,
                        onClick = { onConfigChange { it.copy(questionCount = count) } },
                        label = { Text("$count") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Difficulty
            Text(
                text = strings.selectDifficulty,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Difficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = config.difficulty == diff,
                        onClick = { onConfigChange { it.copy(difficulty = diff) } },
                        label = { Text(strings.difficultyName(diff)) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Question Type
            Text(
                text = strings.selectQuestionType,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestionType.entries.forEach { qt ->
                    FilterChip(
                        selected = config.questionType == qt,
                        onClick = { onConfigChange { it.copy(questionType = qt) } },
                        label = { Text(strings.questionTypeName(qt)) }
                    )
                }
            }
        }

        val isLoading = genState is AiTaskState.Loading
        Button(
            onClick = onGenerateQuiz,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("generate_quiz_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(strings.generatingQuizMsg, maxLines = 1)
            } else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.generateQuizBtn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuizRunnerView(
    session: ActiveQuizSession,
    onSelectAnswer: (Int, Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitQuiz: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current
    val questions = session.quiz.questions
    val q = questions[session.currentQuestionIndex]
    val selectedOption = session.selectedAnswers[q.index]

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(session.startedAtMs) {
        while (true) {
            elapsedSeconds = ((System.currentTimeMillis() - session.startedAtMs) / 1000L).toInt()
            delay(1000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header bar with progress & timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${strings.questionProgress} ${session.currentQuestionIndex + 1} / ${questions.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (session.currentQuestionIndex + 1).toFloat() / questions.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
        )

        // Question card & options
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extra.accentPurple.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = q.topic,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.accentPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = q.questionText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            q.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedOption == idx
                val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectAnswer(q.index, idx) }
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else extra.glassSurface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else extra.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Bottom Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onNavigateQuestion(session.currentQuestionIndex - 1) },
                enabled = session.currentQuestionIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.previous)
            }

            val isLast = session.currentQuestionIndex == questions.lastIndex
            Button(
                onClick = {
                    if (isLast) onSubmitQuiz() else onNavigateQuestion(session.currentQuestionIndex + 1)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag(if (isLast) "quiz_submit_button" else "quiz_next_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isLast) strings.submitQuiz else strings.next)
                Spacer(Modifier.width(6.dp))
                Icon(
                    if (isLast) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun QuizResultReviewView(
    session: ActiveQuizSession,
    onNewQuiz: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current
    val questions = session.quiz.questions
    val correctCount = questions.count { session.selectedAnswers[it.index] == it.correctIndex }
    val accuracy = (correctCount.toFloat() / questions.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = extra.warning
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.quizComplete,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${strings.scoreLabel}: $correctCount / ${questions.size}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "+${session.xpEarned} ${strings.xpLabel} • ${strings.timeTakenLabel}: ${session.durationSeconds}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.accentBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    FuturisticProgressRing(
                        progress = accuracy,
                        size = 84.dp,
                        centerLabel = "${(accuracy * 100).roundToInt()}%"
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onNewQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("quiz_new_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.newQuizBtn, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text(
                text = strings.detailedReview,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(questions, key = { it.index }) { q ->
            val userChoice = session.selectedAnswers[q.index]
            val isCorrect = userChoice == q.correctIndex
            val statusColor = if (isCorrect) extra.success else MaterialTheme.colorScheme.error

            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = statusColor
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${strings.questionProgress} ${q.index + 1} • ${q.topic}",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = q.questionText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                val userText = userChoice?.let { q.options.getOrNull(it) } ?: "—"
                val correctText = q.options.getOrNull(q.correctIndex) ?: "—"
                Text(
                    text = "${strings.yourAnswer}: $userText",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) extra.success else MaterialTheme.colorScheme.error
                )
                if (!isCorrect) {
                    Text(
                        text = "${strings.correctAnswer}: $correctText",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.success,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "${strings.explanationLabel}: ${q.explanation}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
