package dev.meydan.ui.metro.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.meydan.ui.metro.MetroThemeState
import dev.meydan.ui.metro.MetroTokens

/** One typed theme value in memory. No reflection. */
class MetroThemeController(initial: MetroThemeState) {
    var state by mutableStateOf(initial)

    fun setDark(dark: Boolean) {
        state = state.copy(dark = dark)
    }

    fun setAccent(accent: Color) {
        state = state.copy(accent = accent)
    }
}

val LocalMetroThemeController = staticCompositionLocalOf<MetroThemeController?> { null }

/** The one settings store. It holds the theme now, and grows later. */
object MetroSettingsStore {
    private const val FILE = "meydan_settings"
    private const val KEY_DARK = "dark"
    private const val KEY_ACCENT = "accent"

    fun load(context: Context): MetroThemeState {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return MetroThemeState(
            dark = prefs.getBoolean(KEY_DARK, true),
            accent = Color(prefs.getInt(KEY_ACCENT, MetroTokens.accentDefault.toArgb())),
        )
    }

    fun save(context: Context, state: MetroThemeState) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK, state.dark)
            .putInt(KEY_ACCENT, state.accent.toArgb())
            .apply()
    }
}
