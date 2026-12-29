package com.example.firstapp

import android.app.Application
import com.example.firstapp.utilities.DataStoreManager
import com.example.firstapp.utilities.SignalManager

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        DataStoreManager.init(this)
        SignalManager.init(this)
    }
}