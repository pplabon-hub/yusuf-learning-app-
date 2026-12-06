package com.example

import com.example.ai.sanitizeJsonPayload
import com.example.data.CurriculumCatalog
import com.example.data.SongLanguage
import com.example.data.calculateNextStreak
import com.example.ui.components.PronunciationMatcher
import com.example.ui.components.strokeGuidesForSymbol
import com.example.ui.screens.formatReminderTime12h
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YusufLearnLogicTest {

    @Test
    fun `curriculum catalog covers all 50 Bangla letters and multilingual modules without empty fields`() {
        assertEquals(26, CurriculumCatalog.englishAlphabet.size)
        assertEquals(50, CurriculumCatalog.banglaAlphabet.size)
        assertEquals(50, CurriculumCatalog.banglaAlphabet.map { it.symbol }.distinct().size)
        assertEquals(28, CurriculumCatalog.arabicAlphabet.size)
        assertEquals(20, CurriculumCatalog.numbersList.size)
        assertEquals(12, CurriculumCatalog.colorLessons.size)

        assertTrue(CurriculumCatalog.englishAlphabet.all { it.symbol.isNotBlank() && it.speechText.isNotBlank() })
        assertTrue(CurriculumCatalog.banglaAlphabet.all { it.symbol.isNotBlank() && it.speechText.isNotBlank() })
        assertTrue(CurriculumCatalog.arabicAlphabet.all { it.symbol.isNotBlank() && it.speechText.isNotBlank() })
    }

    @Test
    fun `songs catalog includes Bangla English and Arabic rhymes with melodies`() {
        val languages = CurriculumCatalog.rhymesAndSongs.map { it.language }.toSet()
        assertTrue(SongLanguage.BANGLA in languages)
        assertTrue(SongLanguage.ENGLISH in languages)
        assertTrue(SongLanguage.ARABIC in languages)
        assertTrue(CurriculumCatalog.rhymesAndSongs.all { it.lines.isNotEmpty() && it.melodyNotesHz.isNotEmpty() })
    }

    @Test
    fun `offline IQ puzzles and generated quiz questions have valid answer indices`() {
        assertTrue(CurriculumCatalog.offlineIqPuzzles.isNotEmpty())
        CurriculumCatalog.offlineIqPuzzles.forEach { puzzle ->
            assertEquals("Puzzle ${puzzle.id} must have 3 options", 3, puzzle.options.size)
            assertTrue("Puzzle ${puzzle.id} correctIndex out of range", puzzle.correctIndex in puzzle.options.indices)
            assertTrue("Puzzle ${puzzle.id} sequence must not be empty", puzzle.sequence.isNotEmpty())
        }

        val quiz = CurriculumCatalog.generateQuizQuestions(6)
        assertEquals(6, quiz.size)
        quiz.forEach { q ->
            assertEquals(3, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.reviewKey.isNotBlank())
        }
    }

    @Test
    fun `spaced repetition quiz generator prioritizes queued review items first`() {
        val reviewKeys = setOf("ENGLISH|A", "BANGLA|ক", "COLORS|Red")
        val quiz = CurriculumCatalog.generateQuizQuestions(count = 6, reviewKeys = reviewKeys)
        assertEquals(6, quiz.size)

        val boosted = quiz.filter { it.isReviewBoost }
        assertEquals(3, boosted.size)
        assertEquals(reviewKeys, boosted.map { it.reviewKey }.toSet())
        // Boosted items appear at the front of the quiz
        assertTrue(quiz.take(3).all { it.isReviewBoost })
    }

    @Test
    fun `phonics mini stories generate bilingual display and spoken scripts`() {
        val enStory = CurriculumCatalog.buildPhonicsMiniStory(CurriculumCatalog.englishAlphabet.first(), "ইউসুফ")
        assertTrue(enStory.first.isNotBlank() && enStory.second.isNotBlank())

        val bnStory = CurriculumCatalog.buildPhonicsMiniStory(CurriculumCatalog.banglaAlphabet.first(), "ইউসুফ")
        assertTrue(bnStory.first.contains("ইউসুফ") && bnStory.second.contains("ইউসুফ"))

        val arStory = CurriculumCatalog.buildPhonicsMiniStory(CurriculumCatalog.arabicAlphabet.first(), "ইউসুফ")
        assertTrue(arStory.first.isNotBlank() && arStory.second.isNotBlank())

        val numStory = CurriculumCatalog.buildNumberMiniStory(CurriculumCatalog.numbersList.first(), "ইউসুফ")
        assertTrue(numStory.first.isNotBlank() && numStory.second.isNotBlank())

        val colorStory = CurriculumCatalog.buildColorMiniStory(CurriculumCatalog.colorLessons.first(), "ইউসুফ")
        assertTrue(colorStory.first.isNotBlank() && colorStory.second.isNotBlank())
    }

    @Test
    fun `child pronunciation matcher accepts multilingual phonetics and rejects unrelated speech`() {
        // English letter + phonetic + word + slight child mispronunciation
        assertTrue(PronunciationMatcher.isChildMatch("Apple!", "A", "Apple"))
        assertTrue(PronunciationMatcher.isChildMatch("ay", "A", "Apple"))
        assertTrue(PronunciationMatcher.isChildMatch("aple", "A", "Apple"))
        assertFalse(PronunciationMatcher.isChildMatch("banana", "A", "Apple"))

        // Bangla letter and word
        assertTrue(PronunciationMatcher.isChildMatch("অজগর", "অ", "অজগর"))
        assertTrue(PronunciationMatcher.isChildMatch("ক", "ক", "কলা"))

        // Arabic with diacritics stripped
        assertTrue(PronunciationMatcher.isChildMatch("أرنب", "أ", "أَرْنَب", listOf("Alif")))
        assertTrue(PronunciationMatcher.isChildMatch("Alif", "أ", "أَرْنَب", listOf("Alif")))

        // Numbers & Colors
        assertTrue(PronunciationMatcher.isChildMatch("five", "5", "Five", listOf("পাঁচ", "৫")))
        assertTrue(PronunciationMatcher.isChildMatch("লাল", "🔴", "Red", listOf("লাল", "أحمر")))
        assertFalse(PronunciationMatcher.isChildMatch("", "A", "Apple"))
    }

    @Test
    fun `stroke guides exist for English numbers Bangla and Arabic symbols`() {
        assertTrue(strokeGuidesForSymbol("A").isNotEmpty())
        assertTrue(strokeGuidesForSymbol("15").size >= 2)
        assertEquals(2, strokeGuidesForSymbol("ক").size)
        assertEquals(1, strokeGuidesForSymbol("أ").size)
    }

    @Test
    fun `reminder time formatter converts 24h hours to clean 12h AM PM labels`() {
        assertEquals("12:00 AM", formatReminderTime12h(0, 0))
        assertEquals("7:05 AM", formatReminderTime12h(7, 5))
        assertEquals("12:30 PM", formatReminderTime12h(12, 30))
        assertEquals("6:00 PM", formatReminderTime12h(18, 0))
        assertEquals("7:45 PM", formatReminderTime12h(19, 45))
    }

    @Test
    fun `spider hero skins have unique ids and classic starter unlocked at zero stars`() {
        val ids = CurriculumCatalog.spiderHeroSkins.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        val starter = CurriculumCatalog.spiderHeroSkins.firstOrNull { it.id == "classic_red" }
        assertTrue(starter != null && starter.requiredStars == 0)
    }

    @Test
    fun `daily streak logic increments only on consecutive days and resets on gaps`() {
        assertEquals(5L, calculateNextStreak("2026-12-05", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        assertEquals(6L, calculateNextStreak("2026-12-04", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        assertEquals(1L, calculateNextStreak("2026-12-02", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        assertEquals(1L, calculateNextStreak("", 0L, today = "2026-12-05", yesterday = "2026-12-04"))
    }

    @Test
    fun `sanitizeJsonPayload handles raw JSON markdown fences and surrounding prose`() {
        val raw = """{"title":"Hero Plan","paceLevel":"STEADY"}"""
        assertEquals(raw, sanitizeJsonPayload(raw, "empty"))

        val fenced = "```json\n{\"title\":\"Bangla Fun\",\"correctIndex\":1}\n```"
        assertEquals("""{"title":"Bangla Fun","correctIndex":1}""", sanitizeJsonPayload(fenced, "empty"))

        val withProse = "Here is the JSON:\n{\"techniqueName\":\"Rhythm Echo\"}\nEnjoy!"
        assertEquals("""{"techniqueName":"Rhythm Echo"}""", sanitizeJsonPayload(withProse, "empty"))
    }

    @Test(expected = IllegalStateException::class)
    fun `sanitizeJsonPayload rejects blank payload`() {
        sanitizeJsonPayload("   ", "empty")
    }

    @Test
    fun `world flags and fruit slice catalogs are complete with multilingual names`() {
        assertEquals(16, CurriculumCatalog.countryFlags.size)
        assertEquals(16, CurriculumCatalog.countryFlags.map { it.id }.distinct().size)
        assertTrue(CurriculumCatalog.countryFlags.any { it.id == "bd" && it.nameBangla == "বাংলাদেশ" })
        assertTrue(CurriculumCatalog.countryFlags.all {
            it.nameEnglish.isNotBlank() && it.nameBangla.isNotBlank() && it.nameArabic.isNotBlank()
        })

        assertEquals(12, CurriculumCatalog.fruitLessons.size)
        assertEquals(12, CurriculumCatalog.fruitLessons.map { it.id }.distinct().size)
        assertTrue(CurriculumCatalog.fruitLessons.any { it.id == "mango" && it.nameBangla == "আম" })
        assertTrue(CurriculumCatalog.fruitLessons.all {
            it.nameEnglish.isNotBlank() && it.nameBangla.isNotBlank() && it.emoji.isNotBlank()
        })
    }

    @Test
    fun `animated flag wave pins hoist edge at zero and billows toward fly edge`() {
        val hoistOffset = com.example.ui.screens.computeFlagWaveOffset(0f, 1.2f, 20f)
        assertEquals(0f, hoistOffset, 0.001f)
        val flyOffset = com.example.ui.screens.computeFlagWaveOffset(1f, 0.5f, 20f)
        assertTrue(kotlin.math.abs(flyOffset) <= 20.01f)
    }

    @Test
    fun `studio 44kHz audio synthesizer produces non-silent bounded PCM without clicks`() {
        val notePcm = com.example.audio.synthesizeHarmonicNotePcm(523.25, 120L, 0.25f)
        assertTrue(notePcm.size >= 5000)
        // Starts and ends cleanly near zero (no DC pop/click)
        assertEquals(0, notePcm.first().toInt())
        assertTrue(kotlin.math.abs(notePcm.last().toInt()) < 400)
        assertTrue(notePcm.any { kotlin.math.abs(it.toInt()) > 1000 })

        val slicePcm = com.example.audio.synthesizeFruitSlicePcm(150L, 0.28f)
        assertTrue(slicePcm.size >= 6000)
        assertTrue(slicePcm.any { kotlin.math.abs(it.toInt()) > 1000 })
    }

    @Test
    fun `clean navigation exposes exactly 4 streamlined tabs`() {
        assertEquals(4, com.example.data.AppDestination.entries.size)
    }

    @Test
    fun `popular poems catalog contains at least 16 Bangla English and Arabic rhymes`() {
        assertTrue(CurriculumCatalog.rhymesAndSongs.size >= 16)
        assertEquals(
            CurriculumCatalog.rhymesAndSongs.size,
            CurriculumCatalog.rhymesAndSongs.map { it.id }.distinct().size
        )
        assertTrue(CurriculumCatalog.rhymesAndSongs.any { it.id == "bn_hattima_tim" })
        assertTrue(CurriculumCatalog.rhymesAndSongs.any { it.id == "en_baa_baa" })
        assertTrue(CurriculumCatalog.rhymesAndSongs.any { it.id == "ar_arnab" })
    }

    @Test
    fun `phonics word builder covers English CVC and Bangla Kar-Chinha words with non-trivial scramble`() {
        assertTrue(CurriculumCatalog.englishPhonicsWords.size >= 10)
        assertTrue(CurriculumCatalog.banglaPhonicsWords.size >= 8)
        assertTrue(CurriculumCatalog.englishPhonicsWords.all { it.tiles.size >= 3 })
        assertTrue(CurriculumCatalog.banglaPhonicsWords.all { it.tiles.size >= 2 })

        val scrambled = com.example.ui.screens.scramblePhonicsIndices(4, 5)
        assertEquals(setOf(0, 1, 2, 3), scrambled.toSet())
        assertFalse(scrambled == listOf(0, 1, 2, 3))
    }

    @Test
    fun `sticker reward room unlocks starter stickers and round-trips placed layout serialization`() {
        assertEquals(20, CurriculumCatalog.rewardStickers.size)
        assertTrue(CurriculumCatalog.rewardStickers.count { it.requiredStars == 0 } >= 5)

        val placed = listOf(
            com.example.data.PlacedRoomSticker("p1", "stk_lion", 0.25f, 0.50f),
            com.example.data.PlacedRoomSticker("p2", "stk_rocket", 0.78f, 0.30f)
        )
        val encoded = com.example.data.encodePlacedStickers(placed)
        val decoded = com.example.data.decodePlacedStickers(encoded)
        assertEquals(2, decoded.size)
        assertEquals("stk_lion", decoded[0].stickerId)
        assertEquals(0.25f, decoded[0].xNorm, 0.01f)
        assertEquals("stk_rocket", decoded[1].stickerId)
    }

    @Test
    fun `soft harp magnetic snap and sticker pop 44kHz synthesizers generate clean non-silent audio`() {
        val harp = com.example.audio.synthesizeSoftHarpPcm(523.25, 160L, 0.14f)
        val snap = com.example.audio.synthesizeMagneticSnapPcm(1.05, 115L, 0.24f)
        val pop = com.example.audio.synthesizeStickerPopPcm(1.1, 120L, 0.24f)

        assertTrue(harp.size >= 6000 && harp.any { kotlin.math.abs(it.toInt()) > 500 })
        assertTrue(snap.size >= 4500 && snap.any { kotlin.math.abs(it.toInt()) > 800 })
        assertTrue(pop.size >= 4500 && pop.any { kotlin.math.abs(it.toInt()) > 800 })
    }

    @Test
    fun `digital badge system evaluates lesson game and streak achievements accurately`() {
        assertEquals(16, CurriculumCatalog.digitalBadges.size)
        assertEquals(16, CurriculumCatalog.digitalBadges.map { it.id }.distinct().size)

        // Fresh profile starts with 0 earned badges
        val freshProfile = com.example.data.LearnerProfile(userId = "u1", totalStars = 10L)
        val initialStatuses = CurriculumCatalog.evaluateDigitalBadges(freshProfile, emptyList())
        assertEquals(16, initialStatuses.size)
        assertEquals(0, initialStatuses.count { it.isEarned })

        // Active learner unlocks lesson, game, rhyme, trilingual, and streak badges
        val activeProfile = com.example.data.LearnerProfile(
            userId = "u1",
            totalStars = 60L,
            streakDays = 3L,
            iqLevel = 3L,
            englishMastered = 5L,
            banglaMastered = 5L,
            arabicMastered = 1L,
            numbersMastered = 5L,
            colorsMastered = 5L,
            quizzesCompleted = 2L,
            gamesPlayed = 5L
        )
        val sessions = listOf(
            com.example.data.LearningSessionLog(id = "s1", userId = "u1", module = "RHYMES", score = 100, starsEarned = 5)
        )
        val earnedIds = CurriculumCatalog.evaluateDigitalBadges(activeProfile, sessions)
            .filter { it.isEarned }
            .map { it.badge.id }
            .toSet()

        assertTrue("badge_first_spark" in earnedIds)
        assertTrue("badge_abc_explorer" in earnedIds)
        assertTrue("badge_bangla_star" in earnedIds)
        assertTrue("badge_number_whiz" in earnedIds)
        assertTrue("badge_color_artist" in earnedIds)
        assertTrue("badge_game_starter" in earnedIds)
        assertTrue("badge_arcade_pro" in earnedIds)
        assertTrue("badge_quiz_hero" in earnedIds)
        assertTrue("badge_iq_genius" in earnedIds)
        assertTrue("badge_poem_singer" in earnedIds)
        assertTrue("badge_streak_3" in earnedIds)
        assertTrue("badge_stars_50" in earnedIds)
        assertTrue("badge_polyglot_hero" in earnedIds)
        assertFalse("badge_stars_150" in earnedIds)

        assertEquals("🌱 Rising Explorer", com.example.data.heroRankForEarnedBadges(0).first)
        assertEquals("🌟 Star Adventurer", com.example.data.heroRankForEarnedBadges(3).first)
        assertEquals("👑 Grand Hero Yusuf", com.example.data.heroRankForEarnedBadges(14).first)
    }
}
