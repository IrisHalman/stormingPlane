package com.example.firstapp.logic

import com.example.firstapp.utilities.Constants

class GameManager(private val lifeCount: Int = 3) {

    var player: Int = 1
        private set

    var score: Int = 0
        private set

    var in_clouds: Int = 0
        private set

    val in_lane: Int = 6

    val lanes: Int = 3

    val isGameEnded: Boolean
        get() = in_clouds == lifeCount

    fun updatePlayer(left: Boolean) {
        if (left) {
            if (player != 0) player--
        } else {
            if (player != 2) player++
        }
    }

    fun hit(hit: Boolean) {
        if (hit) {
            in_clouds++
            score += Constants.GameLogic.SCORE_PANELTY
        } else score += Constants.GameLogic.SCORE_DEFAULT
    }

    fun restart() {
        score = 0
        in_clouds = 0
    }
}