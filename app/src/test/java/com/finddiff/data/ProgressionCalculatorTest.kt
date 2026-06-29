package com.finddiff.data

import com.finddiff.domain.model.Difficulty
import com.finddiff.domain.model.GameStatus
import com.finddiff.engine.FindDiffEngine
import com.finddiff.engine.FindDiffGenerator
import com.finddiff.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = FindDiffGenerator.generate(1L, 1, Difficulty.EASY)
        val game = FindDiffEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = FindDiffGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = FindDiffEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = FindDiffEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
