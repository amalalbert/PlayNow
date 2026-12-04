package com.aac.playnow

import android.app.Application
import com.aac.playnow.di.AppContainer
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PlayNowApplication : Application() {

    companion object{
        const val KEY = "Movie_VM"
    }

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = AppContainer()
    }
}