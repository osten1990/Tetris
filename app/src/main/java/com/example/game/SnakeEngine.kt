package com.example.game

import java.util.*

class SnakeEngine(private val listener: GameListener) : BaseEngine() {

    private val snake = mutableListOf<Point>()
    private var direction = Direction.UP
    private var lastMovedDirection = Direction.UP
    private var food: Point? = null
    private var bonusFood: Point? = null
    private var bonusFoodTimer = 0
    private var foodsEaten = 0
    private var tickCount = 0
    private val random = Random()

    data class Point(val r: Int, val c: Int)
    enum class Direction { UP, DOWN, LEFT, RIGHT }

    init {
        snake.add(Point(10, 5))
        snake.add(Point(11, 5))
        spawnFood()
    }

    private fun spawnFood() {
        var p: Point
        do {
            p = Point(random.nextInt(rows), random.nextInt(cols))
        } while (snake.contains(p) || bonusFood == p)
        food = p
    }

    private fun spawnBonusFood() {
        var p: Point
        do {
            p = Point(random.nextInt(rows), random.nextInt(cols))
        } while (snake.contains(p) || food == p)
        bonusFood = p
        bonusFoodTimer = 15
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++

        if (bonusFoodTimer > 0) {
            bonusFoodTimer--
            if (bonusFoodTimer == 0) {
                bonusFood = null
            }
        }

        lastMovedDirection = direction
        val head = snake[0]
        val isWrapWalls = (initialLevel % 2 != 0)

        val nextR = when (direction) {
            Direction.UP -> head.r - 1
            Direction.DOWN -> head.r + 1
            else -> head.r
        }
        val nextC = when (direction) {
            Direction.LEFT -> head.c - 1
            Direction.RIGHT -> head.c + 1
            else -> head.c
        }

        val newHead: Point
        if (isWrapWalls) {
            newHead = Point((nextR + rows) % rows, (nextC + cols) % cols)
        } else {
            if (nextR < 0 || nextR >= rows || nextC < 0 || nextC >= cols) {
                isGameOver = true
                listener.onGameOver()
                return
            }
            newHead = Point(nextR, nextC)
        }

        if (snake.contains(newHead)) {
            isGameOver = true
            listener.onGameOver()
            return
        }

        snake.add(0, newHead)

        if (newHead == food) {
            foodsEaten++
            score += 10 * level
            level = initialLevel + (foodsEaten / 10)
            speed = (initialSpeed + (foodsEaten / 4)).coerceAtMost(10)
            listener.onScoreUpdate(score, 0, level, speed)
            spawnFood()

            if (foodsEaten % 5 == 0 && bonusFood == null) {
                spawnBonusFood()
            }
        } else if (bonusFood != null && newHead == bonusFood) {
            score += 50 * level
            bonusFood = null
            bonusFoodTimer = 0
            listener.onScoreUpdate(score, 0, level, speed)
        } else {
            snake.removeAt(snake.size - 1)
        }

        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = 0
            }
        }

        snake.forEach { 
            if (it.r in 0 until rows && it.c in 0 until cols) {
                displayGrid[it.r][it.c] = 1 
            }
        }

        food?.let { 
            if (it.r in 0 until rows && it.c in 0 until cols) {
                displayGrid[it.r][it.c] = 1 
            }
        }

        // Blinking bonus food
        bonusFood?.let {
            if (bonusFoodTimer % 2 != 0) {
                if (it.r in 0 until rows && it.c in 0 until cols) {
                    displayGrid[it.r][it.c] = 1
                }
            }
        }

        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        when (input) {
            Input.UP -> if (lastMovedDirection != Direction.DOWN) direction = Direction.UP
            Input.DOWN -> if (lastMovedDirection != Direction.UP) direction = Direction.DOWN
            Input.LEFT -> if (lastMovedDirection != Direction.RIGHT) direction = Direction.LEFT
            Input.RIGHT -> if (lastMovedDirection != Direction.LEFT) direction = Direction.RIGHT
            Input.START -> isPaused = !isPaused
            else -> {}
        }
    }
}
