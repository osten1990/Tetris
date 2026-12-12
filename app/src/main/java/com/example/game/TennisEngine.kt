package com.example.game

import java.util.*

class TennisEngine(private val listener: GameListener) : BaseEngine() {

    private var playerX = 3
    private var cpuX = 3
    private var ballX = 5
    private var ballY = 10
    private var ballDX = 1
    private var ballDY = 1
    private var rallyHits = 0
    private val random = Random()

    private val paddleWidth: Int
        get() = if (level >= 5) 2 else 3

    override fun tick() {
        if (isGameOver || isPaused) return

        // Move ball
        var nextX = ballX + ballDX
        var nextY = ballY + ballDY

        // Wall bounce
        if (nextX < 0) {
            nextX = 0
            ballDX = 1
        } else if (nextX >= cols) {
            nextX = cols - 1
            ballDX = -1
        }

        // CPU AI - paddle follows ball
        val cpuCenter = cpuX + paddleWidth / 2
        if (ballX > cpuCenter && cpuX < cols - paddleWidth) cpuX++
        else if (ballX < cpuCenter && cpuX > 0) cpuX--

        // Player paddle collision
        if (nextY >= rows - 1) {
            val hitOffset = nextX - playerX
            if (hitOffset in 0 until paddleWidth) {
                ballDY = -1
                if (hitOffset == 0) ballDX = -1
                else if (hitOffset == paddleWidth - 1) ballDX = 1
                
                nextY = rows - 2
                rallyHits++
                score += 10 * level
                level = initialLevel + (rallyHits / 5)
                speed = level.coerceAtMost(10)
                listener.onScoreUpdate(score, 0, level, speed)
            } else {
                isGameOver = true
                listener.onGameOver()
                return
            }
        } 
        // CPU paddle collision
        else if (nextY <= 0) {
            val hitOffset = nextX - cpuX
            if (hitOffset in 0 until paddleWidth) {
                ballDY = 1
                if (hitOffset == 0) ballDX = -1
                else if (hitOffset == paddleWidth - 1) ballDX = 1
                nextY = 1
            } else {
                // CPU missed
                resetBall()
                score += 50 * level
                listener.onScoreUpdate(score, 0, level, speed)
                return
            }
        }

        ballX = nextX
        ballY = nextY

        updateGrid()
    }

    private fun resetBall() {
        ballX = 5
        ballY = 10
        ballDX = if (random.nextBoolean()) 1 else -1
        ballDY = 1
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = 0
            }
        }
        
        // Draw paddles
        for (i in 0 until paddleWidth) {
            if (playerX + i in 0 until cols) displayGrid[rows - 1][playerX + i] = 1
            if (cpuX + i in 0 until cols) displayGrid[0][cpuX + i] = 1
        }
        
        // Draw ball
        if (ballY in 0 until rows && ballX in 0 until cols) {
            displayGrid[ballY][ballX] = 1
        }
        
        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        when (input) {
            Input.LEFT -> if (playerX > 0) playerX--
            Input.RIGHT -> if (playerX < cols - paddleWidth) playerX++
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        updateGrid()
    }
}
