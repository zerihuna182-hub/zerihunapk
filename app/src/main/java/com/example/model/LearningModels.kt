package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.BiologyColor
import com.example.ui.theme.ChemistryColor
import com.example.ui.theme.EconomicsColor
import com.example.ui.theme.EnglishColor
import com.example.ui.theme.GeographyColor
import com.example.ui.theme.HistoryColor
import com.example.ui.theme.IctColor
import com.example.ui.theme.MathColor
import com.example.ui.theme.PhysicsColor
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Subject(
    val color: Color,
    val icon: ImageVector
) {
    BIOLOGY(BiologyColor, Icons.Rounded.Biotech),
    CHEMISTRY(ChemistryColor, Icons.Rounded.Science),
    PHYSICS(PhysicsColor, Icons.Rounded.Bolt),
    MATHEMATICS(MathColor, Icons.Rounded.Calculate),
    ENGLISH(EnglishColor, Icons.Rounded.AutoStories),
    ICT(IctColor, Icons.Rounded.Computer),
    HISTORY(HistoryColor, Icons.Rounded.AccountBalance),
    GEOGRAPHY(GeographyColor, Icons.Rounded.Public),
    ECONOMICS(EconomicsColor, Icons.Rounded.TrendingUp);

    companion object {
        fun fromRaw(raw: String?): Subject =
            entries.firstOrNull { it.name == raw } ?: BIOLOGY
    }
}

enum class Difficulty(val xpMultiplier: Double) {
    EASY(1.0),
    MEDIUM(1.3),
    HARD(1.6),
    VERY_HARD(2.0);

    companion object {
        fun fromRaw(raw: String?): Difficulty =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class QuestionType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    MIXED;

    companion object {
        fun fromRaw(raw: String?): QuestionType =
            entries.firstOrNull { it.name == raw } ?: MULTIPLE_CHOICE
    }
}

enum class DayOfWeekKey {
    MON, TUE, WED, THU, FRI, SAT, SUN;

    companion object {
        fun fromRaw(raw: String?): DayOfWeekKey =
            entries.firstOrNull { it.name == raw } ?: MON

        fun today(): DayOfWeekKey {
            val cal = java.util.Calendar.getInstance()
            return when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.MONDAY -> MON
                java.util.Calendar.TUESDAY -> TUE
                java.util.Calendar.WEDNESDAY -> WED
                java.util.Calendar.THURSDAY -> THU
                java.util.Calendar.FRIDAY -> FRI
                java.util.Calendar.SATURDAY -> SAT
                else -> SUN
            }
        }
    }
}

enum class AvatarBadge(val key: String, val label: String, val accentHex: Long) {
    QUANTUM_OWL("quantum_owl", "Quantum Owl", 0xFF38BDF8),
    NEBULA_STAR("nebula_star", "Nebula Star", 0xFFA855F7),
    PHOTON_ATOM("photon_atom", "Photon Atom", 0xFF10B981),
    CYBER_LION("cyber_lion", "Cyber Lion", 0xFFF59E0B),
    ATLAS_GLOBE("atlas_globe", "Atlas Globe", 0xFF3B82F6),
    APEX_PRISM("apex_prism", "Apex Prism", 0xFFEC4899);

    companion object {
        fun fromKey(key: String?): AvatarBadge =
            entries.firstOrNull { it.key == key } ?: QUANTUM_OWL
    }
}

data class AchievementDef(
    val code: String,
    val xpBonus: Int
)

object AchievementCatalog {
    val all = listOf(
        AchievementDef("FIRST_QUIZ", 50),
        AchievementDef("QUIZ_MASTER_10", 200),
        AchievementDef("PERFECT_SCORE", 150),
        AchievementDef("STREAK_3", 100),
        AchievementDef("STREAK_7", 250),
        AchievementDef("AI_EXPLORER", 50),
        AchievementDef("PLANNER_PRO", 75),
        AchievementDef("HIGH_XP_1000", 300)
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val grade: Int = 9,
    val school: String? = null,
    val region: String? = null,
    val preferredLanguage: String = "en",
    val dailyGoalMinutes: Int = 45,
    val totalXp: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val averageScore: Double = 0.0,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val avatarKey: String = AvatarBadge.QUANTUM_OWL.key,
    val avatarUri: String? = null,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val level: Int get() = (totalXp / 250L).toInt() + 1
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val grade: Int = 9,
    val school: String = "",
    val avatarKey: String = AvatarBadge.QUANTUM_OWL.key,
    val totalXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val monthlyXp: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val averageAccuracy: Double = 0.0,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = Subject.BIOLOGY.name,
    val grade: Int = 9,
    val unit: Int = 1,
    val difficulty: String = Difficulty.MEDIUM.name,
    val questionType: String = QuestionType.MULTIPLE_CHOICE.name,
    val totalQuestions: Int = 5,
    val correctAnswers: Int = 0,
    val scorePercent: Double = 0.0,
    val xpEarned: Int = 0,
    val durationSeconds: Int = 0,
    val language: String = "en",
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyPlanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = Subject.MATHEMATICS.name,
    val grade: Int = 9,
    val unit: Int = 1,
    val dayOfWeek: String = DayOfWeekKey.MON.name,
    val scheduledTime: String = "18:00",
    val durationMinutes: Int = 45,
    val dailyRecurring: Boolean = false,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiTutorBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = Subject.PHYSICS.name,
    val grade: Int = 10,
    val question: String = "",
    val answer: String = "",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentAchievement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "",
    val xpBonus: Int = 0,
    @ServerTimestamp val unlockedAt: Timestamp? = null
)

// In-memory UI models for Quiz & AI Chat
data class QuizConfig(
    val grade: Int = 10,
    val subject: Subject = Subject.BIOLOGY,
    val unit: Int = 1,
    val questionCount: Int = 10,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val questionType: QuestionType = QuestionType.MIXED
)

data class QuizQuestion(
    val index: Int,
    val questionText: String,
    val type: String, // "MULTIPLE_CHOICE" or "TRUE_FALSE"
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topic: String
)

data class GeneratedQuiz(
    val config: QuizConfig,
    val questions: List<QuizQuestion>
)

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val hasImage: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class SuggestedStudyPlan(
    val title: String,
    val subject: Subject,
    val unit: Int,
    val dayOfWeek: DayOfWeekKey,
    val scheduledTime: String,
    val durationMinutes: Int,
    val dailyRecurring: Boolean
)
