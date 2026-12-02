package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.model.AccountStatus
import com.example.domain.model.AdminQuizRecord
import com.example.domain.model.AdminUserDetailBundle
import com.example.domain.model.FlashcardProgressState
import com.example.domain.model.MissionProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SrsRating
import com.example.domain.model.SurvivalPhrase
import com.example.domain.model.UserProfileData
import com.example.domain.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

internal fun FirestoreUserProfile.toDomain(fallbackUid: String = id): UserProfileData {
    val regMs = (registrationDate ?: createdAt)?.toDate()?.time ?: 0L
    val loginMs = (lastLoginAt ?: updatedAt ?: createdAt)?.toDate()?.time ?: 0L
    val activityMs = (lastActivityAt ?: updatedAt ?: createdAt)?.toDate()?.time ?: 0L
    return UserProfileData(
        userId = userId.ifBlank { fallbackUid },
        email = email,
        displayName = displayName,
        role = UserRole.fromCode(role),
        accountStatus = AccountStatus.fromCode(accountStatus),
        nativeLanguage = NativeLanguage.fromCode(nativeLanguage),
        xpPoints = xpPoints.toInt(),
        dailyStreak = dailyStreak.toInt(),
        dailyGoalXp = dailyGoalXp.toInt(),
        lastStudyDayKst = lastStudyDayKst,
        dnaScore = dnaScore.toInt(),
        biometricEnabled = biometricEnabled,
        reminderEnabled = reminderEnabled,
        completedMissionsCount = completedMissionsCount.toInt(),
        masteredFlashcardsCount = masteredFlashcardsCount.toInt(),
        quizzesCompletedCount = quizzesCompletedCount.toInt(),
        registrationEpochMs = regMs,
        lastLoginEpochMs = loginMs,
        lastActivityEpochMs = activityMs,
    )
}

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    companion object {
        private const val INITIAL_ADMIN_EMAIL = "latifulakhter@gmail.com"
    }

    private fun requireSignedInAdminUid(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Administrator must be signed in.")
    }

    /**
     * Checks Firestore /admins/{uid} and /users/{uid}.role without relying on hardcoded credentials.
     * For the verified runtime project owner email, safely registers their initial /admins/{uid}
     * document (which is strictly verified server-side in firestore.rules via email_verified == true).
     */
    suspend fun verifyAdminAccess(uid: String): Boolean {
        val currentUser = auth.currentUser ?: return false
        if (currentUser.uid != uid || uid.isBlank()) return false

        return try {
            val adminDoc = db.collection("admins").document(uid).get().await()
            if (adminDoc.exists() && adminDoc.getString("role") == UserRole.ADMIN.code) {
                return true
            }

            if (currentUser.isEmailVerified &&
                currentUser.email.equals(INITIAL_ADMIN_EMAIL, ignoreCase = true)
            ) {
                val safeEmail = currentUser.email.orEmpty().trim().take(160)
                val safeName = currentUser.displayName?.takeIf { it.isNotBlank() }
                    ?: safeEmail.substringBefore('@').ifBlank { "Administrator" }
                db.collection("admins").document(uid).set(
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeName.take(80),
                        "role" to UserRole.ADMIN.code,
                        "grantedBy" to "VERIFIED_BOOTSTRAP",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()

                val userDocRef = db.collection("users").document(uid)
                val userSnap = userDocRef.get().await()
                if (userSnap.exists() && userSnap.getString("role") != UserRole.ADMIN.code) {
                    userDocRef.update(
                        mapOf(
                            "role" to UserRole.ADMIN.code,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
                return true
            }

            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    fun observeAllUsers(): Flow<List<UserProfileData>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val dto = doc.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                        dto?.toDomain(fallbackUid = doc.id)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "users")
                    }
                    throw error
                },
        )
    }

    suspend fun fetchUserActivityBundle(targetUserId: String): Result<AdminUserDetailBundle> {
        requireSignedInAdminUid()
        if (targetUserId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid targetUserId"))
        }
        val baseRef = db.collection("users").document(targetUserId)
        return try {
            val flashcardsSnap = baseRef.collection("flashcard_progress").get().await()
            val flashcards = flashcardsSnap.toObjects(
                FirestoreFlashcardProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                FlashcardProgressState(
                    phraseId = dto.phraseId.ifBlank { dto.id },
                    repetitions = dto.repetitions.toInt(),
                    intervalDays = dto.intervalDays.toInt(),
                    easeFactor = dto.easeFactor,
                    lastRating = SrsRating.fromCode(dto.lastRating),
                    nextReviewEpochMs = dto.nextReviewEpochMs,
                    mastered = dto.mastered,
                )
            }

            val missionsSnap = baseRef.collection("missions").get().await()
            val missions = missionsSnap.toObjects(
                FirestoreMissionProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                MissionProgressState(
                    missionId = dto.missionId.ifBlank { dto.id },
                    completedSteps = dto.completedSteps.toInt(),
                    totalSteps = dto.totalSteps.toInt(),
                    completed = dto.completed,
                    xpEarned = dto.xpEarned.toInt(),
                )
            }

            val mistakesSnap = baseRef.collection("mistakes").get().await()
            val mistakes = mistakesSnap.toObjects(
                FirestoreMistakeRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                MistakeItem(
                    id = dto.id,
                    phraseId = dto.phraseId.ifBlank { dto.id },
                    hangul = dto.hangul,
                    english = dto.english,
                    bengali = dto.bengali,
                    category = MistakeCategory.fromCode(dto.category),
                    errorCount = dto.errorCount.toInt(),
                    resolved = dto.resolved,
                )
            }

            val quizSnap = baseRef.collection("quiz_results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            val quizzes = quizSnap.toObjects(
                FirestoreQuizResult::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                AdminQuizRecord(
                    id = dto.id,
                    quizType = dto.quizType,
                    scorePercent = dto.scorePercent.toInt(),
                    correctCount = dto.correctCount.toInt(),
                    totalQuestions = dto.totalQuestions.toInt(),
                    xpEarned = dto.xpEarned.toInt(),
                    createdEpochMs = dto.createdAt?.toDate()?.time ?: 0L,
                )
            }

            val suggestedSnap = baseRef.collection("suggested_phrases").get().await()
            val suggested = suggestedSnap.toObjects(
                FirestoreSuggestedPhrase::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                SurvivalPhrase(
                    id = dto.id,
                    hangul = dto.hangul,
                    casualHangul = dto.hangul,
                    romanization = dto.romanization,
                    english = dto.english,
                    bengali = dto.bengali,
                    category = dto.category,
                    mistakeCategory = MistakeCategory.SURVIVAL,
                    etiquetteNote = "User-added custom phrase",
                    isCustom = true,
                )
            }

            Result.success(
                AdminUserDetailBundle(
                    flashcards = flashcards,
                    missions = missions,
                    mistakes = mistakes,
                    quizResults = quizzes,
                    suggestedPhrases = suggested,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun updateUserProfileByAdmin(
        targetUserId: String,
        displayName: String,
        nativeLanguage: NativeLanguage,
        dailyGoalXp: Int,
        xpPoints: Int,
        dnaScore: Int,
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireSignedInAdminUid()
            val cleanName = displayName.trim()
            if (cleanName.isEmpty() || cleanName.length > 80) {
                return Result.failure(IllegalArgumentException("Display name must be 1–80 characters."))
            }
            val safeGoal = dailyGoalXp.coerceIn(10, 2000).toLong()
            val safeXp = xpPoints.coerceIn(0, 10_000_000).toLong()
            val safeDna = dnaScore.coerceIn(0, 100).toLong()

            db.collection("users").document(targetUserId).update(
                mapOf(
                    "displayName" to cleanName,
                    "nativeLanguage" to nativeLanguage.code,
                    "dailyGoalXp" to safeGoal,
                    "xpPoints" to safeXp,
                    "dnaScore" to safeDna,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserAccountStatus(
        targetUserId: String,
        status: AccountStatus,
    ): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            val adminUid = requireSignedInAdminUid()
            if (targetUserId == adminUid && status == AccountStatus.DEACTIVATED) {
                return Result.failure(IllegalStateException("Administrators cannot deactivate their own active account."))
            }
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "accountStatus" to status.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserRole(
        targetUser: UserProfileData,
        newRole: UserRole,
    ): Result<Unit> {
        val targetId = targetUser.userId
        val path = "users/$targetId"
        return try {
            val adminUid = requireSignedInAdminUid()
            if (targetId == adminUid && newRole != UserRole.ADMIN) {
                return Result.failure(IllegalStateException("Administrators cannot revoke their own admin access."))
            }
            if (newRole == UserRole.ADMIN) {
                val safeEmail = targetUser.email.trim().ifBlank { "$targetId@users.hangulmate.app" }.take(160)
                val safeName = targetUser.displayName.trim().ifBlank { "Admin" }.take(80)
                db.collection("admins").document(targetId).set(
                    mapOf(
                        "userId" to targetId,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to UserRole.ADMIN.code,
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val adminRef = db.collection("admins").document(targetId)
                if (adminRef.get().await().exists()) {
                    adminRef.delete().await()
                }
            }

            db.collection("users").document(targetId).update(
                mapOf(
                    "role" to newRole.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
