package com.example.firstapp

import android.content.Intent
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.SystemClock
import android.util.Log
import android.view.View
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

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var gameManager: GameManager

    private lateinit var main_LBL_score: MaterialTextView

    private lateinit var main_FAB_left: FloatingActionButton

    private lateinit var main_FAB_right: FloatingActionButton

    private lateinit var main_IMG_planes: Array<AppCompatImageView>

    private lateinit var main_IMG_clouds: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_stars: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    private lateinit var main_LBL_kms: MaterialTextView
    private var countDownTimer: CountDownTimer? = null
    private var endTime: Long = 0L
    private var isGameEnded: Boolean = false
    private var buttons: Boolean = false
    private var sensorManager: SensorManager? = null
    private var gravitySensor: Sensor? = null
    private var lastTiltTriggerMs = 0L
    private val tiltCooldownMs = 300L
    private val tiltThreshold = 3.0f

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
        initViews()

    }
    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStart")
        startTimer()
    }

    override fun onResume() {
        super.onResume()
        if (!buttons)
            gravitySensor?.let { sensor ->
                sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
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
        main_LBL_kms = findViewById(R.id.main_LBL_kms)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_planes = arrayOf(
            findViewById(R.id.main_IMG_planeL),
            findViewById(R.id.main_IMG_planeCL),
            findViewById(R.id.main_IMG_planeC),
            findViewById(R.id.main_IMG_planeCR),
            findViewById(R.id.main_IMG_planeR)
        )
        main_IMG_clouds = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_cloud0),
                findViewById(R.id.main_IMG_cloud10),
                findViewById(R.id.main_IMG_cloud20),
                findViewById(R.id.main_IMG_cloud30),
                findViewById(R.id.main_IMG_cloud40)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud1),
                findViewById(R.id.main_IMG_cloud11),
                findViewById(R.id.main_IMG_cloud21),
                findViewById(R.id.main_IMG_cloud31),
                findViewById(R.id.main_IMG_cloud41)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud2),
                findViewById(R.id.main_IMG_cloud12),
                findViewById(R.id.main_IMG_cloud22),
                findViewById(R.id.main_IMG_cloud32),
                findViewById(R.id.main_IMG_cloud42)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud3),
                findViewById(R.id.main_IMG_cloud13),
                findViewById(R.id.main_IMG_cloud23),
                findViewById(R.id.main_IMG_cloud33),
                findViewById(R.id.main_IMG_cloud43)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud4),
                findViewById(R.id.main_IMG_cloud14),
                findViewById(R.id.main_IMG_cloud24),
                findViewById(R.id.main_IMG_cloud34),
                findViewById(R.id.main_IMG_cloud44)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud5),
                findViewById(R.id.main_IMG_cloud15),
                findViewById(R.id.main_IMG_cloud25),
                findViewById(R.id.main_IMG_cloud35),
                findViewById(R.id.main_IMG_cloud45)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud6),
                findViewById(R.id.main_IMG_cloud16),
                findViewById(R.id.main_IMG_cloud26),
                findViewById(R.id.main_IMG_cloud36),
                findViewById(R.id.main_IMG_cloud46)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud7),
                findViewById(R.id.main_IMG_cloud17),
                findViewById(R.id.main_IMG_cloud27),
                findViewById(R.id.main_IMG_cloud37),
                findViewById(R.id.main_IMG_cloud47)),
            arrayOf(
                findViewById(R.id.main_IMG_cloud8),
                findViewById(R.id.main_IMG_cloud18),
                findViewById(R.id.main_IMG_cloud28),
                findViewById(R.id.main_IMG_cloud38),
                findViewById(R.id.main_IMG_cloud48))
        )
        main_IMG_stars = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_coin0),
                findViewById(R.id.main_IMG_coin10),
                findViewById(R.id.main_IMG_coin20),
                findViewById(R.id.main_IMG_coin30),
                findViewById(R.id.main_IMG_coin40)),
            arrayOf(
                findViewById(R.id.main_IMG_coin1),
                findViewById(R.id.main_IMG_coin11),
                findViewById(R.id.main_IMG_coin21),
                findViewById(R.id.main_IMG_coin31),
                findViewById(R.id.main_IMG_coin41)),
            arrayOf(
                findViewById(R.id.main_IMG_coin2),
                findViewById(R.id.main_IMG_coin12),
                findViewById(R.id.main_IMG_coin22),
                findViewById(R.id.main_IMG_coin32),
                findViewById(R.id.main_IMG_coin42)),
            arrayOf(
                findViewById(R.id.main_IMG_coin3),
                findViewById(R.id.main_IMG_coin13),
                findViewById(R.id.main_IMG_coin23),
                findViewById(R.id.main_IMG_coin33),
                findViewById(R.id.main_IMG_coin43)),
            arrayOf(
                findViewById(R.id.main_IMG_coin4),
                findViewById(R.id.main_IMG_coin14),
                findViewById(R.id.main_IMG_coin24),
                findViewById(R.id.main_IMG_coin34),
                findViewById(R.id.main_IMG_coin44)),
            arrayOf(
                findViewById(R.id.main_IMG_coin5),
                findViewById(R.id.main_IMG_coin15),
                findViewById(R.id.main_IMG_coin25),
                findViewById(R.id.main_IMG_coin35),
                findViewById(R.id.main_IMG_coin45)),
            arrayOf(
                findViewById(R.id.main_IMG_coin6),
                findViewById(R.id.main_IMG_coin16),
                findViewById(R.id.main_IMG_coin26),
                findViewById(R.id.main_IMG_coin36),
                findViewById(R.id.main_IMG_coin46)),
            arrayOf(
                findViewById(R.id.main_IMG_coin7),
                findViewById(R.id.main_IMG_coin17),
                findViewById(R.id.main_IMG_coin27),
                findViewById(R.id.main_IMG_coin37),
                findViewById(R.id.main_IMG_coin47)),
            arrayOf(
                findViewById(R.id.main_IMG_coin8),
                findViewById(R.id.main_IMG_coin18),
                findViewById(R.id.main_IMG_coin28),
                findViewById(R.id.main_IMG_coin38),
                findViewById(R.id.main_IMG_coin48))
        )
    }

    private fun initViews() {
        buttons = intent.getBooleanExtra("buttons", true)
        if (buttons) {
            main_FAB_left.visibility = View.VISIBLE
            main_FAB_right.visibility = View.VISIBLE
            main_FAB_left.setOnClickListener { gameManager.updatePlayer(true) }
            main_FAB_right.setOnClickListener { gameManager.updatePlayer(false) }
        } else {
            main_FAB_left.visibility = View.INVISIBLE
            main_FAB_right.visibility = View.INVISIBLE
            sensorManager = getSystemService(SENSOR_SERVICE) as? SensorManager
            gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        }
        refreshUI()
    }

    fun refreshUI() {
        if (gameManager.isGameEnded) {// Lose:
            cancelCountDown()
            Log.d(Constants.Logging.GAME_STATUS, "Game Over ${gameManager.score}")
            changeActivity(getString(R.string.game_over), gameManager.score)
        } else if (isGameEnded) {// Win:
            cancelCountDown()
            Log.d(Constants.Logging.GAME_STATUS, "You Won! ${gameManager.score}")
            changeActivity(getString(R.string.you_won), gameManager.score)
        } else {// Ongoing:
            // clouds:
            // clear last row
            for (i in 0 until gameManager.lanes)
                main_IMG_clouds[gameManager.in_lane - 1][i].visibility = View.INVISIBLE
            // move down
            for (i in gameManager.in_lane - 1 downTo 1)
                for (j in 0 until gameManager.lanes)
                    if (main_IMG_clouds[i - 1][j].isVisible) {
                        main_IMG_clouds[i - 1][j].visibility = View.INVISIBLE
                        main_IMG_clouds[i][j].visibility = View.VISIBLE
                    }
            //random new (or not) cloud
            val new_cloud = (0..gameManager.lanes).random()
            if (new_cloud != gameManager.lanes)
                main_IMG_clouds[0][new_cloud].isVisible = true
            // stars:
            // clear last row
            for (i in 0 until gameManager.lanes)
                main_IMG_stars[gameManager.in_lane - 1][i].visibility = View.INVISIBLE
            // move down
            for (i in gameManager.in_lane - 1 downTo 1)
                for (j in 0 until gameManager.lanes)
                    if (main_IMG_stars[i - 1][j].isVisible) {
                        main_IMG_stars[i - 1][j].visibility = View.INVISIBLE
                        main_IMG_stars[i][j].visibility = View.VISIBLE
                    }
            //random new (or not) star
            val new_star = (0..gameManager.lanes * 3).random()
            if (new_star < gameManager.lanes && new_star != new_cloud)
                main_IMG_stars[0][new_star].isVisible = true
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
            // kms++
            val currentKms = main_LBL_kms.text.toString().trim().toIntOrNull() ?: 0
            main_LBL_kms.text = (currentKms + 1).toString()
            // hit
            hit()
            // score:
            main_LBL_score.text = gameManager.score.toString()
        }
    }

    fun hit() {
        var hit = 0
        if (main_IMG_clouds[gameManager.in_lane - 1][gameManager.player].isVisible) {
            SignalManager.getInstance().toast(
                "Don't Go Into a Storm!", SignalManager.ToastLength.SHORT
            )
            SignalManager.getInstance().vibrate()
            hit++
        } else if (main_IMG_stars[gameManager.in_lane - 1][gameManager.player].isVisible)
            hit--
        gameManager.hit(hit)
    }

    private fun changeActivity(status: String, score: Int) {
        val intent = Intent(this, Settings::class.java)
        val bundle = Bundle()
        bundle.putInt(Constants.BundleKeys.FINAL_SCORE, score)
        bundle.putString(Constants.BundleKeys.STATUS, status)

        intent.putExtras(bundle)

        startActivity(intent)
        finish()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (buttons) return

        val x = event.values[0]
        val now = System.currentTimeMillis()
        if (now - lastTiltTriggerMs <= tiltCooldownMs) return

        when {
            x > tiltThreshold -> {
                lastTiltTriggerMs = now
                onDeviceTiltedLeft()
            }
            x < -tiltThreshold -> {
                lastTiltTriggerMs = now
                onDeviceTiltedRight()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun onDeviceTiltedLeft() { gameManager.updatePlayer(true) }

    private fun onDeviceTiltedRight() { gameManager.updatePlayer(false) }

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
//                Log.d("Timer CountDown:", "$millisUntilFinished")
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
        Log.d("isGameEnded:", "true")
        isGameEnded = true
        refreshUI()
    }
}