package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.AiLearningRepository
import com.example.firebase.FirestoreRepository
import com.example.i18n.AppLanguage
import com.example.model.AiTutorBookmark
import com.example.model.ChatMessage
import com.example.model.DayOfWeekKey
import com.example.model.Difficulty
import com.example.model.GeneratedQuiz
import com.example.model.LeaderboardEntry
import com.example.model.QuestionType
import com.example.model.QuizAttempt
import com.example.model.QuizConfig
import com.example.model.StudentAchievement
import com.example.model.StudyPlanItem
import com.example.model.Subject
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Streaming(val partialText: String) : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class ActiveQuizSession(
    val quiz: GeneratedQuiz,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val currentQuestionIndex: Int = 0,
    val startedAtMs: Long = System.currentTimeMillis(),
    val isSubmitted: Boolean = false,
    val xpEarned: Int = 0,
    val durationSeconds: Int = 0
)

class StudentDashboardViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val aiRepo: AiLearningRepository,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "StudentDashboardVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        firestoreRepo.observeUserProfile(currentUserId).toUiStateFlow("profile")

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        firestoreRepo.observeQuizAttempts(currentUserId).toUiStateFlow("quiz history")

    val studyPlansState: StateFlow<UiState<List<StudyPlanItem>>> =
        firestoreRepo.observeStudyPlans(currentUserId).toUiStateFlow("study plans")

    val bookmarksState: StateFlow<UiState<List<AiTutorBookmark>>> =
        firestoreRepo.observeAiBookmarks(currentUserId).toUiStateFlow("AI notes")

    val achievementsState: StateFlow<UiState<List<StudentAchievement>>> =
        firestoreRepo.observeAchievements(currentUserId).toUiStateFlow("achievements")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        firestoreRepo.observeLeaderboard(currentUserId).toUiStateFlow("leaderboard")

    // Action snackbar / feedback
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    // AI Tutor state
    private val _tutorSubject = MutableStateFlow(Subject.BIOLOGY)
    val tutorSubject: StateFlow<Subject> = _tutorSubject.asStateFlow()

    private val _tutorGrade = MutableStateFlow(10)
    val tutorGrade: StateFlow<Int> = _tutorGrade.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _tutorAiState = MutableStateFlow<AiTaskState<Unit>>(AiTaskState.Idle)
    val tutorAiState: StateFlow<AiTaskState<Unit>> = _tutorAiState.asStateFlow()

    // Quiz Generator & Runner state
    private val _quizConfig = MutableStateFlow(QuizConfig())
    val quizConfig: StateFlow<QuizConfig> = _quizConfig.asStateFlow()

    private val _quizGenState = MutableStateFlow<AiTaskState<Unit>>(AiTaskState.Idle)
    val quizGenState: StateFlow<AiTaskState<Unit>> = _quizGenState.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    // Planner AI suggestion loading
    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan: StateFlow<Boolean> = _isGeneratingPlan.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun setTutorContext(subject: Subject, grade: Int) {
        _tutorSubject.value = subject
        _tutorGrade.value = grade.coerceIn(9, 12)
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
        _tutorAiState.value = AiTaskState.Idle
    }

    fun updateQuizConfig(transform: (QuizConfig) -> QuizConfig) {
        _quizConfig.value = transform(_quizConfig.value)
    }

    fun saveStudentProfile(
        displayName: String,
        email: String?,
        grade: Int,
        school: String?,
        region: String?,
        language: AppLanguage,
        dailyGoalMinutes: Int,
        avatarKey: String,
        avatarUri: String?,
        notificationsEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = firestoreRepo.saveOrUpdateProfile(
                displayName = displayName,
                email = email,
                grade = grade,
                school = school,
                region = region,
                preferredLanguage = language.code,
                dailyGoalMinutes = dailyGoalMinutes,
                avatarKey = avatarKey,
                avatarUri = avatarUri,
                notificationsEnabled = notificationsEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
            _isSavingProfile.value = false
            result.onSuccess {
                onComplete()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save profile"
            }
        }
    }

    fun syncLanguageToProfile(language: AppLanguage) {
        viewModelScope.launch {
            firestoreRepo.updateLanguagePreference(language.code)
        }
    }

    fun syncNotificationsToProfile(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            firestoreRepo.updateNotificationSettings(enabled, hour, minute)
        }
    }

    fun sendTutorMessage(
        question: String,
        language: AppLanguage,
        attachedImage: Bitmap? = null
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() && attachedImage == null) return
        val effectiveQuestion = cleanQuestion.ifEmpty { "Please analyze and explain the problem in this image." }

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = effectiveQuestion,
            hasImage = attachedImage != null
        )
        val historySnapshot = _chatMessages.value
        _chatMessages.value = historySnapshot + userMsg

        viewModelScope.launch {
            _tutorAiState.value = AiTaskState.Loading
            try {
                val reply = aiRepo.streamTutorReply(
                    historyMessages = historySnapshot,
                    userQuestion = effectiveQuestion,
                    subject = _tutorSubject.value,
                    grade = _tutorGrade.value,
                    language = language,
                    attachedImage = attachedImage,
                    onStreamChunk = { partial ->
                        _tutorAiState.value = AiTaskState.Streaming(partial)
                    }
                )
                val botMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    fromUser = false,
                    text = reply
                )
                _chatMessages.value = _chatMessages.value + botMsg
                _tutorAiState.value = AiTaskState.Success(Unit)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                _tutorAiState.value = AiTaskState.Error("Gemini AI timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor failed", e)
                _tutorAiState.value = AiTaskState.Error(e.localizedMessage ?: "AI Tutor request failed.")
            }
        }
    }

    fun saveAiExplanation(question: String, answer: String, language: AppLanguage) {
        viewModelScope.launch {
            val result = firestoreRepo.saveAiBookmark(
                subject = _tutorSubject.value,
                grade = _tutorGrade.value,
                question = question,
                answer = answer,
                language = language.code
            )
            result.onSuccess {
                _actionMessage.value = "Saved to AI Study Notes"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save note"
            }
        }
    }

    fun deleteAiBookmark(sessionId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteAiBookmark(sessionId).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to delete note"
            }
        }
    }

    fun generateQuiz(language: AppLanguage) {
        val cfg = _quizConfig.value
        viewModelScope.launch {
            _quizGenState.value = AiTaskState.Loading
            try {
                val generated = aiRepo.generateQuiz(cfg, language)
                _activeQuiz.value = ActiveQuizSession(quiz = generated)
                _quizGenState.value = AiTaskState.Success(Unit)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizGenState.value = AiTaskState.Error("Quiz generation timed out. Try fewer questions or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizGenState.value = AiTaskState.Error(e.localizedMessage ?: "Quiz generation failed.")
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _activeQuiz.value ?: return
        if (current.isSubmitted) return
        _activeQuiz.value = current.copy(
            selectedAnswers = current.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun navigateQuizQuestion(newIndex: Int) {
        val current = _activeQuiz.value ?: return
        val clamped = newIndex.coerceIn(0, current.quiz.questions.lastIndex)
        _activeQuiz.value = current.copy(currentQuestionIndex = clamped)
    }

    fun submitActiveQuiz(language: AppLanguage) {
        val session = _activeQuiz.value ?: return
        if (session.isSubmitted) return

        val questions = session.quiz.questions
        val correctCount = questions.count { q ->
            session.selectedAnswers[q.index] == q.correctIndex
        }
        val weakTopics = questions
            .filter { q -> session.selectedAnswers[q.index] != q.correctIndex }
            .map { it.topic }
            .distinct()
        val elapsedSec = ((System.currentTimeMillis() - session.startedAtMs) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        viewModelScope.launch {
            val result = firestoreRepo.recordQuizAttempt(
                subject = session.quiz.config.subject,
                grade = session.quiz.config.grade,
                unit = session.quiz.config.unit,
                difficulty = session.quiz.config.difficulty,
                questionType = session.quiz.config.questionType,
                totalQuestions = questions.size,
                correctAnswers = correctCount,
                durationSeconds = elapsedSec,
                language = language.code,
                weakTopics = weakTopics
            )
            val xp = result.getOrElse {
                _actionMessage.value = it.localizedMessage ?: "Failed to save quiz attempt"
                0
            }
            _activeQuiz.value = session.copy(
                isSubmitted = true,
                xpEarned = xp,
                durationSeconds = elapsedSec
            )
        }
    }

    fun resetQuizSession() {
        _activeQuiz.value = null
        _quizGenState.value = AiTaskState.Idle
    }

    fun addStudyPlan(
        title: String,
        subject: Subject,
        grade: Int,
        unit: Int,
        dayOfWeek: DayOfWeekKey,
        scheduledTime: String,
        durationMinutes: Int,
        dailyRecurring: Boolean
    ) {
        viewModelScope.launch {
            firestoreRepo.addStudyPlan(
                title = title,
                subject = subject,
                grade = grade,
                unit = unit,
                dayOfWeek = dayOfWeek,
                scheduledTime = scheduledTime,
                durationMinutes = durationMinutes,
                dailyRecurring = dailyRecurring
            ).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to add study session"
            }
        }
    }

    fun toggleStudyPlan(planId: String, completed: Boolean) {
        viewModelScope.launch {
            firestoreRepo.toggleStudyPlan(planId, completed).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update study session"
            }
        }
    }

    fun deleteStudyPlan(planId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteStudyPlan(planId).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to delete study session"
            }
        }
    }

    fun generateAiStudyPlan(grade: Int, language: AppLanguage) {
        viewModelScope.launch {
            _isGeneratingPlan.value = true
            try {
                val suggestions = aiRepo.generateStudyPlanSuggestions(grade, language)
                for (item in suggestions) {
                    firestoreRepo.addStudyPlan(
                        title = item.title,
                        subject = item.subject,
                        grade = grade,
                        unit = item.unit,
                        dayOfWeek = item.dayOfWeek,
                        scheduledTime = item.scheduledTime,
                        durationMinutes = item.durationMinutes,
                        dailyRecurring = item.dailyRecurring
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI study plan failed", e)
                _actionMessage.value = e.localizedMessage ?: "Failed to generate AI study plan"
            } finally {
                _isGeneratingPlan.value = false
            }
        }
    }
}
