package com.example.firebase

import android.graphics.Bitmap
import android.util.Log
import com.example.i18n.AppLanguage
import com.example.model.ChatMessage
import com.example.model.DayOfWeekKey
import com.example.model.Difficulty
import com.example.model.GeneratedQuiz
import com.example.model.QuestionType
import com.example.model.QuizConfig
import com.example.model.QuizQuestion
import com.example.model.Subject
import com.example.model.SuggestedStudyPlan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiLearningRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiLearningRepository {

    private val tutorSystemInstruction = content {
        text(
            "You are ETHIOGENIUS, an expert, encouraging high school tutor for Ethiopian Grades 9–12 students. " +
                "Cover Ethiopian secondary curriculum subjects: Biology, Chemistry, Physics, Mathematics, English, ICT, History, Geography, and Economics. " +
                "Give clear, accurate, step-by-step explanations with formulas or examples relevant to Ethiopia when helpful. " +
                "Always reply in the exact language requested by the prompt (Afaan Oromoo, English, or Amharic)."
        )
    }

    private fun createTutorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTutorModel by lazy {
        createTutorModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTutorModel by lazy {
        createTutorModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionText" to Schema.string(description = "The curriculum quiz question"),
                        "type" to Schema.enumeration(
                            values = listOf("MULTIPLE_CHOICE", "TRUE_FALSE"),
                            description = "Question format"
                        ),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "4 answer choices for MULTIPLE_CHOICE or 2 choices [True, False] (localized) for TRUE_FALSE"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct option"),
                        "explanation" to Schema.string(description = "Clear pedagogical explanation of why the answer is correct"),
                        "topic" to Schema.string(description = "Short topic tag within the unit")
                    )
                ),
                description = "List of generated questions"
            )
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel by lazy {
        createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val plannerSchema = Schema.obj(
        properties = mapOf(
            "sessions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Concise study session title"),
                        "subject" to Schema.enumeration(
                            values = Subject.entries.map { it.name },
                            description = "Subject enum name"
                        ),
                        "unit" to Schema.integer(description = "Unit number 1 to 10"),
                        "dayOfWeek" to Schema.enumeration(
                            values = DayOfWeekKey.entries.map { it.name },
                            description = "Day of week"
                        ),
                        "scheduledTime" to Schema.string(description = "Time in HH:mm 24h format"),
                        "durationMinutes" to Schema.integer(description = "Duration between 20 and 90"),
                        "dailyRecurring" to Schema.boolean(description = "True if daily habit, false if weekly")
                    )
                )
            )
        )
    )

    private fun createPlannerModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = plannerSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPlannerModel by lazy {
        createPlannerModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackPlannerModel by lazy {
        createPlannerModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        historyMessages: List<ChatMessage>,
        userQuestion: String,
        subject: Subject,
        grade: Int,
        language: AppLanguage,
        attachedImage: Bitmap?,
        onStreamChunk: (String) -> Unit
    ): String {
        val sdkHistory = historyMessages.takeLast(8).map { msg ->
            content(if (msg.fromUser) "user" else "model") {
                text(msg.text)
            }
        }

        val promptText = buildString {
            append("[Context: Ethiopian Grade $grade ${subject.name} | Respond strictly in ${language.aiPromptName}]\n")
            append(userQuestion)
        }

        val messageContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(promptText)
        }

        return runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(messageContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamChunk(accumulated.toString())
                }
            }
            val result = accumulated.toString().trim()
            if (result.isEmpty()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
            result
        }
    }

    suspend fun generateQuiz(
        config: QuizConfig,
        language: AppLanguage
    ): GeneratedQuiz {
        val typeInstruction = when (config.questionType) {
            QuestionType.MULTIPLE_CHOICE -> "All ${config.questionCount} questions MUST be MULTIPLE_CHOICE with exactly 4 options."
            QuestionType.TRUE_FALSE -> "All ${config.questionCount} questions MUST be TRUE_FALSE with exactly 2 options (localized True and False)."
            QuestionType.MIXED -> "Mix MULTIPLE_CHOICE (4 options) and TRUE_FALSE (2 options) roughly 70/30 across all ${config.questionCount} questions."
        }

        val prompt = """
            Generate exactly ${config.questionCount} curriculum-aligned quiz questions for an Ethiopian Grade ${config.grade} student.
            Subject: ${config.subject.name}
            Unit: Unit ${config.unit} (out of Units 1–10 of Ethiopian Grade ${config.grade} ${config.subject.name})
            Difficulty: ${config.difficulty.name}
            Question Format: $typeInstruction
            Language: Write every questionText, option, explanation, and topic strictly in ${language.aiPromptName}.
            Ensure correctIndex is valid (0..options.size-1) and explanations are clear, educational, and accurate.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model returned empty quiz JSON.")
        }

        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("questions")
        val questions = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val qText = obj.getString("questionText")
                val qType = obj.optString("type", "MULTIPLE_CHOICE")
                val optsJson = obj.getJSONArray("options")
                val options = (0 until optsJson.length()).map { optsJson.getString(it) }
                val safeCorrect = obj.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))
                val explanation = obj.optString("explanation", "")
                val topic = obj.optString("topic", "Unit ${config.unit}")
                if (options.isNotEmpty() && qText.isNotBlank()) {
                    add(
                        QuizQuestion(
                            index = i,
                            questionText = qText,
                            type = qType,
                            options = options,
                            correctIndex = safeCorrect,
                            explanation = explanation,
                            topic = topic
                        )
                    )
                }
            }
        }

        if (questions.isEmpty()) {
            throw IllegalStateException("No valid quiz questions returned.")
        }

        return GeneratedQuiz(config = config, questions = questions)
    }

    suspend fun generateStudyPlanSuggestions(
        grade: Int,
        language: AppLanguage
    ): List<SuggestedStudyPlan> {
        val prompt = """
            Create 4 balanced daily and weekly study sessions for an Ethiopian Grade $grade student preparing across key subjects (Biology, Chemistry, Physics, Mathematics, English, ICT, History, Geography, Economics).
            Write the session titles strictly in ${language.aiPromptName}.
            Spread days across MON..SUN and times like 17:30, 19:00, 08:30.
        """.trimIndent()

        val jsonString = runWithFallback(primaryPlannerModel, fallbackPlannerModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model returned empty planner JSON.")
        }

        val root = JSONObject(jsonString)
        val arr = root.getJSONArray("sessions")
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    SuggestedStudyPlan(
                        title = obj.optString("title", "Smart Study Session").take(120),
                        subject = Subject.fromRaw(obj.optString("subject")),
                        unit = obj.optInt("unit", 1).coerceIn(1, 10),
                        dayOfWeek = DayOfWeekKey.fromRaw(obj.optString("dayOfWeek")),
                        scheduledTime = obj.optString("scheduledTime", "18:00").take(20),
                        durationMinutes = obj.optInt("durationMinutes", 45).coerceIn(15, 180),
                        dailyRecurring = obj.optBoolean("dailyRecurring", false)
                    )
                )
            }
        }
    }
}
