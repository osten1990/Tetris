package com.example.game

import java.util.*

class TanksEngine(private val listener: GameListener) : BaseEngine() {

    enum class Direction { UP, DOWN, LEFT, RIGHT }

    data class Bullet(var r: Int, var c: Int, val dr: Int, val dc: Int, val isPlayer: Boolean)
    data class EnemyTank(var r: Int, var c: Int)

    private var playerR = 17
    private var playerC = 3
    private var playerDir = Direction.UP

    private val enemies = mutableListOf<EnemyTank>()
    private val bullets = mutableListOf<Bullet>()
    private val walls = Array(rows) { IntArray(cols) { 0 } }
    
    private val random = Random()
    private var tickCount = 0
    private var destroyedTanks = 0

    init {
        setupMap()
    }

    private fun setupMap() {
        // Base HQ at bottom center
        grid[18][4] = 1; grid[18][5] = 1
        grid[19][4] = 1; grid[19][5] = 1

        // Destructible brick walls around middle
        for (c in 1..2) { walls[12][c] = 1; walls[13][c] = 1 }
        for (c in 7..8) { walls[12][c] = 1; walls[13][c] = 1 }
        for (c in 4..5) { walls[8][c] = 1; walls[9][c] = 1 }
    }

    override fun tick() {
        if (isGameOver || isPaused) return
        tickCount++

        // Move bullets
        val bIter = bullets.iterator()
        while (bIter.hasNext()) {
            val b = bIter.next()
            b.r += b.dr
            b.c += b.dc

            // Out of bounds
            if (b.r < 0 || b.r >= rows || b.c < 0 || b.c >= cols) {
                bIter.remove()
                continue
            }

            // Hit wall
            if (walls[b.r][b.c] == 1) {
                walls[b.r][b.c] = 0
                bIter.remove()
                continue
            }

            // Hit Base
            if ((b.r == 18 || b.r == 19) && (b.c == 4 || b.c == 5)) {
                grid[b.r][b.c] = 0
                isGameOver = true
                listener.onGameOver()
                return
            }

            // Player Bullet hits Enemy Tank
            if (b.isPlayer) {
                val eIter = enemies.iterator()
                var hit = false
                while (eIter.hasNext()) {
                    val e = eIter.next()
                    if (b.r in e.r..e.r + 2 && b.c in e.c..e.c + 2) {
                        eIter.remove()
                        hit = true
                        destroyedTanks++
                        score += 50 * level
                        level = initialLevel + (destroyedTanks / 5)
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
                // Enemy Bullet hits Player Tank
                if (b.r in playerR..playerR + 2 && b.c in playerC..playerC + 2) {
                    isGameOver = true
                    listener.onGameOver()
                    return
                }
            }
        }

        // Move enemies
        if (tickCount % 4 == 0) {
            val eIter = enemies.iterator()
            while (eIter.hasNext()) {
                val e = eIter.next()
                e.r++

                // Enemy shoots
                if (random.nextFloat() < 0.3f) {
                    bullets.add(Bullet(e.r + 3, e.c + 1, 1, 0, isPlayer = false))
                }

                // Enemy reaches base/bottom
                if (e.r + 2 >= 18) {
                    isGameOver = true
                    listener.onGameOver()
                    return
                }
            }
        }

        // Spawn enemies
        if (tickCount % 12 == 0 && enemies.size < 3) {
            val spawnC = if (random.nextBoolean()) 1 else 6
            enemies.add(EnemyTank(0, spawnC))
        }

        updateGrid()
    }

    private fun updateGrid() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                displayGrid[r][c] = walls[r][c] or grid[r][c]
            }
        }

        // Draw player tank
        drawTank(displayGrid, playerR, playerC, playerDir)

        // Draw enemies
        for (e in enemies) {
            drawTank(displayGrid, e.r, e.c, Direction.DOWN)
        }

        // Draw bullets
        for (b in bullets) {
            if (b.r in 0 until rows && b.c in 0 until cols) {
                displayGrid[b.r][b.c] = 1
            }
        }

        listener.onGridUpdate(displayGrid)
    }

    private fun drawTank(g: Array<IntArray>, r: Int, c: Int, dir: Direction) {
        val shape = when (dir) {
            Direction.UP -> arrayOf(
                intArrayOf(0, 1, 0),
                intArrayOf(1, 1, 1),
                intArrayOf(1, 0, 1)
            )
            Direction.DOWN -> arrayOf(
                intArrayOf(1, 0, 1),
                intArrayOf(1, 1, 1),
                intArrayOf(0, 1, 0)
            )
            Direction.LEFT -> arrayOf(
                intArrayOf(0, 1, 1),
                intArrayOf(1, 1, 0),
                intArrayOf(0, 1, 1)
            )
            Direction.RIGHT -> arrayOf(
                intArrayOf(1, 1, 0),
                intArrayOf(0, 1, 1),
                intArrayOf(1, 1, 0)
            )
        }

        for (i in 0..2) {
            for (j in 0..2) {
                if (shape[i][j] == 1) {
                    val tr = r + i
                    val tc = c + j
                    if (tr in 0 until rows && tc in 0 until cols) {
                        g[tr][tc] = 1
                    }
                }
            }
        }
    }

    override fun handleInput(input: Input) {
        if (isGameOver) return
        when (input) {
            Input.UP -> {
                playerDir = Direction.UP
                if (playerR > 0) playerR--
            }
            Input.DOWN -> {
                playerDir = Direction.DOWN
                if (playerR < rows - 3) playerR++
            }
            Input.LEFT -> {
                playerDir = Direction.LEFT
                if (playerC > 0) playerC--
            }
            Input.RIGHT -> {
                playerDir = Direction.RIGHT
                if (playerC < cols - 3) playerC++
            }
            Input.ROTATE -> firePlayerBullet()
            Input.START -> isPaused = !isPaused
        }
        updateGrid()
    }

    private fun firePlayerBullet() {
        val (dr, dc, startR, startC) = when (playerDir) {
            Direction.UP -> Tuple4(-1, 0, playerR - 1, playerC + 1)
            Direction.DOWN -> Tuple4(1, 0, playerR + 3, playerC + 1)
            Direction.LEFT -> Tuple4(0, -1, playerR + 1, playerC - 1)
            Direction.RIGHT -> Tuple4(0, 1, playerR + 1, playerC + 3)
        }
        if (startR in 0 until rows && startC in 0 until cols) {
            bullets.add(Bullet(startR, startC, dr, dc, isPlayer = true))
        }
    }

    private data class Tuple4(val dr: Int, val dc: Int, val r: Int, val c: Int)
}
