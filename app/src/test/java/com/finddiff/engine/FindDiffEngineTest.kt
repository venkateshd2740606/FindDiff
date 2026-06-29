package com.finddiff.engine

import com.finddiff.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FindDiffEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(FindDiffEngine.validateLevel(level))
    }

    @Test
    fun onTap_findsDifference() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = FindDiffEngine.createInitialGame(level)
        val spot = level.diffSpots.first()
        game = FindDiffEngine.onTap(game, spot.x, spot.y)
        assertEquals(1, game.moves)
        assertTrue(game.foundDiffIds.contains(spot.id))
    }

    @Test
    fun onTap_wrongLocation_incrementsWrongTaps() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = FindDiffEngine.createInitialGame(level)
        val updated = FindDiffEngine.onTap(game, 0.9f, 0.9f)
        assertEquals(1, updated.wrongTaps)
        assertTrue(updated.foundDiffIds.isEmpty())
    }

    @Test
    fun tapAllDiffs_completesGame() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        var game = FindDiffEngine.createInitialGame(level)
        level.diffSpots.forEach { spot ->
            game = FindDiffEngine.onTap(game, spot.x, spot.y)
        }
        assertTrue(FindDiffEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = FindDiffGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(FindDiffEngine.validateLevel(level))
        assertTrue(level.diffCount in 5..7)
        assertTrue(FindDiffEngine.scenesDiffer(level.leftScene, level.rightScene))
    }

    @Test
    fun applyHint_circlesUnfoundDiff() {
        val level = TutorialLevels.getTutorialLevel(1)!!
        val game = FindDiffEngine.createInitialGame(level)
        val hinted = FindDiffEngine.applyHint(game)
        assertNotNull(hinted.hintDiffId)
        assertEquals(1, hinted.hintsUsed)
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = FindDiffGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = FindDiffGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.leftScene, b.leftScene)
        assertEquals(a.rightScene, b.rightScene)
        assertEquals(a.diffSpots, b.diffSpots)
    }

    @Test
    fun tapPayload_roundTrips() {
        val payload = FindDiffEngine.formatTapPayload(0.5f, 0.3f)
        assertEquals("tap:500:300", payload)
        val parsed = FindDiffEngine.parseTapPayload(payload)!!
        assertEquals(0.5f, parsed.first, 0.001f)
        assertEquals(0.3f, parsed.second, 0.001f)
    }

    @Test
    fun tutorialLevels_countIsFive() {
        assertEquals(5, TutorialLevels.all.size)
    }
}
