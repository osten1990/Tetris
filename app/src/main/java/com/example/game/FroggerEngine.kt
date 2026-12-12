package com.example.game

class FroggerEngine(private val listener: GameListener) : BaseEngine() {

    private var frogX = 5
    private var frogY = 19
    private val rowsData = Array(rows) { mutableSetOf<Int>() }
    private val rowSpeeds = IntArray(rows) { 2 }
    private val rowDirs = IntArray(rows) { 1 }
    private var tickCount = 0
    private var completedCrossings = 0

    override fun getBaseTickDelay(): Long = 700L

    init {
        setupRows()
    }

    private fun setupRows() {
        // Road zone (rows 11..17): Cars
        for (r in 11..17) {
            rowDirs[r] = if (r % 2 == 0) 1 else -1
            rowSpeeds[r] = if (r % 3 == 0) 2 else 3
            val gap = 4
            for (c in 0 until cols) {
                if (c % gap == 0) rowsData[r].add(c)
            }
        }

        // River zone (rows 2..9): Logs
        for (r in 2..9) {
            rowDirs[r] = if (r % 2 == 0) -1 else 1
            rowSpeeds[r] = if (r % 2 == 0) 2 else 3
            val logLength = 3
            val gap = 5
            for (c in 0 until cols) {
                if (c % gap < logLength) rowsData[r].add(c)
            }
        }
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++

        // Move rows according to their speed & direction
        for (r in 2..17) {
            val speedFactor = rowSpeeds[r]
            if (tickCount % speedFactor == 0) {
                val dir = rowDirs[r]
                val newSet = mutableSetOf<Int>()
                for (c in rowsData[r]) {
                    newSet.add((c + dir + cols) % cols)
                }
                rowsData[r] = newSet

                // If frog is on a river log, move frog with the log!
                if (frogY == r && frogY in 2..9) {
                    frogX += dir
                    if (frogX < 0 || frogX >= cols) {
                        isGameOver = true
                        listener.onGameOver()
                        return
                    }
                }
            }
        }

        checkCollision()
        updateGrid()
    }

    private fun checkCollision() {
        if (frogY in 11..17) {
            // Road: Hit by car
            if (rowsData[frogY].contains(frogX)) {
                isGameOver = true
                listener.onGameOver()
            }
        } else if (frogY in 2..9) {
            // River: Fell into water (not on log)
            if (!rowsData[frogY].contains(frogX)) {
                isGameOver = true
                listener.onGameOver()
            }
        }
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = 0
            }
        }

        // Draw cars and logs
        for (r in 2..17) {
            rowsData[r].forEach { displayGrid[r][it] = 1 }
        }

        // Draw frog
        if (frogY in 0 until rows && frogX in 0 until cols) {
            displayGrid[frogY][frogX] = 1
        }

        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        when (input) {
            Input.UP -> {
                if (frogY > 0) {
                    frogY--
                    if (frogY == 0) {
                        completedCrossings++
                        score += 100 * level
                        level = initialLevel + (completedCrossings / 2)
                        speed = level.coerceAtMost(10)
                        frogY = 19
                        frogX = 5
                        listener.onScoreUpdate(score, 0, level, speed)
                    }
                }
            }
            Input.DOWN -> if (frogY < 19) frogY++
            Input.LEFT -> if (frogX > 0) frogX--
            Input.RIGHT -> if (frogX < cols - 1) frogX++
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        checkCollision()
        updateGrid()
    }
}
