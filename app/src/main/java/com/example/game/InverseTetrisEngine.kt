package com.example.game

import java.util.*

class InverseTetrisEngine(private val listener: GameListener) : BaseEngine() {

    private var playerX = 4
    private val random = Random()
    private var tickCount = 0
    private var shotCount = 0
    private var clearedLinesCount = 0

    init {
        // Initial garbage rows
        val initialRows = (2 + initialLevel).coerceAtMost(6)
        for (r in 0 until initialRows) {
            val hole = random.nextInt(cols)
            for (c in 0 until cols) {
                if (c != hole) grid[r][c] = 1
            }
        }
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++

        // Move garbage down with dynamic interval
        val pushInterval = (22 - level * 2).coerceAtLeast(6)
        if (tickCount % pushInterval == 0) {
            for (r in rows - 1 downTo 1) {
                grid[r] = grid[r - 1].copyOf()
            }
            val hole = random.nextInt(cols)
            grid[0] = IntArray(cols) { if (it == hole) 0 else 1 }
            
            if (grid[rows - 2].any { it == 1 }) {
                isGameOver = true
                listener.onGameOver()
            }
        }

        updateGrid()
    }

    private fun fireShot() {
        shotCount++
        val isBomb = (shotCount % 6 == 0)

        // Find highest open spot in column playerX
        var targetR = -1
        for (r in rows - 2 downTo 0) {
            if (grid[r][playerX] == 1) {
                targetR = r + 1
                break
            }
        }
        if (targetR == -1) {
            targetR = 0
        }

        if (targetR < rows - 1) {
            if (isBomb) {
                // Bomb clears 3x3 area
                val centerR = (targetR - 1).coerceAtLeast(0)
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val er = centerR + dr
                        val ec = playerX + dc
                        if (er in 0 until rows - 1 && ec in 0 until cols) {
                            grid[er][ec] = 0
                        }
                    }
                }
            } else {
                grid[targetR][playerX] = 1
            }
            checkLines()
        }
    }

    private fun checkLines() {
        var r = rows - 1
        while (r >= 0) {
            if (grid[r].all { it == 1 }) {
                for (moveR in r downTo 1) {
                    grid[moveR] = grid[moveR - 1].copyOf()
                }
                grid[0] = IntArray(cols) { 0 }
                clearedLinesCount++
                score += 100 * level
                level = initialLevel + (clearedLinesCount / 5)
                speed = level.coerceAtMost(10)
                listener.onScoreUpdate(score, 0, level, speed)
            } else {
                r--
            }
        }
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = grid[r][c]
            }
        }
        // Player gun
        displayGrid[rows - 1][playerX] = 1
        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        when (input) {
            Input.LEFT -> if (playerX > 0) playerX--
            Input.RIGHT -> if (playerX < cols - 1) playerX++
            Input.ROTATE, Input.UP -> fireShot()
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        updateGrid()
    }
}
