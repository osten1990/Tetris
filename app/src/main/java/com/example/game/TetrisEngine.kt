package com.example.game

import java.util.*

class TetrisEngine(private val listener: GameListener) : BaseEngine() {

    private val random = Random()
    private var currentPiece: Array<IntArray>? = null
    private var nextPiece: Array<IntArray>? = null
    private var pieceX = 0
    private var pieceY = 0
    private var totalLinesCleared = 0
    private var isGarbageInitialized = false

    private val shapes = listOf(
        arrayOf(intArrayOf(1, 1, 1, 1)), // I
        arrayOf(intArrayOf(1, 1), intArrayOf(1, 1)), // O
        arrayOf(intArrayOf(0, 1, 0), intArrayOf(1, 1, 1)), // T
        arrayOf(intArrayOf(0, 1, 1), intArrayOf(1, 1, 0)), // S
        arrayOf(intArrayOf(1, 1, 0), intArrayOf(0, 1, 1)), // Z
        arrayOf(intArrayOf(1, 0, 0), intArrayOf(1, 1, 1)), // J
        arrayOf(intArrayOf(0, 0, 1), intArrayOf(1, 1, 1))  // L
    )

    init {
        spawnPiece()
    }

    private fun checkInitGarbage() {
        if (!isGarbageInitialized) {
            isGarbageInitialized = true
            if (initialLevel > 1) {
                val garbageRows = (initialLevel - 1).coerceAtMost(8)
                for (r in rows - garbageRows until rows) {
                    val hole = random.nextInt(cols)
                    for (c in 0 until cols) {
                        if (c != hole) {
                            grid[r][c] = if (random.nextFloat() > 0.3f) 1 else 0
                        }
                    }
                }
            }
        }
    }

    private fun spawnPiece() {
        checkInitGarbage()
        if (nextPiece == null) {
            nextPiece = shapes[random.nextInt(shapes.size)]
        }
        currentPiece = nextPiece
        nextPiece = shapes[random.nextInt(shapes.size)]
        
        listener.onNextPieceUpdate(nextPiece)
        
        pieceX = cols / 2 - (currentPiece!![0].size / 2)
        pieceY = 0
        if (!canPlace(currentPiece!!, pieceX, pieceY)) {
            isGameOver = true
            listener.onGameOver()
        }
    }

    private fun canPlace(piece: Array<IntArray>, x: Int, y: Int): Boolean {
        for (r in piece.indices) {
            for (c in piece[r].indices) {
                if (piece[r][c] == 1) {
                    val targetR = y + r
                    val targetC = x + c
                    if (targetR < 0 || targetR >= rows || targetC < 0 || targetC >= cols) return false
                    if (grid[targetR][targetC] == 1) return false
                }
            }
        }
        return true
    }

    private fun lockPiece() {
        currentPiece?.let { piece ->
            for (r in piece.indices) {
                for (c in piece[r].indices) {
                    if (piece[r][c] == 1) {
                        grid[pieceY + r][pieceX + c] = 1
                    }
                }
            }
        }
        clearLines()
        spawnPiece()
    }

    private fun clearLines() {
        var linesCleared = 0
        var r = rows - 1
        while (r >= 0) {
            if (grid[r].all { it == 1 }) {
                for (moveR in r downTo 1) {
                    grid[moveR] = grid[moveR - 1].copyOf()
                }
                grid[0] = IntArray(cols) { 0 }
                linesCleared++
            } else {
                r--
            }
        }
        if (linesCleared > 0) {
            totalLinesCleared += linesCleared
            val basePoints = when (linesCleared) {
                1 -> 100
                2 -> 300
                3 -> 700
                4 -> 1500
                else -> linesCleared * 100
            }
            score += basePoints * level
            level = initialLevel + (totalLinesCleared / 10)
            speed = level.coerceAtMost(10)
            listener.onScoreUpdate(score, 0, level, speed)
        }
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        checkInitGarbage()
        if (canPlace(currentPiece!!, pieceX, pieceY + 1)) {
            pieceY++
        } else {
            lockPiece()
        }
        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = grid[r][c]
            }
        }
        
        currentPiece?.let { piece ->
            for (r in piece.indices) {
                for (c in piece[r].indices) {
                    if (piece[r][c] == 1) {
                        val targetR = pieceY + r
                        val targetC = pieceX + c
                        if (targetR in 0 until rows && targetC in 0 until cols) {
                            displayGrid[targetR][targetC] = 1
                        }
                    }
                }
            }
        }
        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        checkInitGarbage()
        when (input) {
            Input.LEFT -> if (canPlace(currentPiece!!, pieceX - 1, pieceY)) pieceX--
            Input.RIGHT -> if (canPlace(currentPiece!!, pieceX + 1, pieceY)) pieceX++
            Input.DOWN -> if (canPlace(currentPiece!!, pieceX, pieceY + 1)) pieceY++
            Input.UP -> {
                currentPiece?.let { piece ->
                    while (canPlace(piece, pieceX, pieceY + 1)) {
                        pieceY++
                    }
                    lockPiece()
                }
            }
            Input.ROTATE -> rotatePiece()
            Input.START -> isPaused = !isPaused
        }
        updateGrid()
    }

    private fun rotatePiece() {
        val piece = currentPiece ?: return
        val r = piece.size
        val c = piece[0].size
        val rotated = Array(c) { IntArray(r) }
        for (i in 0 until r) {
            for (j in 0 until c) {
                rotated[j][r - 1 - i] = piece[i][j]
            }
        }
        if (canPlace(rotated, pieceX, pieceY)) {
            currentPiece = rotated
        }
    }
}
