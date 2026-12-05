package com.example.firebase

import android.content.Context
import com.example.R
import com.example.model.AchievementCatalog
import com.example.model.AiTutorBookmark
import com.example.model.AvatarBadge
import com.example.model.DayOfWeekKey
import com.example.model.Difficulty
import com.example.model.LeaderboardEntry
import com.example.model.QuestionType
import com.example.model.QuizAttempt
import com.example.model.StudentAchievement
import com.example.model.StudyPlanItem
import com.example.model.Subject
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> unwrapFlowError(
        path: String,
        operationType: OperationType,
        uid: String,
        upstream: Flow<T>
    ): Flow<T> = upstream.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.GET,
                uid = uid,
                upstream = db.collection("users").document(uid)
                    .snapshots()
                    .map { snap ->
                        if (snap.exists()) {
                            snap.toObject(
                                UserProfile::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } else {
                            null
                        }
                    }
            )
        )
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/quiz_attempts"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("quiz_attempts")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(
                            QuizAttempt::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    }
            )
        )
    }

    fun observeStudyPlans(userId: String): Flow<List<StudyPlanItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/study_plans"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("study_plans")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(
                            StudyPlanItem::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedWith(compareBy<StudyPlanItem> { it.completed }.thenBy { it.scheduledTime })
                    }
            )
        )
    }

    fun observeAiBookmarks(userId: String): Flow<List<AiTutorBookmark>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/ai_sessions"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("ai_sessions")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(
                            AiTutorBookmark::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    }
            )
        )
    }

    fun observeAchievements(userId: String): Flow<List<StudentAchievement>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/achievements"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("achievements")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(
                            StudentAchievement::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
            )
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "leaderboard"
        emitAll(
            unwrapFlowError(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("leaderboard")
                    .whereEqualTo("publicVisible", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(
                            LeaderboardEntry::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
            )
        )
    }

    suspend fun saveOrUpdateProfile(
        displayName: String,
        email: String?,
        grade: Int,
        school: String?,
        region: String?,
        preferredLanguage: String,
        dailyGoalMinutes: Int,
        avatarKey: String,
        avatarUri: String?,
        notificationsEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().ifBlank { "EthioGenius Student" }.take(80)
            val cleanGrade = grade.coerceIn(9, 12)
            val cleanLang = if (preferredLanguage in listOf("om", "en", "am")) preferredLanguage else "en"
            val cleanGoal = dailyGoalMinutes.coerceIn(5, 480)
            val cleanAvatar = avatarKey.ifBlank { AvatarBadge.QUANTUM_OWL.key }.take(40)
            val cleanSchool = school?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val cleanRegion = region?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
            val cleanEmail = email?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val cleanUri = avatarUri?.trim()?.take(500)?.takeIf { it.isNotEmpty() }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val existingUser = userRef.get().await()

            if (!existingUser.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "grade" to cleanGrade,
                    "school" to cleanSchool,
                    "region" to cleanRegion,
                    "preferredLanguage" to cleanLang,
                    "dailyGoalMinutes" to cleanGoal,
                    "totalXp" to 0L,
                    "quizzesCompleted" to 0L,
                    "averageScore" to 0.0,
                    "currentStreak" to 1L,
                    "longestStreak" to 1L,
                    "avatarKey" to cleanAvatar,
                    "avatarUri" to cleanUri,
                    "notificationsEnabled" to notificationsEnabled,
                    "reminderHour" to reminderHour.coerceIn(0, 23),
                    "reminderMinute" to reminderMinute.coerceIn(0, 59),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(createMap).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "grade" to cleanGrade,
                    "preferredLanguage" to cleanLang,
                    "dailyGoalMinutes" to cleanGoal,
                    "avatarKey" to cleanAvatar,
                    "notificationsEnabled" to notificationsEnabled,
                    "reminderHour" to reminderHour.coerceIn(0, 23),
                    "reminderMinute" to reminderMinute.coerceIn(0, 59),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanEmail != null) updateMap["email"] = cleanEmail
                if (cleanSchool != null) updateMap["school"] = cleanSchool
                if (cleanRegion != null) updateMap["region"] = cleanRegion
                if (cleanUri != null) updateMap["avatarUri"] = cleanUri
                userRef.update(updateMap).await()
            }

            // Sync public leaderboard document (without PII)
            val lbRef = db.collection("leaderboard").document(uid)
            path = lbRef.path
            val existingLb = lbRef.get().await()
            if (!existingLb.exists()) {
                val lbCreate = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "grade" to cleanGrade,
                    "school" to (cleanSchool ?: "Ethiopia"),
                    "avatarKey" to cleanAvatar,
                    "totalXp" to (existingUser.getLong("totalXp") ?: 0L),
                    "weeklyXp" to (existingUser.getLong("totalXp") ?: 0L),
                    "monthlyXp" to (existingUser.getLong("totalXp") ?: 0L),
                    "quizzesCompleted" to (existingUser.getLong("quizzesCompleted") ?: 0L),
                    "averageAccuracy" to (existingUser.getDouble("averageScore") ?: 0.0),
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                lbRef.set(lbCreate).await()
            } else {
                lbRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "grade" to cleanGrade,
                        "school" to (cleanSchool ?: "Ethiopia"),
                        "avatarKey" to cleanAvatar,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguagePreference(languageCode: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanLang = if (languageCode in listOf("om", "en", "am")) languageCode else "en"
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "preferredLanguage" to cleanLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotificationSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "notificationsEnabled" to enabled,
                        "reminderHour" to hour.coerceIn(0, 23),
                        "reminderMinute" to minute.coerceIn(0, 59),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizAttempt(
        subject: Subject,
        grade: Int,
        unit: Int,
        difficulty: Difficulty,
        questionType: QuestionType,
        totalQuestions: Int,
        correctAnswers: Int,
        durationSeconds: Int,
        language: String,
        weakTopics: List<String>
    ): Result<Int> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/quiz_attempts"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(5, 30)
            val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
            val scorePercent = ((safeCorrect.toDouble() / safeTotal) * 1000.0).roundToInt() / 10.0
            val baseXp = (safeCorrect * 15 * difficulty.xpMultiplier).roundToInt() + 20
            val safeXp = baseXp.coerceIn(0, 5000)

            val attemptRef = db.collection("users").document(uid)
                .collection("quiz_attempts").document()
            path = attemptRef.path

            val attemptMap = mapOf(
                "userId" to uid,
                "subject" to subject.name,
                "grade" to grade.coerceIn(9, 12),
                "unit" to unit.coerceIn(1, 10),
                "difficulty" to difficulty.name,
                "questionType" to questionType.name,
                "totalQuestions" to safeTotal,
                "correctAnswers" to safeCorrect,
                "scorePercent" to scorePercent,
                "xpEarned" to safeXp,
                "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                "language" to (if (language in listOf("om", "en", "am")) language else "en"),
                "weakTopics" to weakTopics.distinct().take(10).map { it.take(80) },
                "createdAt" to FieldValue.serverTimestamp()
            )
            attemptRef.set(attemptMap).await()

            // Update user stats
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            val prevCount = userSnap.getLong("quizzesCompleted") ?: 0L
            val prevAvg = userSnap.getDouble("averageScore") ?: 0.0
            val prevXp = userSnap.getLong("totalXp") ?: 0L
            val prevStreak = (userSnap.getLong("currentStreak") ?: 0L).coerceAtLeast(1L)
            val prevLongest = (userSnap.getLong("longestStreak") ?: 1L).coerceAtLeast(prevStreak)

            val newCount = prevCount + 1L
            val newAvg = (((prevAvg * prevCount) + scorePercent) / newCount * 10.0).roundToInt() / 10.0
            var bonusXp = 0

            // Check & unlock achievements
            val unlocked = mutableListOf<String>()
            if (newCount >= 1L) unlocked.add("FIRST_QUIZ")
            if (newCount >= 10L) unlocked.add("QUIZ_MASTER_10")
            if (safeCorrect == safeTotal) unlocked.add("PERFECT_SCORE")
            if (prevStreak >= 3L) unlocked.add("STREAK_3")
            if (prevStreak >= 7L) unlocked.add("STREAK_7")
            if (prevXp + safeXp >= 1000L) unlocked.add("HIGH_XP_1000")

            for (code in unlocked) {
                val def = AchievementCatalog.all.firstOrNull { it.code == code } ?: continue
                val achRef = db.collection("users").document(uid)
                    .collection("achievements").document(code)
                if (!achRef.get().await().exists()) {
                    achRef.set(
                        mapOf(
                            "userId" to uid,
                            "code" to code,
                            "xpBonus" to def.xpBonus,
                            "unlockedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    bonusXp += def.xpBonus
                }
            }

            val totalEarned = safeXp + bonusXp
            val finalXp = prevXp + totalEarned

            if (userSnap.exists()) {
                userRef.update(
                    mapOf(
                        "totalXp" to finalXp,
                        "quizzesCompleted" to newCount,
                        "averageScore" to newAvg,
                        "currentStreak" to prevStreak,
                        "longestStreak" to prevLongest,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Update leaderboard stats
            val lbRef = db.collection("leaderboard").document(uid)
            path = lbRef.path
            val lbSnap = lbRef.get().await()
            if (lbSnap.exists()) {
                val prevWeekly = lbSnap.getLong("weeklyXp") ?: 0L
                val prevMonthly = lbSnap.getLong("monthlyXp") ?: 0L
                lbRef.update(
                    mapOf(
                        "totalXp" to finalXp,
                        "weeklyXp" to (prevWeekly + totalEarned),
                        "monthlyXp" to (prevMonthly + totalEarned),
                        "quizzesCompleted" to newCount,
                        "averageAccuracy" to newAvg,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(totalEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudyPlan(
        title: String,
        subject: Subject,
        grade: Int,
        unit: Int,
        dayOfWeek: DayOfWeekKey,
        scheduledTime: String,
        durationMinutes: Int,
        dailyRecurring: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/study_plans"
        return try {
            val uid = requireUserId()
            val planRef = db.collection("users").document(uid).collection("study_plans").document()
            path = planRef.path
            val cleanTitle = title.trim().ifBlank { "${subject.name} Unit $unit" }.take(120)
            val cleanTime = scheduledTime.trim().ifBlank { "18:00" }.take(20)

            planRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to subject.name,
                    "grade" to grade.coerceIn(9, 12),
                    "unit" to unit.coerceIn(1, 10),
                    "dayOfWeek" to dayOfWeek.name,
                    "scheduledTime" to cleanTime,
                    "durationMinutes" to durationMinutes.coerceIn(5, 240),
                    "dailyRecurring" to dailyRecurring,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyPlan(planId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/study_plans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank()) { "Study plan ID cannot be blank." }
            val planRef = db.collection("users").document(uid).collection("study_plans").document(planId)
            path = planRef.path
            planRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (completed) {
                unlockAchievementInternal(uid, "PLANNER_PRO")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyPlan(planId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/study_plans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank()) { "Study plan ID cannot be blank." }
            val planRef = db.collection("users").document(uid).collection("study_plans").document(planId)
            path = planRef.path
            planRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiBookmark(
        subject: Subject,
        grade: Int,
        question: String,
        answer: String,
        language: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_sessions"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("ai_sessions").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "subject" to subject.name,
                    "grade" to grade.coerceIn(9, 12),
                    "question" to question.trim().ifBlank { "AI Study Note" }.take(1000),
                    "answer" to answer.trim().ifBlank { "-" }.take(8000),
                    "language" to (if (language in listOf("om", "en", "am")) language else "en"),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            unlockAchievementInternal(uid, "AI_EXPLORER")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAiBookmark(sessionId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank())
            val ref = db.collection("users").document(uid).collection("ai_sessions").document(sessionId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun unlockAchievementInternal(uid: String, code: String) {
        val def = AchievementCatalog.all.firstOrNull { it.code == code } ?: return
        val achRef = db.collection("users").document(uid).collection("achievements").document(code)
        if (!achRef.get().await().exists()) {
            achRef.set(
                mapOf(
                    "userId" to uid,
                    "code" to code,
                    "xpBonus" to def.xpBonus,
                    "unlockedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val newXp = (userSnap.getLong("totalXp") ?: 0L) + def.xpBonus
                userRef.update(
                    mapOf(
                        "totalXp" to newXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                val lbRef = db.collection("leaderboard").document(uid)
                val lbSnap = lbRef.get().await()
                if (lbSnap.exists()) {
                    lbRef.update(
                        mapOf(
                            "totalXp" to newXp,
                            "weeklyXp" to ((lbSnap.getLong("weeklyXp") ?: 0L) + def.xpBonus),
                            "monthlyXp" to ((lbSnap.getLong("monthlyXp") ?: 0L) + def.xpBonus),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
    }
}
