package com.jsuyog.zflipcoverwidget

import android.app.Application
import com.jsuyog.zflipcoverwidget.data.SettingsRepository

class ZFlipCoverApp : Application() {
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
    }
}
