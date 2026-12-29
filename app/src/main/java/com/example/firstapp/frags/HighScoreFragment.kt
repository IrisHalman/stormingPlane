package com.example.firstapp.frags

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.example.firstapp.R
import com.example.firstapp.interfaces.Callback_HighScoreClicked
import com.example.firstapp.utilities.Constants
import com.example.firstapp.utilities.DataStoreManager
import com.example.firstapp.utilities.ScoreEntry
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HighScoreFragment : Fragment() {

    private lateinit var highScore_LBL_top1 : MaterialTextView
    private lateinit var highScore_BTN_top1 : MaterialButton
    private lateinit var highScore_LBL_top2 : MaterialTextView
    private lateinit var highScore_BTN_top2 : MaterialButton
    private lateinit var highScore_LBL_top3 : MaterialTextView
    private lateinit var highScore_BTN_top3 : MaterialButton
    private lateinit var highScore_LBL_top4 : MaterialTextView
    private lateinit var highScore_BTN_top4 : MaterialButton
    private lateinit var highScore_LBL_top5 : MaterialTextView
    private lateinit var highScore_BTN_top5 : MaterialButton
    private var topScores: List<ScoreEntry> = emptyList()
    var callbackHighscoreclicked: Callback_HighScoreClicked? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        val v: View = inflater.inflate(R.layout.fragment_high_score, container, false)

        findViews(v)
        initViews()

        return v
    }

    private fun findViews(view: View) {
        highScore_LBL_top1 = view.findViewById(R.id.highScore_LBL_top1)
        highScore_BTN_top1 = view.findViewById(R.id.highScore_BTN_top1)
        highScore_LBL_top2 = view.findViewById(R.id.highScore_LBL_top2)
        highScore_BTN_top2 = view.findViewById(R.id.highScore_BTN_top2)
        highScore_LBL_top3 = view.findViewById(R.id.highScore_LBL_top3)
        highScore_BTN_top3 = view.findViewById(R.id.highScore_BTN_top3)
        highScore_LBL_top4 = view.findViewById(R.id.highScore_LBL_top4)
        highScore_BTN_top4 = view.findViewById(R.id.highScore_BTN_top4)
        highScore_LBL_top5 = view.findViewById(R.id.highScore_LBL_top5)
        highScore_BTN_top5 = view.findViewById(R.id.highScore_BTN_top5)
    }

    private fun initViews() {
        val manager = DataStoreManager.getInstance()
        lifecycleScope.launch {
            manager.getArray(Constants.DataStore.TOP_KEY).collect {
                scores -> topScores = scores
                getTop5()
            }
        }
        highScore_BTN_top1.setOnClickListener { getLocation(0) }
        highScore_BTN_top2.setOnClickListener { getLocation(1) }
        highScore_BTN_top3.setOnClickListener { getLocation(2) }
        highScore_BTN_top4.setOnClickListener { getLocation(3) }
        highScore_BTN_top5.setOnClickListener { getLocation(4) }
    }

    fun getTop5() {
        if (topScores.isEmpty()) return
        highScore_LBL_top1.text = topScores[0].score.toString()
        highScore_LBL_top2.text = topScores[1].score.toString()
        highScore_LBL_top3.text = topScores[2].score.toString()
        highScore_LBL_top4.text = topScores[3].score.toString()
        highScore_LBL_top5.text = topScores[4].score.toString()
        highScore_BTN_top1.isEnabled = true
        highScore_BTN_top2.isEnabled = true
        highScore_BTN_top3.isEnabled = true
        highScore_BTN_top4.isEnabled = true
        highScore_BTN_top5.isEnabled = true
    }

    fun getLocation(index: Int) {
        callbackHighscoreclicked?.highScoreItemClicked(
            topScores[index].lat,topScores[index].lon)
    }
}