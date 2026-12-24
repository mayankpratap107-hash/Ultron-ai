package com.example

import android.app.Application
import com.example.ai.AiRepository
import com.example.ai.PlaceholderAiRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.SecureKeyVault
import com.example.data.local.UltronDatabase
import com.example.data.repository.UltronRepository
import com.example.engine.DeviceControlManager
import com.example.engine.NetworkMonitor
import com.example.engine.UltronTtsEngine

class UltronApp : Application() {

    lateinit var database: UltronDatabase
        private set
    lateinit var repository: UltronRepository
        private set
    lateinit var preferences: PreferencesManager
        private set
    lateinit var keyVault: SecureKeyVault
        private set
    lateinit var networkMonitor: NetworkMonitor
        private set
    lateinit var deviceControl: DeviceControlManager
        private set
    lateinit var ttsEngine: UltronTtsEngine
        private set
    lateinit var aiRepository: AiRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = UltronDatabase.getInstance(this)
        repository = UltronRepository(database.ultronDao())
        preferences = PreferencesManager(this)
        keyVault = SecureKeyVault(this)
        networkMonitor = NetworkMonitor(this)
        deviceControl = DeviceControlManager(this)
        ttsEngine = UltronTtsEngine(this)
        aiRepository = PlaceholderAiRepository()
    }

    override fun onTerminate() {
        ttsEngine.shutdown()
        super.onTerminate()
    }
}
