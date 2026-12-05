package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalStrings
import com.example.model.DayOfWeekKey
import com.example.model.Difficulty
import com.example.model.QuizAttempt
import com.example.model.StudyPlanItem
import com.example.model.Subject
import com.example.model.UserProfile
import com.example.ui.components.EthioGlassCard
import com.example.ui.theme.LocalEthioColors
import kotlin.math.roundToInt

@Composable
fun PlannerAndAnalyticsScreen(
    profile: UserProfile,
    studyPlans: List<StudyPlanItem>,
    quizAttempts: List<QuizAttempt>,
    isGeneratingPlan: Boolean,
    onAddPlan: (String, Subject, Int, Int, DayOfWeekKey, String, Int, Boolean) -> Unit,
    onTogglePlan: (String, Boolean) -> Unit,
    onDeletePlan: (String) -> Unit,
    onGenerateAiPlan: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.plannerTab) },
                icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.analyticsTab) },
                icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) }
            )
        }

        if (selectedTab == 0) {
            StudyPlannerContent(
                profile = profile,
                studyPlans = studyPlans,
                isGeneratingPlan = isGeneratingPlan,
                onAddPlan = onAddPlan,
                onTogglePlan = onTogglePlan,
                onDeletePlan = onDeletePlan,
                onGenerateAiPlan = onGenerateAiPlan
            )
        } else {
            AnalyticsAndHistoryContent(
                profile = profile,
                quizAttempts = quizAttempts
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyPlannerContent(
    profile: UserProfile,
    studyPlans: List<StudyPlanItem>,
    isGeneratingPlan: Boolean,
    onAddPlan: (String, Subject, Int, Int, DayOfWeekKey, String, Int, Boolean) -> Unit,
    onTogglePlan: (String, Boolean) -> Unit,
    onDeletePlan: (String) -> Unit,
    onGenerateAiPlan: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current

    var isWeeklyView by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf(DayOfWeekKey.today()) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredPlans = if (!isWeeklyView) {
        val today = DayOfWeekKey.today().name
        studyPlans.filter { it.dailyRecurring || it.dayOfWeek == today }
    } else {
        studyPlans.filter { it.dailyRecurring || it.dayOfWeek == selectedDay.name }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !isWeeklyView,
                    onClick = { isWeeklyView = false },
                    label = { Text(strings.dailyFilter) }
                )
                FilterChip(
                    selected = isWeeklyView,
                    onClick = { isWeeklyView = true },
                    label = { Text(strings.weeklyFilter) }
                )
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onGenerateAiPlan,
                    enabled = !isGeneratingPlan,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("planner_ai_suggest_button")
                ) {
                    if (isGeneratingPlan) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(strings.aiSuggestPlan)
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("planner_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addStudyPlan)
                }
            }
        }

        if (isWeeklyView) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeekKey.entries.forEach { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(strings.dayName(day)) }
                        )
                    }
                }
            }
        }

        if (filteredPlans.isEmpty()) {
            item {
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = extra.accentBlue,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = strings.emptyPlannerTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredPlans, key = { it.id }) { plan ->
                val subj = Subject.fromRaw(plan.subject)
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = plan.completed,
                            onCheckedChange = { checked -> onTogglePlan(plan.id, checked) }
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(subj.color)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (plan.completed) TextDecoration.LineThrough else null
                            )
                            Text(
                                text = "${strings.subjectName(subj)} • ${strings.unitPrefix} ${plan.unit} • ${plan.scheduledTime} (${plan.durationMinutes} ${strings.minutesShort})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeletePlan(plan.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = strings.deleteBtn
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(Subject.MATHEMATICS) }
        var unit by remember { mutableIntStateOf(1) }
        var day by remember { mutableStateOf(selectedDay) }
        var time by remember { mutableStateOf("18:00") }
        var duration by remember { mutableFloatStateOf(45f) }
        var dailyRecurring by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addStudyPlan) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text(strings.sessionTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Subject.entries.take(6).forEach { s ->
                            FilterChip(
                                selected = subject == s,
                                onClick = { subject = s },
                                label = { Text(strings.subjectName(s)) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DayOfWeekKey.entries.forEach { d ->
                            FilterChip(
                                selected = day == d,
                                onClick = { day = d },
                                label = { Text(strings.dayName(d)) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = time,
                        onValueChange = { if (it.length <= 20) time = it },
                        label = { Text(strings.scheduledTimeLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("${strings.durationMinLabel}: ${duration.roundToInt()} ${strings.minutesShort}")
                    Slider(
                        value = duration,
                        onValueChange = { duration = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.dailyRecurringLabel)
                        Switch(checked = dailyRecurring, onCheckedChange = { dailyRecurring = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddPlan(
                            title.ifBlank { "${strings.subjectName(subject)} ${strings.unitPrefix} $unit" },
                            subject,
                            profile.grade,
                            unit,
                            day,
                            time,
                            duration.roundToInt(),
                            dailyRecurring
                        )
                        showAddDialog = false
                    }
                ) {
                    Text(strings.saveBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }
}

@Composable
private fun AnalyticsAndHistoryContent(
    profile: UserProfile,
    quizAttempts: List<QuizAttempt>
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.analyticsOverview,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard(
                    label = strings.quizzesDone,
                    value = "${profile.quizzesCompleted}",
                    accent = extra.accentBlue,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = strings.recentAccuracy,
                    value = "${profile.averageScore.roundToInt()}%",
                    accent = extra.success,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = strings.xpLabel,
                    value = "${profile.totalXp}",
                    accent = extra.accentPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (quizAttempts.isEmpty()) {
            item {
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = null,
                            tint = extra.accentPurple,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = strings.emptyAnalyticsTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Compose Canvas Trend Chart for Recent Scores
            item {
                val recentPoints = quizAttempts.take(10).reversed().map { it.scorePercent.toFloat() }
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.accuracyLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    val lineColor = extra.accentBlue
                    val glowColor = extra.accentPurple
                    val gridColor = MaterialTheme.colorScheme.outlineVariant
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val stepY = size.height / 4f
                        for (i in 0..4) {
                            val y = i * stepY
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                        }
                        if (recentPoints.size >= 2) {
                            val stepX = size.width / (recentPoints.size - 1).coerceAtLeast(1)
                            val path = Path()
                            recentPoints.forEachIndexed { idx, score ->
                                val x = idx * stepX
                                val y = size.height - (score.coerceIn(0f, 100f) / 100f) * size.height
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(
                                    color = glowColor,
                                    radius = 7f,
                                    center = Offset(x, y)
                                )
                            }
                            drawPath(
                                path = path,
                                brush = Brush.horizontalGradient(listOf(lineColor, glowColor)),
                                style = Stroke(width = 5f, cap = StrokeCap.Round)
                            )
                        } else if (recentPoints.size == 1) {
                            val y = size.height - (recentPoints.first().coerceIn(0f, 100f) / 100f) * size.height
                            drawCircle(
                                color = lineColor,
                                radius = 10f,
                                center = Offset(size.width / 2f, y)
                            )
                        }
                    }
                }
            }

            // Subject Mastery Bars
            item {
                val bySubject = quizAttempts.groupBy { Subject.fromRaw(it.subject) }
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.subjectMastery,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    bySubject.forEach { (subj, attempts) ->
                        val avg = attempts.map { it.scorePercent }.average().toFloat()
                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.subjectName(subj)} (${attempts.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${avg.roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subj.color
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (avg / 100f).coerceIn(0f, 1f) },
                                color = subj.color,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = strings.recentQuizHistory,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(quizAttempts, key = { it.id }) { attempt ->
                val subj = Subject.fromRaw(attempt.subject)
                val diff = Difficulty.fromRaw(attempt.difficulty)
                EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.subjectName(subj)} • ${strings.gradeWord} ${attempt.grade} (${strings.unitPrefix} ${attempt.unit})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.difficultyName(diff)} • ${attempt.correctAnswers}/${attempt.totalQuestions} • +${attempt.xpEarned} ${strings.xpLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = subj.color.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, subj.color.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "${attempt.scorePercent.roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = subj.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    EthioGlassCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
