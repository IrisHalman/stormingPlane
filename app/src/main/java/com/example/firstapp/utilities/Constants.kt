package com.example.firstapp.utilities

class Constants {
    object GameLogic{
        const val SCORE_DEFAULT: Int = 10
        const val SCORE_PENALTY: Int = -50
        const val SCORE_COIN: Int = 20
    }

    object Timer {
        const val DELAY: Long = 1_000L
        const val COUNT_DOWN_DURATION: Long = 60_000L
        const val END_TIME: String = "END_TIME"
    }

    object BundleKeys{
        const val STATUS: String = "STATUS"
        const val FINAL_SCORE: String = "FINAL_SCORE"
    }

    object FragmentTags{
        const val TAG_HIGH_SCORE = "HIGH_SCORE_FRAGMENT"
        const val TAG_MAP = "MAP_FRAGMENT"
    }

    object SavedInstanceKeys{
        const val KEY_LAT = "KEY_LAT"
        const val KEY_LON = "KEY_LON"
    }

    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
        const val LOCATION_STATUS: String = "Location Status"
        const val TILTING: String = "Tilting"
    }

    object DataStore{
        const val FILE_NAME: String = "FILE_NAME"
        const val TOP_SIZE: Int = 5
        const val TOP_KEY: String = "TOP_KEY"
    }
}