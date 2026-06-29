package com.finddiff.engine

import com.finddiff.domain.model.DiffSpot
import com.finddiff.domain.model.Difficulty
import com.finddiff.domain.model.FindDiffLevel
import com.finddiff.domain.model.SceneElement
import com.finddiff.domain.model.ShapeType

object TutorialLevels {

    val all: List<FindDiffLevel> = listOf(
        level1OneDiff(),
        level2TwoDiffs(),
        level3ColorChange(),
        level4MixedShapes(),
        level5FullChallenge()
    )

    fun getTutorialLevel(index: Int): FindDiffLevel? = all.getOrNull(index)

    private fun baseElements(): List<SceneElement> = listOf(
        SceneElement(0, ShapeType.CIRCLE, 0.2f, 0.2f, 0.1f, 0.1f, 0),
        SceneElement(1, ShapeType.RECT, 0.5f, 0.2f, 0.12f, 0.08f, 1),
        SceneElement(2, ShapeType.TRIANGLE, 0.75f, 0.25f, 0.1f, 0.1f, 2),
        SceneElement(3, ShapeType.STAR, 0.25f, 0.55f, 0.1f, 0.1f, 3),
        SceneElement(4, ShapeType.DIAMOND, 0.55f, 0.55f, 0.1f, 0.1f, 4),
        SceneElement(5, ShapeType.CIRCLE, 0.75f, 0.6f, 0.09f, 0.09f, 5)
    )

    private fun level1OneDiff(): FindDiffLevel {
        val left = baseElements()
        val right = left.map { it.copy() }.toMutableList()
        right[0] = right[0].copy(colorIndex = 6)
        return FindDiffLevel(
            seed = 1,
            levelNumber = 1,
            difficulty = Difficulty.BEGINNER,
            isTutorial = true,
            leftScene = left,
            rightScene = right,
            diffSpots = listOf(DiffSpot(0, 0.2f, 0.2f)),
            diffCount = 1
        )
    }

    private fun level2TwoDiffs(): FindDiffLevel {
        val left = baseElements()
        val right = left.map { it.copy() }.toMutableList()
        right[1] = right[1].copy(colorIndex = 7)
        right[3] = right[3].copy(width = 0.15f, height = 0.15f)
        return FindDiffLevel(
            seed = 2,
            levelNumber = 2,
            difficulty = Difficulty.BEGINNER,
            isTutorial = true,
            leftScene = left,
            rightScene = right,
            diffSpots = listOf(
                DiffSpot(0, 0.5f, 0.2f),
                DiffSpot(1, 0.25f, 0.55f)
            ),
            diffCount = 2
        )
    }

    private fun level3ColorChange(): FindDiffLevel {
        val left = baseElements() + SceneElement(6, ShapeType.RECT, 0.4f, 0.8f, 0.14f, 0.07f, 6)
        val right = left.map { it.copy() }.toMutableList()
        right[2] = right[2].copy(colorIndex = 8)
        right[4] = right[4].copy(type = ShapeType.STAR)
        right[6] = right[6].copy(colorIndex = 9)
        return FindDiffLevel(
            seed = 3,
            levelNumber = 3,
            difficulty = Difficulty.EASY,
            isTutorial = true,
            leftScene = left,
            rightScene = right,
            diffSpots = listOf(
                DiffSpot(0, 0.75f, 0.25f),
                DiffSpot(1, 0.55f, 0.55f),
                DiffSpot(2, 0.4f, 0.8f)
            ),
            diffCount = 3
        )
    }

    private fun level4MixedShapes(): FindDiffLevel {
        val left = baseElements() + listOf(
            SceneElement(6, ShapeType.TRIANGLE, 0.15f, 0.8f, 0.1f, 0.1f, 6),
            SceneElement(7, ShapeType.CIRCLE, 0.65f, 0.8f, 0.11f, 0.11f, 7)
        )
        val right = left.map { it.copy() }.toMutableList()
        right[0] = right[0].copy(x = 0.26f)
        right[2] = right[2].copy(colorIndex = 1)
        right[5] = right[5].copy(type = ShapeType.DIAMOND)
        right[7] = right[7].copy(width = 0.16f, height = 0.16f)
        return FindDiffLevel(
            seed = 4,
            levelNumber = 4,
            difficulty = Difficulty.EASY,
            isTutorial = true,
            leftScene = left,
            rightScene = right,
            diffSpots = listOf(
                DiffSpot(0, 0.2f, 0.2f),
                DiffSpot(1, 0.75f, 0.25f),
                DiffSpot(2, 0.75f, 0.6f),
                DiffSpot(3, 0.65f, 0.8f)
            ),
            diffCount = 4
        )
    }

    private fun level5FullChallenge(): FindDiffLevel {
        val random = kotlin.random.Random(5)
        val left = FindDiffGenerator.generateBaseScene(random, 12)
        val (right, spots) = FindDiffGenerator.applyDifferences(left, 5, random)
        return FindDiffLevel(
            seed = 5,
            levelNumber = 5,
            difficulty = Difficulty.MEDIUM,
            isTutorial = true,
            leftScene = left,
            rightScene = right,
            diffSpots = spots,
            diffCount = 5
        )
    }
}
