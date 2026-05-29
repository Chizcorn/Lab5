package com.example.lab5

import android.app.Application
import com.example.lab5.data.AppContainer

class FlightSearchApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
