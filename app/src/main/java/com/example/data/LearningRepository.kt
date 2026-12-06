package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.prefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "yusuf_learn_prefs")

class PreferencesRepository(private val appContext: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val VOICE_LANGUAGE = stringPreferencesKey("voice_language")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val AUTO_EVOLVE_AGENTS = booleanPreferencesKey("auto_evolve_agents")
        val REVIEW_QUEUE = stringSetPreferencesKey("spaced_review_queue")
        val PLACED_STICKERS = stringPreferencesKey("placed_stickers_v1")
        val PLAYROOM_THEME = stringPreferencesKey("playroom_theme_v1")
        val SEEN_BADGE_IDS = stringSetPreferencesKey("seen_digital_badges_v1")
    }

    val preferencesFlow: Flow<LocalPreferences> = appContext.prefsDataStore.data.map { prefs ->
        LocalPreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            voiceLanguage = prefs[Keys.VOICE_LANGUAGE] ?: "bn",
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            autoEvolveAgents = prefs[Keys.AUTO_EVOLVE_AGENTS] ?: true,
            reviewQueue = prefs[Keys.REVIEW_QUEUE] ?: emptySet(),
            placedStickersEncoded = prefs[Keys.PLACED_STICKERS] ?: "",
            playroomThemeId = prefs[Keys.PLAYROOM_THEME] ?: "cozy_room",
            seenBadgeIds = prefs[Keys.SEEN_BADGE_IDS] ?: emptySet()
        )
    }

    suspend fun markBadgesSeen(badgeIds: Collection<String>) {
        val clean = badgeIds.map { it.trim() }.filter { it.isNotBlank() }
        if (clean.isEmpty()) return
        appContext.prefsDataStore.edit { prefs ->
            val current = prefs[Keys.SEEN_BADGE_IDS] ?: emptySet()
            prefs[Keys.SEEN_BADGE_IDS] = current + clean
        }
    }

    suspend fun saveStickerRoomLayout(encodedStickers: String, themeId: String) {
        val safeTheme = if (themeId in listOf("cozy_room", "magic_garden", "cosmic_sky")) themeId else "cozy_room"
        appContext.prefsDataStore.edit {
            it[Keys.PLACED_STICKERS] = encodedStickers.take(2400)
            it[Keys.PLAYROOM_THEME] = safeTheme
        }
    }

    suspend fun setAutoEvolveAgents(enabled: Boolean) {
        appContext.prefsDataStore.edit { it[Keys.AUTO_EVOLVE_AGENTS] = enabled }
    }

    suspend fun addReviewItem(key: String) {
        val clean = key.trim()
        if (clean.isBlank()) return
        appContext.prefsDataStore.edit { prefs ->
            val current = prefs[Keys.REVIEW_QUEUE] ?: emptySet()
            prefs[Keys.REVIEW_QUEUE] = (current + clean).take(20).toSet()
        }
    }

    suspend fun removeReviewItem(key: String) {
        val clean = key.trim()
        if (clean.isBlank()) return
        appContext.prefsDataStore.edit { prefs ->
            val current = prefs[Keys.REVIEW_QUEUE] ?: emptySet()
            prefs[Keys.REVIEW_QUEUE] = current - clean
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        appContext.prefsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        appContext.prefsDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        appContext.prefsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setVoiceLanguage(lang: String) {
        val safe = if (lang in listOf("bn", "en", "ar")) lang else "bn"
        appContext.prefsDataStore.edit { it[Keys.VOICE_LANGUAGE] = safe }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        appContext.prefsDataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }
}

class LearningRepository(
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
            ?: throw IllegalStateException("Parent must be signed in with Google before accessing Firestore.")
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun observeProfile(userId: String): Flow<LearnerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            LearnerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessions(userId: String): Flow<List<LearningSessionLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId).collection("sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LearningSessionLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiPlans(userId: String): Flow<List<AdaptiveLessonPlan>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/ai_plans"
        emitAll(
            db.collection("users").document(userId).collection("ai_plans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdaptiveLessonPlan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(userId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to userId,
                    "childNameEnglish" to "Yusuf Dawan",
                    "childNameBangla" to "ইউসুফ দেওয়ান",
                    "totalStars" to 10L,
                    "streakDays" to 1L,
                    "lastActiveDate" to todayDateString(),
                    "iqLevel" to 1L,
                    "selectedSkinId" to "classic_red",
                    "unlockedSkins" to listOf("classic_red"),
                    "voiceLanguage" to "bn",
                    "englishMastered" to 0L,
                    "banglaMastered" to 0L,
                    "arabicMastered" to 0L,
                    "numbersMastered" to 0L,
                    "colorsMastered" to 0L,
                    "quizzesCompleted" to 0L,
                    "gamesPlayed" to 0L,
                    "contentVersion" to "1.0.0",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLearningMilestone(
        userId: String,
        currentProfile: LearnerProfile,
        moduleCode: String,
        score: Int,
        starsEarned: Int,
        durationSeconds: Int,
        summary: String,
        incrementMasteryCount: Boolean = false,
        incrementIqLevel: Boolean = false
    ): Result<List<String>> {
        val safeModule = if (moduleCode in listOf(
                "ENGLISH", "BANGLA", "ARABIC", "NUMBERS", "COLORS",
                "QUIZ", "RACER", "IQ_LAB", "RHYMES"
            )
        ) moduleCode else "ENGLISH"
        val safeScore = score.coerceIn(0, 100)
        val safeStars = starsEarned.coerceIn(0, 500)
        val safeDuration = durationSeconds.coerceIn(1, 7200)
        val safeSummary = summary.trim().take(195).ifBlank { "Completed $safeModule practice" }

        val profilePath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val today = todayDateString()
            val yesterday = yesterdayDateString()
            val newStreak = calculateNextStreak(
                lastActiveDate = currentProfile.lastActiveDate,
                currentStreak = currentProfile.streakDays,
                today = today,
                yesterday = yesterday
            )
            val newTotalStars = (currentProfile.totalStars + safeStars).coerceAtMost(1_000_000L)
            val newUnlockedSkins = CurriculumCatalog.spiderHeroSkins
                .filter { it.requiredStars <= newTotalStars || it.id in currentProfile.unlockedSkins }
                .map { it.id }
                .distinct()
                .take(20)
                .ifEmpty { listOf("classic_red") }

            val newlyUnlocked = newUnlockedSkins.filter { it !in currentProfile.unlockedSkins }

            val updates = mutableMapOf<String, Any>(
                "totalStars" to newTotalStars,
                "streakDays" to newStreak,
                "lastActiveDate" to today,
                "unlockedSkins" to newUnlockedSkins,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (incrementMasteryCount) {
                when (safeModule) {
                    "ENGLISH" -> updates["englishMastered"] = (currentProfile.englishMastered + 1L).coerceAtMost(26L)
                    "BANGLA" -> updates["banglaMastered"] = (currentProfile.banglaMastered + 1L).coerceAtMost(50L)
                    "ARABIC" -> updates["arabicMastered"] = (currentProfile.arabicMastered + 1L).coerceAtMost(28L)
                    "NUMBERS" -> updates["numbersMastered"] = (currentProfile.numbersMastered + 1L).coerceAtMost(20L)
                    "COLORS" -> updates["colorsMastered"] = (currentProfile.colorsMastered + 1L).coerceAtMost(12L)
                }
            }
            if (safeModule == "QUIZ") {
                updates["quizzesCompleted"] = (currentProfile.quizzesCompleted + 1L).coerceAtMost(100_000L)
            }
            if (safeModule == "RACER" || safeModule == "IQ_LAB") {
                updates["gamesPlayed"] = (currentProfile.gamesPlayed + 1L).coerceAtMost(100_000L)
            }
            if (incrementIqLevel) {
                updates["iqLevel"] = (currentProfile.iqLevel + 1L).coerceAtMost(50L)
            }

            db.collection("users").document(userId).update(updates).await()

            val sessionDoc = db.collection("users").document(userId).collection("sessions").document()
            val sessionPayload = mapOf(
                "userId" to userId,
                "module" to safeModule,
                "score" to safeScore.toLong(),
                "starsEarned" to safeStars.toLong(),
                "durationSeconds" to safeDuration.toLong(),
                "summary" to safeSummary,
                "createdAt" to FieldValue.serverTimestamp()
            )
            sessionDoc.set(sessionPayload).await()

            Result.success(newlyUnlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun selectSpiderSkin(userId: String, skinId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeSkin = skinId.trim().take(40).ifBlank { "classic_red" }
            db.collection("users").document(userId).update(
                mapOf(
                    "selectedSkinId" to safeSkin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChildNamesAndVoice(
        userId: String,
        englishName: String,
        banglaName: String,
        voiceLanguage: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeEn = englishName.trim().take(60).ifBlank { "Yusuf Dawan" }
            val safeBn = banglaName.trim().take(60).ifBlank { "ইউসুফ দেওয়ান" }
            val safeVoice = if (voiceLanguage in listOf("bn", "en", "ar")) voiceLanguage else "bn"
            db.collection("users").document(userId).update(
                mapOf(
                    "childNameEnglish" to safeEn,
                    "childNameBangla" to safeBn,
                    "voiceLanguage" to safeVoice,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateContentVersion(userId: String, newVersion: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeVersion = newVersion.trim().take(20).ifBlank { "1.1.0" }
            db.collection("users").document(userId).update(
                mapOf(
                    "contentVersion" to safeVersion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdaptiveLessonPlan(
        userId: String,
        title: String,
        focusModule: String,
        summaryBangla: String,
        summaryEnglish: String,
        recommendedSteps: List<String>,
        paceLevel: String
    ): Result<Unit> {
        val path = "users/$userId/ai_plans"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safePace = if (paceLevel in listOf("BEGINNER", "STEADY", "FAST")) paceLevel else "STEADY"
            val safeSteps = recommendedSteps
                .map { it.trim().take(120) }
                .filter { it.isNotBlank() }
                .take(10)
                .ifEmpty { listOf("Practice 3 letters with Spidey", "Sing a Bangla rhyme", "Play 1 IQ puzzle") }

            val docRef = db.collection("users").document(userId).collection("ai_plans").document()
            val payload = mapOf(
                "userId" to userId,
                "title" to title.trim().take(120).ifBlank { "Yusuf's Daily Plan" },
                "focusModule" to focusModule.trim().take(40).ifBlank { "ENGLISH" },
                "summaryBangla" to summaryBangla.trim().take(600).ifBlank { "ইউসুফ দারুণ শিখছে!" },
                "summaryEnglish" to summaryEnglish.trim().take(600).ifBlank { "Yusuf is making warm, steady progress." },
                "recommendedSteps" to safeSteps,
                "paceLevel" to safePace,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeEvolvedLessons(userId: String): Flow<List<EvolvedAiLesson>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/evolved_lessons"
        emitAll(
            db.collection("users").document(userId).collection("evolved_lessons")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EvolvedAiLesson::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveEvolvedLesson(
        userId: String,
        evolutionGeneration: Int,
        techniqueName: String,
        targetModule: String,
        lessonTitle: String,
        spokenScriptBangla: String,
        spokenScriptEnglish: String,
        interactivePrompt: String,
        options: List<String>,
        correctIndex: Int,
        agentCoachTip: String
    ): Result<Unit> {
        val path = "users/$userId/evolved_lessons"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeOptions = options.map { it.trim().take(60) }.filter { it.isNotBlank() }.take(3)
            val finalOptions = if (safeOptions.size == 3) safeOptions else listOf("🍎 Apple", "🥭 আম", "⭐ Star")
            val docRef = db.collection("users").document(userId).collection("evolved_lessons").document()
            val payload = mapOf(
                "userId" to userId,
                "evolutionGeneration" to evolutionGeneration.coerceIn(1, 100000).toLong(),
                "techniqueName" to techniqueName.trim().take(100).ifBlank { "Phonics Rhythm Echo" },
                "targetModule" to targetModule.trim().take(40).ifBlank { "ENGLISH" },
                "lessonTitle" to lessonTitle.trim().take(120).ifBlank { "Spidey's Discovery" },
                "spokenScriptBangla" to spokenScriptBangla.trim().take(800).ifBlank { "হ্যালো ইউসুফ! দারুণ শিখছো!" },
                "spokenScriptEnglish" to spokenScriptEnglish.trim().take(800).ifBlank { "Great learning, Yusuf!" },
                "interactivePrompt" to interactivePrompt.trim().take(240).ifBlank { "Tap the right star!" },
                "options" to finalOptions,
                "correctIndex" to correctIndex.coerceIn(0, 2).toLong(),
                "agentCoachTip" to agentCoachTip.trim().take(600).ifBlank { "Keep learning joyful and playful." },
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markEvolvedLessonCompleted(userId: String, lessonId: String): Result<Unit> {
        val path = "users/$userId/evolved_lessons/$lessonId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(lessonId.isNotBlank()) { "Lesson ID must not be blank" }
            db.collection("users").document(userId)
                .collection("evolved_lessons").document(lessonId)
                .update(mapOf("completed" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}

internal fun calculateNextStreak(
    lastActiveDate: String,
    currentStreak: Long,
    today: String,
    yesterday: String
): Long = when {
    lastActiveDate == today -> currentStreak.coerceAtLeast(1L)
    lastActiveDate == yesterday -> (currentStreak.coerceAtLeast(1L) + 1L).coerceAtMost(10000L)
    else -> 1L
}
