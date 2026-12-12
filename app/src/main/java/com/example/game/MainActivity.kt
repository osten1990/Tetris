package com.example.game

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity(), BaseEngine.GameListener {

    private lateinit var brickGridView: BrickGridView
    private lateinit var scoreText: TextView
    private lateinit var hiScoreText: TextView
    private lateinit var levelText: TextView
    private lateinit var speedText: TextView
    private lateinit var gameLetterText: TextView
    private lateinit var nextPieceView: BrickGridView
    private lateinit var nextPieceLabel: TextView

    private var engine: BaseEngine? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var soundManager: SoundManager
    private lateinit var vibrationManager: VibrationManager
    
    private var currentGameType = "A"
    private var hiScore = 0
    private var isGameRunning = false
    private var isAnimatingGameOver = false

    private var selectedSpeed = 1
    private var selectedLevel = 1

    private val gameLoop = object : Runnable {
        override fun run() {
            if (!isGameRunning || isAnimatingGameOver) return
            engine?.tick()
            handler.postDelayed(this, getTickDelay())
        }
    }

    private var repeatHandler = Handler(Looper.getMainLooper())
    private var repeatRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val isDarkMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        window.statusBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !isDarkMode

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        brickGridView = findViewById(R.id.brickGridView)
        scoreText = findViewById(R.id.scoreText)
        hiScoreText = findViewById(R.id.hiScoreText)
        levelText = findViewById(R.id.levelText)
        speedText = findViewById(R.id.speedText)
        gameLetterText = findViewById(R.id.gameLetter)
        nextPieceView = findViewById(R.id.nextPieceView)
        nextPieceLabel = findViewById(R.id.nextPieceLabel)
        
        nextPieceView.setGridSize(4, 4)

        soundManager = SoundManager()
        val prefs = getSharedPreferences("brick_game", MODE_PRIVATE)
        soundManager.isEnabled = prefs.getBoolean("sound_enabled", true)
        
        vibrationManager = VibrationManager(this)
        vibrationManager.isEnabled = prefs.getBoolean("vibration_enabled", true)
        vibrationManager.intensity = prefs.getInt("vibration_intensity", 50)
        
        currentGameType = intent.getStringExtra("GAME_TYPE") ?: "A"
        gameLetterText.text = currentGameType
        loadHiScore(currentGameType)

        setupButtons()
        
        // Auto-start game immediately when launched from menu
        startGameByType(currentGameType)
    }

    private fun showStandbyUI() {
        scoreText.text = "000000"
        levelText.text = String.format("%02d", selectedLevel)
        speedText.text = String.format("%02d", selectedSpeed)
        brickGridView.updateGrid(Array(20) { IntArray(10) { 0 } })
        nextPieceLabel.visibility = View.INVISIBLE
        nextPieceView.visibility = View.INVISIBLE
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnExitToMenu).setOnClickListener {
            stopGame()
            finish()
        }
        
        setupRepeatButton(R.id.btnLeft, BaseEngine.Input.LEFT) { soundManager.playMove() }
        setupRepeatButton(R.id.btnRight, BaseEngine.Input.RIGHT) { soundManager.playMove() }
        setupRepeatButton(R.id.btnUp, BaseEngine.Input.UP) { soundManager.playUp() }
        setupRepeatButton(R.id.btnDown, BaseEngine.Input.DOWN) { soundManager.playDown() }

        findViewById<Button>(R.id.btnRotate).setOnClickListener {
            if (isAnimatingGameOver) return@setOnClickListener
            vibrationManager.vibrate()
            if (isGameRunning && engine != null && engine?.isPaused == false) {
                engine?.handleInput(BaseEngine.Input.ROTATE)
                soundManager.playRotate()
            }
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener { 
            if (isAnimatingGameOver) return@setOnClickListener
            vibrationManager.vibrate()
            if (isGameRunning && engine != null && engine?.isPaused == true) {
                // START unpauses/resumes the paused game from where it was paused
                engine?.isPaused = false
            } else if (!isGameRunning || engine == null) {
                // START starts a new game if game is stopped
                startGameByType(currentGameType)
            }
        }
        findViewById<Button>(R.id.btnPause).setOnClickListener {
            if (isAnimatingGameOver) return@setOnClickListener
            vibrationManager.vibrate()
            if (isGameRunning && engine != null) {
                // PAUSE strictly ONLY sets isPaused = true (never unpauses)
                engine?.isPaused = true
            }
        }
        findViewById<Button>(R.id.btnReset).setOnClickListener { 
            if (isAnimatingGameOver) return@setOnClickListener
            vibrationManager.vibrate()
            stopGame()
            showStandbyUI()
        }
        findViewById<Button>(R.id.btnSound).setOnClickListener { 
            vibrationManager.vibrate()
            soundManager.isEnabled = !soundManager.isEnabled
            getSharedPreferences("brick_game", MODE_PRIVATE).edit()
                .putBoolean("sound_enabled", soundManager.isEnabled).apply()
        }
    }

    private fun setupRepeatButton(buttonId: Int, input: BaseEngine.Input, playSoundAction: () -> Unit) {
        val button = findViewById<Button>(buttonId)
        button.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (isAnimatingGameOver) return@setOnTouchListener false
                    v.isPressed = true
                    vibrationManager.vibrate()

                    if (!isGameRunning || engine == null) {
                        // Pre-game standby mode: adjust speed & level
                        when (input) {
                            BaseEngine.Input.UP -> {
                                selectedSpeed = (selectedSpeed % 10) + 1
                                speedText.text = String.format("%02d", selectedSpeed)
                                playSoundAction()
                            }
                            BaseEngine.Input.DOWN -> {
                                selectedSpeed = if (selectedSpeed > 1) selectedSpeed - 1 else 10
                                speedText.text = String.format("%02d", selectedSpeed)
                                playSoundAction()
                            }
                            BaseEngine.Input.RIGHT -> {
                                selectedLevel = (selectedLevel % 10) + 1
                                levelText.text = String.format("%02d", selectedLevel)
                                playSoundAction()
                            }
                            BaseEngine.Input.LEFT -> {
                                selectedLevel = if (selectedLevel > 1) selectedLevel - 1 else 10
                                levelText.text = String.format("%02d", selectedLevel)
                                playSoundAction()
                            }
                            else -> {}
                        }
                    } else if (engine?.isPaused == false) {
                        // Active gameplay input (only when not paused)
                        if (input == BaseEngine.Input.UP && engine is RacingEngine) {
                            engine?.isTurbo = true
                        }
                        engine?.handleInput(input)
                        playSoundAction()
                        
                        repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
                        repeatRunnable = object : Runnable {
                            override fun run() {
                                if (isGameRunning && engine?.isPaused == false) {
                                    engine?.handleInput(input)
                                    repeatHandler.postDelayed(this, 80)
                                }
                            }
                        }
                        repeatHandler.postDelayed(repeatRunnable!!, 200)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    if (input == BaseEngine.Input.UP && engine is RacingEngine) {
                        engine?.isTurbo = false
                    }
                    repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
                    repeatRunnable = null
                    true
                }
                else -> false
            }
        }
    }

    private fun startGameByType(type: String) {
        stopGame()
        nextPieceLabel.visibility = View.INVISIBLE
        nextPieceView.visibility = View.INVISIBLE
        
        engine = when (type) {
            "A" -> TetrisEngine(this)
            "B" -> SnakeEngine(this)
            "C" -> RacingEngine(this)
            "D" -> TanksEngine(this)
            "E" -> TennisEngine(this)
            "F" -> BrickBreakerEngine(this)
            "G" -> SpaceWarEngine(this)
            "H" -> FroggerEngine(this)
            "I" -> InverseTetrisEngine(this)
            else -> TetrisEngine(this)
        }
        
        engine?.let { eng ->
            eng.initialSpeed = selectedSpeed
            eng.initialLevel = selectedLevel
            eng.speed = selectedSpeed
            eng.level = selectedLevel
        }

        gameLetterText.text = type
        isGameRunning = true
        isAnimatingGameOver = false
        handler.removeCallbacks(gameLoop)
        handler.post(gameLoop)
    }

    private fun stopGame() {
        isGameRunning = false
        isAnimatingGameOver = false
        repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
        repeatRunnable = null
        handler.removeCallbacks(gameLoop)
        engine = null
    }

    private fun getTickDelay(): Long {
        val baseDelay = engine?.getBaseTickDelay() ?: 500L
        val speed = engine?.speed ?: 1
        val delay = (baseDelay - ((speed - 1) * 45)).toLong().coerceAtLeast(80L)
        return if (engine?.isTurbo == true) delay / 2 else delay
    }

    override fun onGridUpdate(grid: Array<IntArray>) {
        if (!isAnimatingGameOver) {
            brickGridView.updateGrid(grid)
        }
    }

    override fun onScoreUpdate(score: Int, hiScore: Int, level: Int, speed: Int) {
        scoreText.text = String.format("%06d", score)
        levelText.text = String.format("%02d", level)
        speedText.text = String.format("%02d", speed)
        
        if (score > this.hiScore) {
            this.hiScore = score
            saveHiScore(currentGameType)
            hiScoreText.text = String.format("%06d", this.hiScore)
        }
    }

    override fun onGameOver() {
        isAnimatingGameOver = true
        soundManager.playGameOver()
        playFillSweepAnimation {
            startGameByType(currentGameType)
        }
    }

    private fun playFillSweepAnimation(onComplete: () -> Unit) {
        val rows = 20
        val cols = 10
        val sweepGrid = Array(rows) { IntArray(cols) { 0 } }
        var fillRow = 0
        var clearRow = 0

        val sweepRunnable = object : Runnable {
            override fun run() {
                if (fillRow < rows) {
                    for (c in 0 until cols) sweepGrid[fillRow][c] = 1
                    brickGridView.updateGrid(sweepGrid)
                    fillRow++
                    handler.postDelayed(this, 25)
                } else if (clearRow < rows) {
                    for (c in 0 until cols) sweepGrid[clearRow][c] = 0
                    brickGridView.updateGrid(sweepGrid)
                    clearRow++
                    handler.postDelayed(this, 25)
                } else {
                    onComplete()
                }
            }
        }
        handler.post(sweepRunnable)
    }

    override fun onNextPieceUpdate(nextPiece: Array<IntArray>?) {
        if (nextPiece != null) {
            nextPieceLabel.visibility = View.VISIBLE
            nextPieceView.visibility = View.VISIBLE
            
            val previewGrid = Array(4) { IntArray(4) { 0 } }
            val pr = nextPiece.size
            val pc = nextPiece[0].size
            val offsetR = (4 - pr) / 2
            val offsetC = (4 - pc) / 2
            
            for (r in 0 until pr) {
                for (c in 0 until pc) {
                    if (nextPiece[r][c] == 1) {
                        previewGrid[r + offsetR][c + offsetC] = 1
                    }
                }
            }
            nextPieceView.updateGrid(previewGrid)
        } else {
            nextPieceLabel.visibility = View.INVISIBLE
            nextPieceView.visibility = View.INVISIBLE
        }
    }

    private fun loadHiScore(type: String) {
        val prefs = getSharedPreferences("brick_game", MODE_PRIVATE)
        hiScore = prefs.getInt("hi_score_$type", 0)
        hiScoreText.text = String.format("%06d", hiScore)
    }

    private fun saveHiScore(type: String) {
        val prefs = getSharedPreferences("brick_game", MODE_PRIVATE)
        prefs.edit().putInt("hi_score_$type", hiScore).apply()
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("brick_game", MODE_PRIVATE)
        vibrationManager.isEnabled = prefs.getBoolean("vibration_enabled", true)
        vibrationManager.intensity = prefs.getInt("vibration_intensity", 50)
        soundManager.isEnabled = prefs.getBoolean("sound_enabled", true)
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
        stopGame()
    }
}
