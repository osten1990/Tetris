package com.example.game

import java.util.*

class BrickBreakerEngine(private val listener: GameListener) : BaseEngine() {

    private var paddleX = 3
    private val paddleWidth = 3
    private var ballX = 4
    private var ballY = 18
    private var ballDX = 1
    private var ballDY = -1
    private var isBallLaunched = false
    private val random = Random()
    
    init {
        spawnBricks()
    }

    private fun spawnBricks() {
        grid = Array(rows) { IntArray(cols) { 0 } }
        val numRows = (3 + (level % 4)).coerceAtMost(6)
        for (r in 2 until 2 + numRows) {
            for (c in 0 until cols) {
                grid[r][c] = if (level >= 3 && random.nextBoolean()) 2 else 1
            }
        }
    }

    override fun tick() {
        if (isGameOver || isPaused) return

        if (!isBallLaunched) {
            ballX = paddleX + 1
            ballY = rows - 2
            updateGrid()
            return
        }

        var newX = ballX + ballDX
        var newY = ballY + ballDY

        // Wall Bounce (Left/Right)
        if (newX < 0) {
            newX = 0
            ballDX = 1
        } else if (newX >= cols) {
            newX = cols - 1
            ballDX = -1
        }

        // Top Wall Bounce
        if (newY < 0) {
            newY = 0
            ballDY = 1
        }

        // Paddle Collision
        if (newY >= rows - 1) {
            val hitOffset = newX - paddleX
            if (hitOffset in 0 until paddleWidth) {
                ballDY = -1
                if (hitOffset == 0) ballDX = -1
                else if (hitOffset == paddleWidth - 1) ballDX = 1
                newY = rows - 2
            } else {
                isGameOver = true
                listener.onGameOver()
                return
            }
        }

        // Brick Collision
        var collided = false
        if (newY in 0 until rows && ballX in 0 until cols && grid[newY][ballX] > 0) {
            grid[newY][ballX]--
            ballDY *= -1
            newY = ballY
            collided = true
        } else if (ballY in 0 until rows && newX in 0 until cols && grid[ballY][newX] > 0) {
            grid[ballY][newX]--
            ballDX *= -1
            newX = ballX
            collided = true
        } else if (newY in 0 until rows && newX in 0 until cols && grid[newY][newX] > 0) {
            grid[newY][newX]--
            ballDX *= -1
            ballDY *= -1
            newX = ballX
            newY = ballY
            collided = true
        }

        if (collided) {
            score += 20 * level
            listener.onScoreUpdate(score, 0, level, speed)
            if (isLevelCleared()) {
                resetLevel()
                return
            }
        }

        ballX = newX
        ballY = newY

        updateGrid()
    }

    private fun isLevelCleared(): Boolean {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] > 0) return false
            }
        }
        return true
    }

    private fun resetLevel() {
        level++
        speed = (initialSpeed + level - 1).coerceAtMost(10)
        isBallLaunched = false
        paddleX = 3
        ballX = 4
        ballY = 18
        ballDX = if (random.nextBoolean()) 1 else -1
        ballDY = -1
        spawnBricks()
        listener.onScoreUpdate(score, 0, level, speed)
        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = if (grid[r][c] > 0) 1 else 0
            }
        }
        
        // Draw paddle
        for (i in 0 until paddleWidth) {
            if (paddleX + i in 0 until cols) displayGrid[rows - 1][paddleX + i] = 1
        }
        
        // Draw ball
        if (ballY in 0 until rows && ballX in 0 until cols) {
            displayGrid[ballY][ballX] = 1
        }
        
        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        when (input) {
            Input.LEFT -> {
                if (paddleX > 0) paddleX--
                if (!isBallLaunched) ballX = paddleX + 1
            }
            Input.RIGHT -> {
                if (paddleX < cols - paddleWidth) paddleX++
                if (!isBallLaunched) ballX = paddleX + 1
            }
            Input.ROTATE, Input.UP -> isBallLaunched = true
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        updateGrid()
    }
}
