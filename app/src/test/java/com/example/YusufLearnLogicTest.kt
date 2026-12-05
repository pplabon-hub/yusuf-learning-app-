package com.example

import com.example.ai.sanitizeJsonPayload
import com.example.data.CurriculumCatalog
import com.example.data.SongLanguage
import com.example.data.calculateNextStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YusufLearnLogicTest {

    @Test
    fun `curriculum catalog covers all multilingual modules without empty fields`() {
        assertEquals(26, CurriculumCatalog.englishAlphabet.size)
        assertTrue(CurriculumCatalog.banglaAlphabet.size >= 25)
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
        }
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
        // Same day keeps current streak
        assertEquals(5L, calculateNextStreak("2026-12-05", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        // Consecutive day increments streak
        assertEquals(6L, calculateNextStreak("2026-12-04", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        // Missed a day resets streak to 1
        assertEquals(1L, calculateNextStreak("2026-12-02", 5L, today = "2026-12-05", yesterday = "2026-12-04"))
        // First-time blank date starts at 1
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
}
