package com.example.ai

import android.util.Log
import com.example.data.EvolvedAiLesson
import com.example.data.LearnerProfile
import com.example.data.LearningSessionLog
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ParallelAiAgentEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class ParallelAgentStatus(
    val strategistStatus: String = "Idle",
    val lessonCreatorStatus: String = "Idle",
    val voiceCoachStatus: String = "Idle",
    val isRunning: Boolean = false,
    val lastError: String? = null
)

data class ParallelEvolutionResult(
    val techniqueName: String,
    val evolutionGeneration: Int,
    val targetModule: String,
    val lessonTitle: String,
    val spokenScriptBangla: String,
    val spokenScriptEnglish: String,
    val interactivePrompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val agentCoachTip: String
)

class ParallelAiAgentEngine {

    private val talkBackInstruction = content {
        text(
            "You are Spidey Didi, a joyful, ultra-warm 3D superhero AI teacher with a soft female voice " +
                "talking live in real-time with 5-year-old Yusuf Dawan (ইউসুফ দেওয়ান). " +
                "Respond naturally in 2-3 short, musical, playful sentences so it sounds wonderful spoken aloud! " +
                "Use affectionate Bangla and gentle English phonics/counting cues. Praise Yusuf by name and ask 1 tiny fun question back so he keeps talking!"
        )
    }

    private fun createTalkModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = talkBackInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTalkModel by lazy { createTalkModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackTalkModel by lazy { createTalkModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    // --- Agent 1 Schema: Curriculum Strategist (Evolves teaching technique autonomously) ---
    private val strategistSchema = Schema.obj(
        properties = mapOf(
            "techniqueName" to Schema.string(
                description = "A distinct early-childhood teaching method (e.g., Phonics Rhythm Echo, Spider-Web Story Mnemonic, Rainbow Color Association, Tactile Tracing Game, Spaced Micro-Recall)"
            ),
            "targetModule" to Schema.enumeration(
                values = listOf("ENGLISH", "BANGLA", "ARABIC", "NUMBERS", "COLORS"),
                description = "Module needing the most playful boost right now"
            ),
            "rationale" to Schema.string(description = "1 concise sentence explaining why this technique evolves Yusuf's learning")
        )
    )

    // --- Agent 2 Schema: Interactive Micro-Lesson Creator ---
    private val lessonCreatorSchema = Schema.obj(
        properties = mapOf(
            "lessonTitle" to Schema.string(description = "Exciting short title for a 5-year-old"),
            "spokenScriptBangla" to Schema.string(description = "2-3 warm spoken sentences in Bangla teaching 1 concept playfully to ইউসুফ"),
            "spokenScriptEnglish" to Schema.string(description = "2 simple spoken sentences in English reinforcing the same concept"),
            "interactivePrompt" to Schema.string(description = "1 joyful question for Yusuf to answer right now"),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short child-friendly answer choices with emoji or letter"
            ),
            "correctIndex" to Schema.integer(description = "0, 1, or 2 matching the right answer")
        )
    )

    // --- Agent 3 Schema: Play-Based Motivation & Parent Coach ---
    private val coachSchema = Schema.obj(
        properties = mapOf(
            "agentCoachTip" to Schema.string(description = "2 encouraging sentences advising parent + cheering Yusuf using modern early-childhood science")
        )
    )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryStrategist by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, strategistSchema) }
    private val fallbackStrategist by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, strategistSchema) }

    private val primaryCreator by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, lessonCreatorSchema) }
    private val fallbackCreator by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, lessonCreatorSchema) }

    private val primaryCoach by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, coachSchema) }
    private val fallbackCoach by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, coachSchema) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(TAG, "Primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        return parseSafeJsonObject(raw, "AI agent returned empty JSON payload.")
    }

    /**
     * Real-Time Talk-Back streaming conversation with history so Yusuf can hold a live dialogue!
     */
    fun streamLiveTalkBack(
        spokenByYusuf: String,
        historyTurns: List<Pair<String, String>>,
        profile: LearnerProfile,
        languageCode: String
    ): Flow<String> = flow {
        val chatHistory: List<Content> = historyTurns.takeLast(6).flatMap { (userMsg, modelMsg) ->
            listOf(
                content("user") { text(userMsg) },
                content("model") { text(modelMsg) }
            )
        }
        val langNote = when (languageCode) {
            "bn" -> "Speak primarily in warm, soft Bangla with playful English words."
            "ar" -> "Include a warm Arabic phrase plus gentle English/Bangla."
            else -> "Speak in joyful simple English with affectionate Bangla words."
        }
        val message = "[Context: ${profile.childNameEnglish}/${profile.childNameBangla}, age 5, ${profile.totalStars} stars, IQ ${profile.iqLevel}. $langNote] Yusuf just said aloud: \"$spokenByYusuf\""

        val acc = StringBuilder()
        runWithFallback(primaryTalkModel, fallbackTalkModel) { model ->
            acc.clear()
            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(message).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    emit(acc.toString())
                }
            }
            acc.toString()
        }
    }

    /**
     * Runs 3 Specialized Gemini AI Agents IN PARALLEL using structured concurrency to autonomously
     * evolve Yusuf's teaching strategy and synthesize a brand-new interactive lesson!
     */
    suspend fun runParallelSelfEvolution(
        profile: LearnerProfile,
        recentSessions: List<LearningSessionLog>,
        previousLessons: List<EvolvedAiLesson>,
        onAgentProgress: (ParallelAgentStatus) -> Unit
    ): ParallelEvolutionResult = coroutineScope {
        val nextGen = (previousLessons.maxOfOrNull { it.evolutionGeneration } ?: 0L).toInt() + 1
        val pastTechniques = previousLessons.take(5).map { it.techniqueName }.distinct()
            .joinToString(", ").ifBlank { "None yet" }
        val recentLog = recentSessions.take(5).joinToString("; ") {
            "${it.module} ${it.score}% (+${it.starsEarned}⭐)"
        }.ifBlank { "Fresh beginner" }

        val sharedContext = """
            Child: ${profile.childNameEnglish} (${profile.childNameBangla}), age 5, loves Spider-Hero.
            Mastery: English ${profile.englishMastered}/26, Bangla ${profile.banglaMastered}/50, Arabic ${profile.arabicMastered}/28, Numbers ${profile.numbersMastered}/20, Colors ${profile.colorsMastered}/12.
            Streak: ${profile.streakDays} days, Stars: ${profile.totalStars}, IQ Level: ${profile.iqLevel}.
            Recent activity: $recentLog
            Previously tried techniques (MUST evolve to a NEW technique!): $pastTechniques
            Evolution Generation: #$nextGen
        """.trimIndent()

        val statusMutex = Mutex()
        var status = ParallelAgentStatus(
            strategistStatus = "Selecting new teaching technique...",
            lessonCreatorStatus = "Designing interactive micro-lesson...",
            voiceCoachStatus = "Crafting motivation & parent insight...",
            isRunning = true
        )
        onAgentProgress(status)

        suspend fun updateStatus(transform: (ParallelAgentStatus) -> ParallelAgentStatus) {
            val next = statusMutex.withLock {
                status = transform(status)
                status
            }
            onAgentProgress(next)
        }

        // Launch all 3 agents concurrently in parallel!
        val strategistDeferred = async {
            val res = streamJson(
                primaryStrategist,
                fallbackStrategist,
                """
                You are Agent 1 (Self-Evolving Curriculum Strategist).
                $sharedContext
                Pick the next best subject and invent or select a NEW early-childhood teaching technique (different from previously tried techniques) such as Phonics Rhythm Echo, Story Mnemonic, Multisensory Color-Sound, Spider-Web Chunking, or Tactile Finger Tracing.
                """.trimIndent()
            )
            updateStatus { it.copy(strategistStatus = "Evolved: ${res.optString("techniqueName", "New Technique")}") }
            res
        }

        val creatorDeferred = async {
            val res = streamJson(
                primaryCreator,
                fallbackCreator,
                """
                You are Agent 2 (Interactive Lesson & Story Architect).
                $sharedContext
                Create ONE playful, brand-new interactive mini-lesson for 5-year-old Yusuf combining Bangla & English (or Arabic/Numbers/Colors) with 1 exciting multiple-choice mini-challenge (3 options with emojis).
                """.trimIndent()
            )
            updateStatus { it.copy(lessonCreatorStatus = "Created: ${res.optString("lessonTitle", "Mini-Lesson")}") }
            res
        }

        val coachDeferred = async {
            val res = streamJson(
                primaryCoach,
                fallbackCoach,
                """
                You are Agent 3 (Child Psychology & Parent Coach).
                $sharedContext
                Write a concise, uplifting 2-sentence coaching insight celebrating Yusuf's learning rhythm and suggesting one playful parent-child activity at home.
                """.trimIndent()
            )
            updateStatus { it.copy(voiceCoachStatus = "Ready with parent tip!") }
            res
        }

        val strategistJson = strategistDeferred.await()
        val creatorJson = creatorDeferred.await()
        val coachJson = coachDeferred.await()

        val optArr = creatorJson.optJSONArray("options")
        val options = if (optArr != null) {
            (0 until optArr.length()).map { optArr.optString(it) }.filter { it.isNotBlank() }.take(3)
        } else {
            emptyList()
        }
        val safeOptions = if (options.size == 3) options else listOf("🍎 Apple", "🥭 আম", "⭐ Star")
        val correctIndex = creatorJson.optInt("correctIndex", 0).coerceIn(0, 2)

        updateStatus {
            it.copy(
                strategistStatus = "Complete (Gen #$nextGen)",
                lessonCreatorStatus = "Lesson Deployed!",
                voiceCoachStatus = "Synced!",
                isRunning = false
            )
        }

        ParallelEvolutionResult(
            techniqueName = strategistJson.optString("techniqueName", "Phonics Rhythm Echo"),
            evolutionGeneration = nextGen,
            targetModule = strategistJson.optString("targetModule", "ENGLISH"),
            lessonTitle = creatorJson.optString("lessonTitle", "Spidey's Magic Discovery"),
            spokenScriptBangla = creatorJson.optString("spokenScriptBangla", "হ্যালো ইউসুফ! চলো আজ নতুন কিছু শিখি!"),
            spokenScriptEnglish = creatorJson.optString("spokenScriptEnglish", "Hi Yusuf! Let's learn something awesome together!"),
            interactivePrompt = creatorJson.optString("interactivePrompt", "Tap the shining answer below!"),
            options = safeOptions,
            correctIndex = correctIndex,
            agentCoachTip = coachJson.optString("agentCoachTip", "Yusuf thrives with joyful sound-and-motion repetition!")
        )
    }
}
