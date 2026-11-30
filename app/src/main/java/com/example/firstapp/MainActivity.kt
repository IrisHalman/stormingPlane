package com.example.firstapp

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.CountDownTimer
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.firstapp.utilities.SignalManager
import com.google.android.material.textview.MaterialTextView
import com.example.firstapp.logic.GameManager
import com.example.firstapp.utilities.Constants
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var main_LBL_score: MaterialTextView

    private lateinit var main_FAB_left: FloatingActionButton

    private lateinit var main_FAB_right: FloatingActionButton

    private lateinit var main_IMG_planes: Array<AppCompatImageView>

    private lateinit var main_IMG_clouds: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    private var countDownTimer: CountDownTimer? = null

    private var endTime: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        savedInstanceState?.let {
            endTime = it.getLong(Constants.Timer.END_TIME)
        }
        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        SignalManager.init(this)
        initViews()

    }
    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStart")
        startTimer()
    }

    override fun onResume() {
        super.onResume()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStop")
        cancelCountDown()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onDestroy")
    }

    private fun findViews() {
        main_LBL_score = findViewById(R.id.main_LBL_score)
        main_FAB_left = findViewById(R.id.main_BTN_left)
        main_FAB_right = findViewById(R.id.main_BTN_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_planes = arrayOf(
            findViewById(R.id.main_IMG_planeL),
            findViewById(R.id.main_IMG_planeC),
            findViewById(R.id.main_IMG_planeR)
        )
        main_IMG_clouds = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_cloud0),
                findViewById(R.id.main_IMG_cloud10),
                findViewById(R.id.main_IMG_cloud20)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud1),
                findViewById(R.id.main_IMG_cloud11),
                findViewById(R.id.main_IMG_cloud21)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud2),
                findViewById(R.id.main_IMG_cloud12),
                findViewById(R.id.main_IMG_cloud22)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud3),
                findViewById(R.id.main_IMG_cloud13),
                findViewById(R.id.main_IMG_cloud23)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud4),
                findViewById(R.id.main_IMG_cloud14),
                findViewById(R.id.main_IMG_cloud24)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud5),
                findViewById(R.id.main_IMG_cloud15),
                findViewById(R.id.main_IMG_cloud25))
        )
    }

    private fun initViews() {
        main_FAB_left.setOnClickListener { gameManager.updatePlayer(true) }
        main_FAB_right.setOnClickListener { gameManager.updatePlayer(false) }
        refreshUI()
    }

    fun refreshUI() {
        if (gameManager.isGameEnded) {// Lose:
            Log.d(Constants.Logging.GAME_STATUS, "Game Over ${gameManager.score}")
            gameManager.restart()
        } else {// Ongoing:
            // clouds:
            // clear last row
            for (i in 0 until gameManager.lanes)
                main_IMG_clouds[gameManager.in_lane - 1][i].isVisible = false
            // move down
            var lastRow = false
            for (i in gameManager.in_lane - 1 downTo 1)
                for (j in 0 until gameManager.lanes) {
                    if (main_IMG_clouds[i - 1][j].isVisible) {
                        main_IMG_clouds[i - 1][j].visibility = View.INVISIBLE
                        main_IMG_clouds[i][j].isVisible = true
                        if (i == gameManager.in_lane - 1) lastRow = true
                    }
                }
            //random new (or not) cloud
            val new_cloud = (0..gameManager.lanes).random()
            if (new_cloud != gameManager.lanes) main_IMG_clouds[0][new_cloud].isVisible = true
            // plane:
            for (i in 0 until gameManager.lanes) {
                main_IMG_planes[i].isVisible = i == gameManager.player
            }
            // hearts:
            val heartsLeft = main_IMG_hearts.size - gameManager.in_clouds
            main_IMG_hearts.forEachIndexed { index, heart ->
                heart.visibility = if (index < heartsLeft)
                    View.VISIBLE
                else
                    View.INVISIBLE
            }
            // hit
            if (lastRow) hit()
            // score:
            main_LBL_score.text = gameManager.score.toString()
        }
    }

    fun hit() {
        var hit = false
        if (main_IMG_clouds[gameManager.in_lane - 1][gameManager.player].isVisible) {
            SignalManager.getInstance().toast(
                "Don't Go Into a Storm!", SignalManager.ToastLength.SHORT
            )
            SignalManager.getInstance().vibrate()
            hit = true
            startTimer()
        }
        gameManager.hit(hit)
    }

    private fun startTimer() {
            endTime = SystemClock.elapsedRealtime() + Constants.Timer.COUNT_DOWN_DURATION
            startCountDown()
    }

    private fun startCountDown() {
        cancelCountDown()
        val remaining = endTime - SystemClock.elapsedRealtime()
        if (remaining <= 0) {
            onCountDownFinished()
            return
        }
        countDownTimer = object : CountDownTimer(remaining, Constants.Timer.DELAY) {
            override fun onFinish() {
                onCountDownFinished()
            }

            override fun onTick(millisUntilFinished: Long) {
                Log.d("Timer CountDown:", "$millisUntilFinished")
                refreshUI()
            }
        }.start()
    }

    private fun cancelCountDown() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private fun onCountDownFinished() {
        countDownTimer = null
    }
}