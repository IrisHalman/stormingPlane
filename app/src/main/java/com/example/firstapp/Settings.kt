package com.example.firstapp

import android.Manifest
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.utilities.Constants
import com.example.firstapp.utilities.DataStoreManager
import com.example.firstapp.utilities.hasLocationPermission
import com.example.firstapp.utilities.LocationProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.launch

class Settings : AppCompatActivity() {

    private lateinit var sett_LBL_game : MaterialTextView
    private lateinit var sett_LBL_movement : MaterialTextView
    private lateinit var sett_IMG_cloud : AppCompatImageView
    private lateinit var sett_IMG_plane : AppCompatImageView
    private lateinit var sett_BTN_buttons : MaterialButton
    private lateinit var sett_BTN_censors : MaterialButton
    private lateinit var sett_BTN_high_score : MaterialButton
    private lateinit var sett_LBL_score : MaterialTextView
    private var pendingStartButtons: Boolean? = null
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                Log.d(Constants.Logging.LOCATION_STATUS, "precise location granted")
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                Log.d(Constants.Logging.LOCATION_STATUS, "approximate location only")
            }
            else -> {
                Log.d(Constants.Logging.LOCATION_STATUS, "no location: scores will be saved without it")
            }
        }
        val buttons = pendingStartButtons ?: return@registerForActivityResult
        pendingStartButtons = null
        launchGame(buttons)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        findViews()
        initViews()
    }

    private fun findViews() {
        sett_LBL_game = findViewById(R.id.sett_LBL_game)
        sett_LBL_movement = findViewById(R.id.sett_LBL_movement)
        sett_IMG_cloud = findViewById(R.id.sett_IMG_cloud)
        sett_IMG_plane = findViewById(R.id.sett_IMG_plane)
        sett_BTN_buttons = findViewById(R.id.sett_BTN_buttons)
        sett_BTN_censors = findViewById(R.id.sett_BTN_sensors)
        sett_BTN_high_score = findViewById(R.id.sett_BTN_high_score)
        sett_LBL_score = findViewById(R.id.sett_LBL_score)
    }

    private fun initViews() {
        val bundle : Bundle? = intent.extras

        val message = bundle?.getString(Constants.BundleKeys.STATUS)
            ?:getString(R.string.game_name)

        val score = bundle?.getInt(Constants.BundleKeys.FINAL_SCORE)?:-1

        if (score != -1) {
            sett_LBL_score.text = getString(R.string.score_status, message, score)
            sett_LBL_score.visibility = View.VISIBLE
            checkLeaderBoard(score)
        } else sett_LBL_score.visibility = View.INVISIBLE

        sett_BTN_buttons.setOnClickListener { onStartClicked(true) }
        sett_BTN_censors.setOnClickListener { onStartClicked(false) }
        sett_BTN_high_score.setOnClickListener {
            val intent = Intent(this, LeaderBoardActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun onStartClicked(buttons: Boolean) {
        if (hasLocationPermission()) {
            launchGame(buttons)
        } else {
            pendingStartButtons = buttons
            locationPermissionRequest.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    private fun launchGame(buttons: Boolean) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("buttons", buttons)
        startActivity(intent)
        finish()
    }

    private val locationProvider by lazy { LocationProvider(this) }

    private fun checkLeaderBoard(score: Int) {
        val manager = DataStoreManager.getInstance()
        lifecycleScope.launch {
            val place = manager.checkScore(Constants.DataStore.TOP_KEY, score)
            if (place > -1) {
                locationProvider.getLocation { location ->
                    val lat = location?.latitude
                    val lon = location?.longitude
                    lifecycleScope.launch {
                        manager.updateTop(
                            Constants.DataStore.TOP_KEY, place, score, lat, lon
                        )
                    }
                }
            }
        }
    }
}