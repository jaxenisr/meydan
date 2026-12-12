package dev.meydan.ui.metro.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** The emulator choices this build controls. The core reads them later. */
data class MetroAppSettings(
    val resolution: Int = 0,
    val textureFilter: Int = 0,
    val gpuDriver: Int = 0,
    val accurateMultiplication: Boolean = true,
)

class MetroAppSettingsController(initial: MetroAppSettings) {
    var state by mutableStateOf(initial)
        private set

    fun setResolution(index: Int) {
        state = state.copy(resolution = index)
    }

    fun setTextureFilter(index: Int) {
        state = state.copy(textureFilter = index)
    }

    fun setGpuDriver(index: Int) {
        state = state.copy(gpuDriver = index)
    }

    fun setAccurate(value: Boolean) {
        state = state.copy(accurateMultiplication = value)
    }
}

val LocalMetroAppSettings = staticCompositionLocalOf<MetroAppSettingsController?> { null }

/** The same settings file as the theme. One store, typed values. */
object MetroAppSettingsStore {
    private const val FILE = "meydan_settings"
    private const val KEY_RESOLUTION = "emulator_resolution"
    private const val KEY_TEXTURE_FILTER = "emulator_texture_filter"
    private const val KEY_GPU_DRIVER = "emulator_gpu_driver"
    private const val KEY_ACCURATE = "emulator_accurate"

    fun load(context: Context): MetroAppSettings {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return MetroAppSettings(
            resolution = prefs.getInt(KEY_RESOLUTION, 0).coerceAtLeast(0),
            textureFilter = prefs.getInt(KEY_TEXTURE_FILTER, 0).coerceAtLeast(0),
            gpuDriver = prefs.getInt(KEY_GPU_DRIVER, 0).coerceAtLeast(0),
            accurateMultiplication = prefs.getBoolean(KEY_ACCURATE, true),
        )
    }

    fun save(context: Context, state: MetroAppSettings) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_RESOLUTION, state.resolution)
            .putInt(KEY_TEXTURE_FILTER, state.textureFilter)
            .putInt(KEY_GPU_DRIVER, state.gpuDriver)
            .putBoolean(KEY_ACCURATE, state.accurateMultiplication)
            .apply()
    }
}
