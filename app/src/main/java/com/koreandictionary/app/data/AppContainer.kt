package com.koreandictionary.app.data

import android.content.Context
import com.koreandictionary.app.data.dictionary.DictionaryRepository
import com.koreandictionary.app.data.local.AppDatabase
import com.koreandictionary.app.data.preferences.UserPreferencesRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val dictionaryRepository: DictionaryRepository by lazy {
        DictionaryRepository(appContext)
    }

    val appDatabase: AppDatabase by lazy {
        AppDatabase.create(appContext)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }
}
