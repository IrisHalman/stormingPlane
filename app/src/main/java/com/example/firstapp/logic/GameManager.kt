package com.example.firstapp.logic

import com.example.firstapp.utilities.Constants

class GameManager(private val lifeCount: Int = 3) {

    var player: Int = 2
        private set

    var score: Int = 0
        private set

    var in_clouds: Int = 0
        private set

    val in_lane: Int = 9

    val lanes: Int = 5

    var buttons: Boolean = true

    val isGameEnded: Boolean
        get() = in_clouds == lifeCount

    fun updatePlayer(left: Boolean) {
        if (left) {
            if (player != 0) player--
        } else {
            if (player != 4) player++
        }
    }

    fun hit(hit: Int) {
        if (hit > 0) { // cloud
            in_clouds++
            score += Constants.GameLogic.SCORE_PENALTY
        } else if (hit < 0) // coin
            score += Constants.GameLogic.SCORE_COIN
        else
            score += Constants.GameLogic.SCORE_DEFAULT
    }

//    fun restart() {
//        score = 0
//        in_clouds = 0
//    }
}