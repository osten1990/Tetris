package com.example.game

import java.util.*

class SpaceWarEngine(private val listener: GameListener) : BaseEngine() {

    data class Point(var r: Int, var c: Int, var dir: Int = 1)
    data class Bullet(var r: Int, var c: Int, val isPlayer: Boolean)

    private var playerX = 4
    private val enemies = mutableListOf<Point>()
    private val bullets = mutableListOf<Bullet>()
    private val bunkers = Array(rows) { IntArray(cols) { 0 } }
    
    private val random = Random()
    var tickCount = 0
    private var destroyedEnemies = 0

    init {
        // Setup defensive bunkers at row 16
        bunkers[16][1] = 1; bunkers[16][2] = 1
        bunkers[16][4] = 1; bunkers[16][5] = 1
        bunkers[16][7] = 1; bunkers[16][8] = 1
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++

        // Move bullets
        val bIter = bullets.iterator()
        while (bIter.hasNext()) {
            val b = bIter.next()
            if (b.isPlayer) {
                b.r--
            } else {
                b.r++
            }

            if (b.r < 0 || b.r >= rows) {
                bIter.remove()
                continue
            }

            // Hit bunker
            if (bunkers[b.r][b.c] == 1) {
                bunkers[b.r][b.c] = 0
                bIter.remove()
                continue
            }

            // Player bullet hits enemy
            if (b.isPlayer) {
                val eIter = enemies.iterator()
                var hit = false
                while (eIter.hasNext()) {
                    val e = eIter.next()
                    if (e.r == b.r && e.c == b.c) {
                        eIter.remove()
                        hit = true
                        destroyedEnemies++
                        score += 50 * level
                        level = initialLevel + (destroyedEnemies / 5)
                        speed = level.coerceAtMost(10)
                        listener.onScoreUpdate(score, 0, level, speed)
                        break
                    }
                }
                if (hit) {
                    bIter.remove()
                    continue
                }
            } else {
                // Enemy bullet hits player (player ship occupied cells: r=18..19, c=playerX-1..playerX+1)
                if (b.r >= 18 && b.c in (playerX - 1)..(playerX + 1)) {
                    isGameOver = true
                    listener.onGameOver()
                    return
                }
            }
        }

        // Move enemies (zig-zag movement down)
        if (tickCount % 4 == 0) {
            val eIter = enemies.iterator()
            while (eIter.hasNext()) {
                val e = eIter.next()
                e.r++
                e.c = (e.c + e.dir).coerceIn(0, cols - 1)
                if (e.c == 0 || e.c == cols - 1) e.dir *= -1

                // Enemy shoots
                if (random.nextFloat() < 0.25f) {
                    bullets.add(Bullet(e.r + 1, e.c, isPlayer = false))
                }

                if (e.r >= 18) {
                    isGameOver = true
                    listener.onGameOver()
                    return
                }
            }
        }

        // Spawn enemies
        if (tickCount % 8 == 0 && enemies.size < 4) {
            val spawnC = random.nextInt(cols)
            val dir = if (random.nextBoolean()) 1 else -1
            enemies.add(Point(0, spawnC, dir))
        }

        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = bunkers[r][c]
            }
        }

        // Player ship
        if (playerX in 0 until cols) displayGrid[rows - 1][playerX] = 1
        if (playerX + 1 in 0 until cols) displayGrid[rows - 1][playerX + 1] = 1
        if (playerX - 1 in 0 until cols) displayGrid[rows - 1][playerX - 1] = 1
        if (playerX in 0 until cols) displayGrid[rows - 2][playerX] = 1

        // Enemies
        enemies.forEach {
            if (it.r in 0 until rows && it.c in 0 until cols) {
                displayGrid[it.r][it.c] = 1
            }
        }

        // Bullets
        bullets.forEach {
            if (it.r in 0 until rows && it.c in 0 until cols) {
                displayGrid[it.r][it.c] = 1
            }
        }

        listener.onGridUpdate(displayGrid)
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        when (input) {
            Input.LEFT -> if (playerX > 1) playerX--
            Input.RIGHT -> if (playerX < cols - 2) playerX++
            Input.ROTATE, Input.UP -> {
                if (bullets.none { it.isPlayer }) {
                    bullets.add(Bullet(rows - 3, playerX, isPlayer = true))
                }
            }
            Input.START -> isPaused = !isPaused
            else -> {}
        }
        updateGrid()
    }
}
