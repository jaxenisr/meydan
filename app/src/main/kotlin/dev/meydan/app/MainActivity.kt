package dev.meydan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import dev.meydan.ui.metro.MetroApp

/**
 * One activity. It sets up the process and shows the UI. No fragments, no
 * Material theme, no navigation library.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { MetroApp(version = BuildConfig.VERSION_NAME) }
    }
}
