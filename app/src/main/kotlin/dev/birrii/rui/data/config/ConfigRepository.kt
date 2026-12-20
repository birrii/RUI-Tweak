package dev.birrii.rui.data.config

import android.content.Context
import dev.birrii.rui.domain.model.RuiConfig
import java.io.File

class ConfigRepository(context: Context) {
    private val store = JsonConfigStore(File(context.filesDir, "config/rui-config.json"))

    fun load(): RuiConfig = store.loadOrCreate()

    fun save(config: RuiConfig) {
        store.save(config)
    }

    fun configFile(): File = File(storePath())

    private fun storePath(): String = "config/rui-config.json"
}
