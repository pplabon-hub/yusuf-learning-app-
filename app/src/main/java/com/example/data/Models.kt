package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class LearnerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val childNameEnglish: String = "Yusuf Dawan",
    val childNameBangla: String = "ইউসুফ দেওয়ান",
    val totalStars: Long = 0L,
    val streakDays: Long = 1L,
    val lastActiveDate: String = "",
    val iqLevel: Long = 1L,
    val selectedSkinId: String = "classic_red",
    val unlockedSkins: List<String> = listOf("classic_red"),
    val voiceLanguage: String = "bn",
    val englishMastered: Long = 0L,
    val banglaMastered: Long = 0L,
    val arabicMastered: Long = 0L,
    val numbersMastered: Long = 0L,
    val colorsMastered: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val gamesPlayed: Long = 0L,
    val contentVersion: String = "1.0.0",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningSessionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val module: String = "ENGLISH",
    val score: Long = 100L,
    val starsEarned: Long = 10L,
    val durationSeconds: Long = 60L,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdaptiveLessonPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val focusModule: String = "ENGLISH",
    val summaryBangla: String = "",
    val summaryEnglish: String = "",
    val recommendedSteps: List<String> = emptyList(),
    val paceLevel: String = "BEGINNER",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class LearningCategory(val code: String, val titleEn: String, val titleBn: String) {
    ENGLISH("ENGLISH", "English ABC", "ইংরেজি বর্ণ"),
    BANGLA("BANGLA", "Bangla বর্ণ", "বাংলা বর্ণমালা"),
    ARABIC("ARABIC", "Arabic الحروف", "আরবি হরফ"),
    NUMBERS("NUMBERS", "Numbers 1-20", "সংখ্যা গণনা"),
    COLORS("COLORS", "Colors রং", "রঙের নাম"),
    FLAGS("FLAGS", "World Flags", "দেশের পতাকা"),
    WORD_BUILDER("ENGLISH", "Phonics Word Builder", "শব্দ বানাই ও কার-চিহ্ন"),
    SONGS("RHYMES", "Songs & Rhymes", "ছড়া ও গান")
}

enum class FlagPattern {
    BANGLADESH,
    SAUDI_ARABIA,
    JAPAN,
    USA,
    UK,
    TURKEY,
    BRAZIL,
    CANADA,
    FRANCE,
    GERMANY,
    ITALY,
    INDIA,
    PAKISTAN,
    EGYPT,
    MALAYSIA,
    AUSTRALIA
}

data class CountryFlagLesson(
    val id: String,
    val nameEnglish: String,
    val nameBangla: String,
    val nameArabic: String,
    val capital: String,
    val emojiFlag: String,
    val funFact: String,
    val pattern: FlagPattern,
    val accentColor: Color
)

data class FruitLessonItem(
    val id: String,
    val nameEnglish: String,
    val nameBangla: String,
    val nameArabic: String,
    val emoji: String,
    val rindColor: Color,
    val fleshColor: Color,
    val juiceColor: Color,
    val funFact: String
)

data class PhonicsTile(
    val symbol: String,
    val spokenSound: String,
    val speechLocale: String
)

data class PhonicsWordChallenge(
    val id: String,
    val isBangla: Boolean,
    val word: String,
    val meaning: String,
    val emoji: String,
    val tiles: List<PhonicsTile>,
    val fullSpokenCelebration: String,
    val spokenLocale: String,
    val accentColor: Color
)

enum class StickerCategory(val label: String) {
    ANIMALS("🐾 Animals"),
    HEROES("🚀 Space"),
    FRUITS("🍉 Fruits"),
    FLAGS("🏳️ Flags")
}

data class RewardStickerItem(
    val id: String,
    val emoji: String,
    val nameEnglish: String,
    val nameBangla: String,
    val spokenPhrase: String,
    val requiredStars: Int,
    val category: StickerCategory,
    val accentColor: Color
)

data class PlacedRoomSticker(
    val instanceId: String,
    val stickerId: String,
    val xNorm: Float,
    val yNorm: Float
)

internal fun encodePlacedStickers(items: List<PlacedRoomSticker>): String {
    return items.take(24).joinToString(";") { item ->
        val x = item.xNorm.coerceIn(0.06f, 0.94f)
        val y = item.yNorm.coerceIn(0.08f, 0.92f)
        "${item.instanceId}|${item.stickerId}|${"%.3f".format(java.util.Locale.US, x)}|${"%.3f".format(java.util.Locale.US, y)}"
    }
}

internal fun decodePlacedStickers(encoded: String): List<PlacedRoomSticker> {
    if (encoded.isBlank()) return emptyList()
    return encoded.split(";").mapNotNull { entry ->
        val parts = entry.split("|")
        if (parts.size != 4) return@mapNotNull null
        val x = parts[2].toFloatOrNull() ?: return@mapNotNull null
        val y = parts[3].toFloatOrNull() ?: return@mapNotNull null
        PlacedRoomSticker(
            instanceId = parts[0],
            stickerId = parts[1],
            xNorm = x.coerceIn(0.06f, 0.94f),
            yNorm = y.coerceIn(0.08f, 0.92f)
        )
    }
}

enum class BadgeCategory(val label: String) {
    LESSONS("📚 Lessons"),
    GAMES("🎮 Games"),
    STREAKS("🔥 Streaks")
}

data class DigitalBadgeItem(
    val id: String,
    val emoji: String,
    val titleEnglish: String,
    val titleBangla: String,
    val requirementText: String,
    val celebrationSpeech: String,
    val category: BadgeCategory,
    val primaryColor: Color,
    val secondaryColor: Color,
    val targetValue: Int
)

data class BadgeStatus(
    val badge: DigitalBadgeItem,
    val currentValue: Int,
    val isEarned: Boolean
) {
    val progressFraction: Float
        get() = (currentValue.toFloat() / badge.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
}

internal fun heroRankForEarnedBadges(earnedCount: Int): Pair<String, String> = when {
    earnedCount >= 14 -> "👑 Grand Hero Yusuf" to "গ্র্যান্ড হিরো ইউসুফ"
    earnedCount >= 10 -> "🚀 Cosmic Genius" to "মহাকাশ জিনিয়াস"
    earnedCount >= 6 -> "🏆 Super Scholar" to "সুপার স্কলার"
    earnedCount >= 3 -> "🌟 Star Adventurer" to "তারা অভিযাত্রী"
    else -> "🌱 Rising Explorer" to "উদীয়মান অভিযাত্রী"
}

data class AlphabetLessonItem(
    val symbol: String,
    val secondaryLabel: String,
    val word: String,
    val wordMeaning: String,
    val emoji: String,
    val pronunciationHint: String,
    val speechLocaleTag: String,
    val speechText: String,
    val accentColor: Color
)

data class NumberLessonItem(
    val number: Int,
    val wordEnglish: String,
    val wordBangla: String,
    val banglaDigit: String,
    val arabicDigit: String,
    val countEmoji: String,
    val accentColor: Color
)

data class ColorLessonItem(
    val nameEnglish: String,
    val nameBangla: String,
    val nameArabic: String,
    val swatchColor: Color,
    val objectEmoji: String,
    val examplePhrase: String
)

enum class SongLanguage(val label: String, val localeTag: String) {
    BANGLA("বাংলা", "bn-BD"),
    ENGLISH("English", "en-US"),
    ARABIC("العربية", "ar-SA")
}

data class RhymeSongItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val language: SongLanguage,
    val lines: List<String>,
    val melodyNotesHz: List<Double>,
    val tempoMs: Long,
    val accentColor: Color,
    val emoji: String
)

data class SpiderHeroSkin(
    val id: String,
    val name: String,
    val banglaName: String,
    val requiredStars: Int,
    val suitPrimary: Color,
    val suitSecondary: Color,
    val eyeGlow: Color,
    val webColor: Color,
    val tagline: String
)

data class IqPuzzleItem(
    val id: String,
    val level: Int,
    val promptEnglish: String,
    val promptBangla: String,
    val sequence: List<String>,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceAi: Boolean = false
)

data class QuizQuestionItem(
    val category: LearningCategory,
    val promptEnglish: String,
    val promptBangla: String,
    val spokenPrompt: String,
    val spokenLocale: String,
    val displayClue: String,
    val options: List<String>,
    val correctIndex: Int,
    val reviewKey: String = "",
    val isReviewBoost: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class EvolvedAiLesson(
    @DocumentId val id: String = "",
    val userId: String = "",
    val evolutionGeneration: Long = 1L,
    val techniqueName: String = "",
    val targetModule: String = "ENGLISH",
    val lessonTitle: String = "",
    val spokenScriptBangla: String = "",
    val spokenScriptEnglish: String = "",
    val interactivePrompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val agentCoachTip: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class LocalPreferences(
    val darkMode: Boolean = false,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val voiceLanguage: String = "bn",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val autoEvolveAgents: Boolean = true,
    val reviewQueue: Set<String> = emptySet(),
    val placedStickersEncoded: String = "",
    val playroomThemeId: String = "cozy_room",
    val seenBadgeIds: Set<String> = emptySet()
)

enum class AppDestination(val route: String, val label: String) {
    HOME("home", "Learn"),
    GAMES("games", "Play"),
    AI_STUDIO("ai_studio", "3D AI"),
    PARENT("parent", "Parents")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
