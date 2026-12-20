package dev.birrii.rui.app

import android.app.Application
import dev.birrii.rui.data.config.ConfigRepository

class RuiTweakApplication : Application() {
    lateinit var configRepository: ConfigRepository
        private set

    override fun onCreate() {
        super.onCreate()
        configRepository = ConfigRepository(this)
    }
}
