package dev.birrii.rui.app

import android.app.Application
import dev.birrii.rui.data.config.ConfigRepository
import dev.birrii.rui.data.diagnostics.AndroidDeviceInfoProvider
import dev.birrii.rui.data.diagnostics.DiagnosticsRepository
import dev.birrii.rui.data.root.LibsuRootManager

class RuiTweakApplication : Application() {
    lateinit var configRepository: ConfigRepository
        private set

    lateinit var diagnosticsRepository: DiagnosticsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        configRepository = ConfigRepository(this)
        diagnosticsRepository = DiagnosticsRepository(
            deviceInfoProvider = AndroidDeviceInfoProvider(this),
            rootManager = LibsuRootManager(),
        )
    }
}
