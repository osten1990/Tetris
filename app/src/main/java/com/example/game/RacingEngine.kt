package com.example.game

import java.util.*

class RacingEngine(private val listener: GameListener) : BaseEngine() {

    private var playerX = 1 // Pixel position from 1 to 6 (car width = 3, cols 1..8)
    private val enemies = mutableListOf<Enemy>()
    private val random = Random()
    private var tickCount = 0
    private var passedCars = 0

    data class Enemy(var r: Int, val x: Int)

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++
        
        // Move enemies
        val iterator = enemies.iterator()
        while (iterator.hasNext()) {
            val enemy = iterator.next()
            enemy.r++
            if (enemy.r > rows) {
                iterator.remove()
                passedCars++
                score += 10 * level
                level = initialLevel + (passedCars / 10)
                speed = (initialSpeed + (passedCars / 5)).coerceAtMost(10)
                listener.onScoreUpdate(score, 0, level, speed)
            }
        }

        // Spawn new enemy at pixel position (1..6) ensuring no immediate overlap
        val canSpawn = enemies.none { it.r < 2 }
        if (tickCount % 8 == 0 && canSpawn) {
            val spawnX = random.nextInt(6) + 1 // 1..6
            enemies.add(Enemy(-4, spawnX))
        }

        // Check collision using bounding box
        for (enemy in enemies) {
            val enemyRStart = enemy.r
            val enemyREnd = enemy.r + 3
            val enemyXStart = enemy.x
            val enemyXEnd = enemy.x + 2
            
            if (enemyREnd >= 16 && enemyRStart <= 19) {
                if (enemyXEnd >= playerX && enemyXStart <= playerX + 2) {
                    isGameOver = true
                    listener.onGameOver()
                }
            }
        }

        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = 0
            }
        }
        
        // Draw player car (x = 1..6)
        drawCar(displayGrid, 16, playerX)
        
        // Draw enemies (x = 1..6)
        for (enemy in enemies) {
            drawCar(displayGrid, enemy.r, enemy.x)
        }

        // Draw animated road borders on left (col 0) and right (col 9) LAST
        for (r in 0 until rows) {
            if ((r + tickCount) % 2 == 0) {
                displayGrid[r][0] = 1
                displayGrid[r][cols - 1] = 1
            }
        }
        
        listener.onGridUpdate(displayGrid)
    }

    private fun drawCar(grid: Array<IntArray>, r: Int, x: Int) {
        val carShape = arrayOf(
            intArrayOf(0, 1, 0),
            intArrayOf(1, 1, 1),
            intArrayOf(0, 1, 0),
            intArrayOf(1, 0, 1)
        )
        for (i in carShape.indices) {
            for (j in carShape[i].indices) {
                if (carShape[i][j] == 1) {
                    val targetR = r + i
                    val targetC = x + j
                    if (targetR in 0 until rows && targetC in 0 until cols) {
                        grid[targetR][targetC] = 1
                    }
                }
            }
        }
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        when (input) {
            Input.LEFT -> if (playerX > 1) playerX--
            Input.RIGHT -> if (playerX < 6) playerX++
            Input.DOWN -> {
                // Brake
            }
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        updateGrid()
    }
}
