package com.koreandictionary.app

import android.app.Application
import com.koreandictionary.app.data.AppContainer

class KoreanDictionaryApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
