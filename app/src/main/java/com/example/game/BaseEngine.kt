package com.example.game

abstract class BaseEngine {
    val rows = 20
    val cols = 10
    var grid = Array(rows) { IntArray(cols) { 0 } }
    protected val displayGrid = Array(rows) { IntArray(cols) { 0 } }
    
    var score = 0
    var level = 1
    var speed = 1
    var initialLevel = 1
    var initialSpeed = 1
    var subMode = 1
    
    var isGameOver = false
    var isPaused = false
    var isTurbo = false

    open fun getBaseTickDelay(): Long = 500L

    abstract fun tick()
    abstract fun handleInput(input: Input)

    enum class Input {
        UP, DOWN, LEFT, RIGHT, ROTATE, START
    }

    interface GameListener {
        fun onGridUpdate(grid: Array<IntArray>)
        fun onScoreUpdate(score: Int, hiScore: Int, level: Int, speed: Int)
        fun onGameOver()
        fun onNextPieceUpdate(nextPiece: Array<IntArray>?)
    }
}
