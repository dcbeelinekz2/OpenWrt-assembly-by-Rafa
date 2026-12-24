package com.example

import android.content.Context
import com.example.data.local.SettingsDataStore
import com.example.data.local.WrtForgeDatabase
import com.example.data.remote.OpenWrtNetwork
import com.example.data.repository.OpenWrtRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { WrtForgeDatabase.getInstance(appContext) }
    private val settingsStore by lazy { SettingsDataStore(appContext) }

    val openWrtRepository: OpenWrtRepository by lazy {
        OpenWrtRepository(
            api = OpenWrtNetwork.apiService,
            deviceCacheDao = database.deviceCacheDao(),
            buildRecordDao = database.buildRecordDao(),
            savedPresetDao = database.savedPresetDao(),
            settingsStore = settingsStore,
        )
    }
}
