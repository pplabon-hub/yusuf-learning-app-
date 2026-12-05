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
    COLORS("COLORS", "Colors রং", "রঙের নাম")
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
    val correctIndex: Int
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
    val autoEvolveAgents: Boolean = true
)

enum class AppDestination(val route: String, val label: String) {
    HOME("home", "Learn"),
    AI_STUDIO("ai_studio", "3D AI"),
    GAMES("games", "Arcade"),
    FUN("fun", "Songs+"),
    PARENT("parent", "Parents")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
