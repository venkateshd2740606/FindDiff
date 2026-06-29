package com.finddiff.engine

import com.finddiff.domain.model.DiffSpot
import com.finddiff.domain.model.Difficulty
import com.finddiff.domain.model.FindDiffLevel
import com.finddiff.domain.model.GenerationProfile
import com.finddiff.domain.model.SceneElement
import com.finddiff.domain.model.ShapeType
import kotlin.random.Random

object FindDiffGenerator {

    private const val GRID_COLS = 4
    private const val GRID_ROWS = 5

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): FindDiffLevel {
        var attemptSeed = seed
        repeat(64) {
            val level = buildLevel(attemptSeed, levelNumber, difficulty, generationProfile)
            if (FindDiffEngine.validateLevel(level)) return level
            attemptSeed++
        }
        return TutorialLevels.getTutorialLevel(0)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): FindDiffLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Find the Difference Level\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): FindDiffLevel {
        val random = Random(seed)
        val diffCount = diffCountFor(difficulty, profile.colorCountModifier)
        val elementCount = elementCountFor(difficulty) + profile.emptyTubeModifier.coerceIn(0, 2)
        val leftScene = generateBaseScene(random, elementCount)
        val (rightScene, diffSpots) = applyDifferences(leftScene, diffCount, random)
        return FindDiffLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            leftScene = leftScene,
            rightScene = rightScene,
            diffSpots = diffSpots,
            diffCount = diffCount,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateBaseScene(random: Random, elementCount: Int): List<SceneElement> {
        val cells = (0 until GRID_ROWS * GRID_COLS).shuffled(random).take(elementCount)
        return cells.mapIndexed { index, cell ->
            val col = cell % GRID_COLS
            val row = cell / GRID_COLS
            val x = 0.12f + col * 0.22f + random.nextFloat() * 0.04f
            val y = 0.1f + row * 0.17f + random.nextFloat() * 0.04f
            val size = 0.07f + random.nextFloat() * 0.05f
            SceneElement(
                id = index,
                type = ShapeType.entries[random.nextInt(ShapeType.entries.size)],
                x = x,
                y = y,
                width = size,
                height = size * (0.8f + random.nextFloat() * 0.4f),
                colorIndex = random.nextInt(FindDiffPalette.colors.size),
                rotation = random.nextInt(4) * 15f
            )
        }
    }

    fun applyDifferences(
        leftScene: List<SceneElement>,
        diffCount: Int,
        random: Random
    ): Pair<List<SceneElement>, List<DiffSpot>> {
        val right = leftScene.map { it.copy() }.toMutableList()
        val spots = mutableListOf<DiffSpot>()
        val candidates = leftScene.indices.shuffled(random).take(diffCount.coerceAtMost(leftScene.size))

        candidates.forEachIndexed { spotId, elementIndex ->
            val original = leftScene[elementIndex]
            val modType = spotId % 4
            when (modType) {
                0 -> {
                    var newColor = random.nextInt(FindDiffPalette.colors.size)
                    while (newColor == original.colorIndex) {
                        newColor = random.nextInt(FindDiffPalette.colors.size)
                    }
                    right[elementIndex] = original.copy(colorIndex = newColor)
                    spots += DiffSpot(spotId, original.x, original.y)
                }
                1 -> {
                    right[elementIndex] = original.copy(
                        width = original.width * 1.45f,
                        height = original.height * 1.45f
                    )
                    spots += DiffSpot(spotId, original.x, original.y)
                }
                2 -> {
                    right[elementIndex] = original.copy(
                        x = (original.x + 0.06f).coerceAtMost(0.92f),
                        y = (original.y + 0.04f).coerceAtMost(0.9f)
                    )
                    spots += DiffSpot(spotId, original.x, original.y, radius = 0.1f)
                }
                else -> {
                    right[elementIndex] = original.copy(
                        type = ShapeType.entries.filter { it != original.type }
                            .random(random)
                    )
                    spots += DiffSpot(spotId, original.x, original.y)
                }
            }
        }

        while (spots.size < diffCount) {
            val spotId = spots.size
            val x = 0.15f + random.nextFloat() * 0.7f
            val y = 0.15f + random.nextFloat() * 0.7f
            val extra = SceneElement(
                id = 1000 + spotId,
                type = ShapeType.STAR,
                x = x,
                y = y,
                width = 0.08f,
                height = 0.08f,
                colorIndex = random.nextInt(FindDiffPalette.colors.size)
            )
            right.add(extra)
            spots += DiffSpot(spotId, x, y)
        }

        return right to spots
    }

    private fun diffCountFor(difficulty: Difficulty, modifier: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 5
            Difficulty.EASY -> 5
            Difficulty.MEDIUM -> 6
            Difficulty.HARD -> 6
            Difficulty.EXPERT -> 7
            Difficulty.MASTER -> 7
            Difficulty.ENDLESS -> 6
        }
        return (base + modifier).coerceIn(5, 7)
    }

    private fun elementCountFor(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.BEGINNER, Difficulty.EASY -> 10
        Difficulty.MEDIUM, Difficulty.HARD -> 12
        Difficulty.EXPERT, Difficulty.MASTER -> 14
        Difficulty.ENDLESS -> 12
    }
}
