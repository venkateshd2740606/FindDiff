package com.finddiff.engine

import androidx.compose.ui.graphics.Color
import com.finddiff.domain.model.DiffSpot
import com.finddiff.domain.model.FindDiffGame
import com.finddiff.domain.model.FindDiffLevel
import com.finddiff.domain.model.GameStatus
import com.finddiff.domain.model.SceneElement
import kotlin.math.sqrt

object FindDiffPalette {
    val colors: List<Color> = listOf(
        Color(0xFFEF5350),
        Color(0xFF42A5F5),
        Color(0xFF66BB6A),
        Color(0xFFFFA726),
        Color(0xFFAB47BC),
        Color(0xFF26A69A),
        Color(0xFF5C6BC0),
        Color(0xFFEC407A),
        Color(0xFF8D6E63),
        Color(0xFF78909C)
    )

    fun colorForIndex(index: Int): Color = colors[index % colors.size]
}

object FindDiffEngine {

    const val TAP_SCALE = 1000

    fun createInitialGame(level: FindDiffLevel): FindDiffGame = FindDiffGame(level = level)

    fun formatTapPayload(x: Float, y: Float): String {
        val xi = (x.coerceIn(0f, 1f) * TAP_SCALE).toInt()
        val yi = (y.coerceIn(0f, 1f) * TAP_SCALE).toInt()
        return "tap:$xi:$yi"
    }

    fun parseTapPayload(payload: String): Pair<Float, Float>? {
        if (!payload.startsWith("tap:")) return null
        val parts = payload.removePrefix("tap:").split(":")
        if (parts.size != 2) return null
        val x = parts[0].toIntOrNull()?.div(TAP_SCALE.toFloat()) ?: return null
        val y = parts[1].toIntOrNull()?.div(TAP_SCALE.toFloat()) ?: return null
        return x to y
    }

    fun onTap(game: FindDiffGame, x: Float, y: Float): FindDiffGame {
        if (game.isCompleted) return game
        val spot = findSpotAt(game.level.diffSpots, game.foundDiffIds, x, y)
        if (spot == null) {
            return game.copy(
                wrongTaps = game.wrongTaps + 1,
                hintDiffId = null,
                lastPlayedAt = System.currentTimeMillis()
            )
        }
        val found = game.foundDiffIds + spot.id
        val won = found.size >= game.level.diffCount
        return game.copy(
            foundDiffIds = found,
            hintDiffId = null,
            moves = game.moves + 1,
            status = if (won) GameStatus.COMPLETED else game.status,
            completedAt = if (won) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun findSpotAt(
        spots: List<DiffSpot>,
        found: Set<Int>,
        x: Float,
        y: Float
    ): DiffSpot? = spots
        .filter { it.id !in found }
        .minByOrNull { distance(x, y, it.x, it.y) }
        ?.takeIf { distance(x, y, it.x, it.y) <= it.radius }

    private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }

    fun isWon(game: FindDiffGame): Boolean =
        game.foundDiffIds.size >= game.level.diffCount

    fun getHintMove(game: FindDiffGame): Int? {
        if (isWon(game)) return null
        return game.level.diffSpots.firstOrNull { it.id !in game.foundDiffIds }?.id
    }

    fun applyHint(game: FindDiffGame): FindDiffGame {
        val hintId = getHintMove(game) ?: return game
        return game.copy(
            hintDiffId = hintId,
            hintsUsed = game.hintsUsed + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun validateLevel(level: FindDiffLevel): Boolean {
        if (level.leftScene.isEmpty() || level.rightScene.isEmpty()) return false
        if (level.diffSpots.isEmpty()) return false
        if (level.diffCount !in 5..7 && !level.isTutorial) return false
        if (level.isTutorial && level.diffCount !in 1..7) return false
        if (level.diffSpots.size != level.diffCount) return false
        val game = createInitialGame(level)
        return !isWon(game)
    }

    fun optimalMoveCount(game: FindDiffGame): Int = game.level.diffCount

    fun scenesDiffer(left: List<SceneElement>, right: List<SceneElement>): Boolean {
        if (left.size != right.size) return true
        return left.zip(right).any { (l, r) ->
            l.type != r.type || l.colorIndex != r.colorIndex ||
                kotlin.math.abs(l.x - r.x) > 0.001f || kotlin.math.abs(l.y - r.y) > 0.001f ||
                kotlin.math.abs(l.width - r.width) > 0.001f || kotlin.math.abs(l.height - r.height) > 0.001f
        }
    }
}
