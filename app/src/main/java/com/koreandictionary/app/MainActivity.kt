package com.koreandictionary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.koreandictionary.app.ads.AdConsentManager
import com.koreandictionary.app.tts.KoreanTtsManager
import com.koreandictionary.app.ui.KoreanDictionaryAppRoot
import com.koreandictionary.app.ui.theme.KoreanDictionaryTheme
import com.koreandictionary.app.ui.viewmodel.DictionaryViewModel
import com.koreandictionary.app.ui.viewmodel.NotepadViewModel
import com.koreandictionary.app.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: KoreanTtsManager
    private lateinit var adConsentManager: AdConsentManager

    private val appContainer by lazy { (application as KoreanDictionaryApp).container }

    private val dictionaryViewModel: DictionaryViewModel by viewModels {
        DictionaryViewModel.factory(
            dictionaryRepository = appContainer.dictionaryRepository,
            favoriteDao = appContainer.appDatabase.favoriteDao(),
            searchHistoryDao = appContainer.appDatabase.searchHistoryDao(),
        )
    }

    private val notepadViewModel: NotepadViewModel by viewModels {
        NotepadViewModel.factory(appContainer.appDatabase.noteDao())
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.factory(appContainer.userPreferencesRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        ttsManager = KoreanTtsManager(this)
        adConsentManager = AdConsentManager(this).also {
            it.gatherConsent(this)
        }

        setContent {
            val preferences by settingsViewModel.preferences.collectAsStateWithLifecycle()
            val isTtsReady by ttsManager.isReady.collectAsStateWithLifecycle()
            val canRequestAds by adConsentManager.canRequestAds.collectAsStateWithLifecycle()
            val isPrivacyOptionsRequired by adConsentManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()

            KoreanDictionaryTheme(
                themeMode = preferences.themeMode,
                dynamicColor = preferences.dynamicColor,
            ) {
                KoreanDictionaryAppRoot(
                    dictionaryViewModel = dictionaryViewModel,
                    notepadViewModel = notepadViewModel,
                    settingsViewModel = settingsViewModel,
                    isTtsReady = isTtsReady,
                    canRequestAds = canRequestAds,
                    isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                    onSpeakKorean = ttsManager::speak,
                    onOpenPrivacyOptions = { adConsentManager.showPrivacyOptionsForm(this) },
                )
            }
        }
    }

    override fun onDestroy() {
        if (::ttsManager.isInitialized) {
            ttsManager.shutdown()
        }
        super.onDestroy()
    }
}
