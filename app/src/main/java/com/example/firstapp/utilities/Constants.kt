package com.example.firstapp.utilities

class Constants {
    object GameLogic{
        const val SCORE_DEFAULT: Int = 10
        const val SCORE_PANELTY: Int = -50
    }

    object Timer {
        const val DELAY: Long = 1_000L
        const val COUNT_DOWN_DURATION: Long = 100_000_000L
        const val END_TIME: String = "END_TIME"
    }

    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
    }

}