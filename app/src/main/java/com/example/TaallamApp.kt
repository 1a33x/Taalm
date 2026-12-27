package com.example

import android.app.Application
import com.example.audio.QuranAudioPlayer
import com.example.audio.SpeechAndSoundHelper
import com.example.data.local.PreferencesManager
import com.example.data.local.TaallamDatabase
import com.example.data.remote.QuranApiService
import com.example.data.repository.QuranRepository
import com.example.notifications.ReminderScheduler

class AppContainer(app: Application) {
    val database: TaallamDatabase = TaallamDatabase.getInstance(app)
    val preferences: PreferencesManager = PreferencesManager(app)
    private val okHttpClient = QuranApiService.createClient()
    val apiService: QuranApiService = QuranApiService.create(okHttpClient)
    val quranRepository: QuranRepository = QuranRepository(
        context = app,
        dao = database.dao(),
        api = apiService,
        okHttpClient = okHttpClient
    )
    val audioPlayer: QuranAudioPlayer = QuranAudioPlayer(quranRepository)
    val speechAndSound: SpeechAndSoundHelper = SpeechAndSoundHelper(app, okHttpClient)
}

class TaallamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderScheduler.createNotificationChannel(this)
    }

    override fun onTerminate() {
        container.audioPlayer.stop()
        container.speechAndSound.release()
        super.onTerminate()
    }
}
