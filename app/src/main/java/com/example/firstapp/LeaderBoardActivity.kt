package com.example.firstapp

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.firstapp.interfaces.Callback_HighScoreClicked
import com.example.firstapp.frags.HighScoreFragment
import com.example.firstapp.frags.MapFragment
import com.example.firstapp.utilities.Constants
import com.google.android.material.button.MaterialButton

class LeaderBoardActivity : AppCompatActivity() {

    private lateinit var highScoreFragment: HighScoreFragment
    private lateinit var mapFragment: MapFragment
    private lateinit var leadBoard_BTN_menu: MaterialButton
//    private lateinit var leadBoard_BTN_again: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        setContentView(R.layout.activity_leader_board)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        initViews()
        initFragments(savedInstanceState)
    }

    private fun findViews() {
        leadBoard_BTN_menu = findViewById(R.id.leadBoard_BTN_menu)
//        leadBoard_BTN_again = findViewById(R.id.leadBoard_BTN_again)
    }

    private fun initViews() {
        leadBoard_BTN_menu.setOnClickListener {
            val intent = Intent(this, Settings::class.java)
            startActivity(intent)
            finish()
        }
//        leadBoard_BTN_again.setOnClickListener {
//            val intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
//            finish()
//        }
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.leadBoard_FRAME_list, HighScoreFragment(), Constants.FragmentTags.TAG_HIGH_SCORE)
                .add(R.id.leadBoard_FRAME_map, MapFragment(), Constants.FragmentTags.TAG_MAP)
                .commitNow()
        }

        highScoreFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_HIGH_SCORE) as HighScoreFragment
        mapFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_MAP) as MapFragment

        highScoreFragment.callbackHighscoreclicked = object : Callback_HighScoreClicked {
            override fun highScoreItemClicked(lat: Double?, lon: Double?) {
                if (lat != null && lon != null)
                    mapFragment.zoom(lat,lon)
            }
        }

    }
}