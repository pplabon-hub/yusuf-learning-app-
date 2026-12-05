package com.example.ai

import android.util.Log
import com.example.data.IqPuzzleItem
import com.example.data.LearnerProfile
import com.example.data.LearningSessionLog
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiLearningEngine"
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
    "deadline exceeded"
)

data class GeneratedLessonPlanPayload(
    val title: String,
    val focusModule: String,
    val summaryBangla: String,
    val summaryEnglish: String,
    val recommendedSteps: List<String>,
    val paceLevel: String
)

internal fun sanitizeJsonPayload(raw: String, emptyError: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) {
        throw IllegalStateException(emptyError)
    }
    val cleaned = trimmed
        .removePrefix("```json")
        .removePrefix("```JSON")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()
    val startIdx = cleaned.indexOf('{')
    val endIdx = cleaned.lastIndexOf('}')
    return if (startIdx >= 0 && endIdx > startIdx) {
        cleaned.substring(startIdx, endIdx + 1)
    } else {
        cleaned
    }
}

internal fun parseSafeJsonObject(raw: String, emptyError: String): JSONObject =
    JSONObject(sanitizeJsonPayload(raw, emptyError))

class GeminiLearningEngine {

    private val teacherSystemInstruction = content {
        text(
            "You are Spidey Didi, a warm, gentle, playful superhero teacher friend with a soft female voice " +
                "helping a 5-year-old boy named Yusuf Dawan (ইউসুফ দেওয়ান). Keep replies super joyful, " +
                "short (2-3 simple sentences), sensory-calming, encouraging, and easy for a 5-year-old to hear aloud. " +
                "Blend simple affectionate Bangla with gentle English when appropriate. Never use scary words."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = teacherSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val adaptivePlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short warm title for Yusuf's adaptive lesson plan"),
            "focusModule" to Schema.enumeration(
                values = listOf("ENGLISH", "BANGLA", "ARABIC", "NUMBERS", "COLORS", "IQ_LAB", "RHYMES"),
                description = "Next best module to focus on"
            ),
            "summaryBangla" to Schema.string(description = "2 warm sentences in Bangla praising ইউসুফ and explaining today's fun goal"),
            "summaryEnglish" to Schema.string(description = "2 clear sentences in English for Yusuf's parent explaining his learning pace"),
            "recommendedSteps" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 bite-sized playful activities for a 5-year-old"
            ),
            "paceLevel" to Schema.enumeration(
                values = listOf("BEGINNER", "STEADY", "FAST"),
                description = "Estimated learning speed"
            )
        )
    )

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = adaptivePlanSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPlanModel by lazy {
        createPlanModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackPlanModel by lazy {
        createPlanModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val iqPuzzleSchema = Schema.obj(
        properties = mapOf(
            "promptEnglish" to Schema.string(description = "Simple 1-sentence question for a 5-year-old"),
            "promptBangla" to Schema.string(description = "Same simple 1-sentence question in Bangla for ইউসুফ"),
            "sequence" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 emoji or number pattern tokens ending with '?' "
            ),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 single-emoji or short answer options"
            ),
            "correctIndex" to Schema.integer(description = "0, 1, or 2 matching the correct option"),
            "explanation" to Schema.string(description = "Cheerful 1-sentence explanation for a 5-year-old")
        )
    )

    private fun createIqModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = iqPuzzleSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryIqModel by lazy {
        createIqModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackIqModel by lazy {
        createIqModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    fun streamCompanionGuidance(
        userPrompt: String,
        profile: LearnerProfile,
        languageCode: String
    ): Flow<String> = flow {
        val langDirective = when (languageCode) {
            "bn" -> "Respond warmly in simple Bangla (with occasional friendly English words like Star or Web-Hero) addressing ${profile.childNameBangla}."
            "ar" -> "Include a warm Arabic greeting and gentle English/Bangla encouragement for ${profile.childNameEnglish}."
            else -> "Respond in warm, gentle English addressing ${profile.childNameEnglish} (also known as ${profile.childNameBangla})."
        }
        val fullPrompt = """
            Child: ${profile.childNameEnglish} (${profile.childNameBangla}), age 5.
            Stars: ${profile.totalStars}, Streak: ${profile.streakDays} days, IQ Level: ${profile.iqLevel}.
            Mastered -> English: ${profile.englishMastered}/26, Bangla: ${profile.banglaMastered}/50, Arabic: ${profile.arabicMastered}/28, Numbers: ${profile.numbersMastered}/20, Colors: ${profile.colorsMastered}/12.
            $langDirective
            Request: $userPrompt
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            accumulated.clear()
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateAdaptiveLessonPlan(
        profile: LearnerProfile,
        recentSessions: List<LearningSessionLog>
    ): GeneratedLessonPlanPayload {
        val recentSummary = recentSessions.take(6).joinToString("; ") {
            "${it.module} score ${it.score}% (+${it.starsEarned} stars)"
        }.ifBlank { "Just starting from the beginning!" }

        val prompt = """
            Create an adaptive early-childhood lesson plan for 5-year-old ${profile.childNameEnglish} (${profile.childNameBangla}) who loves a friendly Spider-Hero buddy.
            Current progress:
            - English letters: ${profile.englishMastered}/26
            - Bangla letters: ${profile.banglaMastered}/50
            - Arabic letters: ${profile.arabicMastered}/28
            - Numbers: ${profile.numbersMastered}/20
            - Colors: ${profile.colorsMastered}/12
            - Streak: ${profile.streakDays} days, Total stars: ${profile.totalStars}, IQ Level: ${profile.iqLevel}
            - Recent activity: $recentSummary
            Keep it gentle, beginning-friendly, sensory-calming, and fun.
        """.trimIndent()

        val jsonString = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = parseSafeJsonObject(jsonString, "Gemini returned an empty lesson plan response.")
        val stepsArr = json.optJSONArray("recommendedSteps")
        val steps = if (stepsArr != null) {
            (0 until stepsArr.length()).map { stepsArr.optString(it) }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }

        return GeneratedLessonPlanPayload(
            title = json.optString("title", "Yusuf's Daily Plan"),
            focusModule = json.optString("focusModule", "ENGLISH"),
            summaryBangla = json.optString("summaryBangla", "ইউসুফ দারুণ শিখছে!"),
            summaryEnglish = json.optString("summaryEnglish", "Yusuf is making steady, joyful progress."),
            recommendedSteps = steps.ifEmpty { listOf("Explore 2 new letters", "Play Web-Racer", "Listen to a Bangla poem") },
            paceLevel = json.optString("paceLevel", "STEADY")
        )
    }

    suspend fun generateAdaptiveIqPuzzle(
        profile: LearnerProfile,
        iqLevel: Int
    ): IqPuzzleItem {
        val prompt = """
            Generate ONE joyful visual logic / pattern IQ puzzle for a 5-year-old child (${profile.childNameEnglish} / ${profile.childNameBangla}) at adaptive IQ difficulty level $iqLevel (1 = very easy ABAB emoji pattern, 5+ = counting or ABC pattern or color-shape logic).
            Use clear Unicode emojis (like 🍎, ⭐, 🦋, 🚗, 🌙, 🎈, 🐝, 🌻) or numbers 1-9 in the sequence array ending with "?" and provide exactly 3 options.
        """.trimIndent()

        val jsonString = runWithFallback(primaryIqModel, fallbackIqModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = parseSafeJsonObject(jsonString, "Gemini returned an empty IQ puzzle.")
        val seqArr = json.optJSONArray("sequence")
        val sequence = if (seqArr != null) {
            (0 until seqArr.length()).map { seqArr.optString(it) }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }
        val optArr = json.optJSONArray("options")
        val options = if (optArr != null) {
            (0 until optArr.length()).map { optArr.optString(it) }.filter { it.isNotBlank() }.take(3)
        } else {
            emptyList()
        }
        val safeOptions = if (options.size == 3) options else listOf("🌙", "🍎", "🚗")
        val correctIndex = json.optInt("correctIndex", 0).coerceIn(0, safeOptions.lastIndex)

        return IqPuzzleItem(
            id = "ai_iq_${System.currentTimeMillis()}",
            level = iqLevel,
            promptEnglish = json.optString("promptEnglish", "What comes next in the pattern?"),
            promptBangla = json.optString("promptBangla", "এর পরে কী আসবে ইউসুফ?"),
            sequence = sequence.ifEmpty { listOf("⭐", "🌙", "⭐", "?") },
            options = safeOptions,
            correctIndex = correctIndex,
            explanation = json.optString("explanation", "Awesome pattern spotting, Yusuf!"),
            sourceAi = true
        )
    }
}
