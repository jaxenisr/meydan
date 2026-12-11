package dev.meydan.ui.metro.widgets

import android.graphics.Color
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * The emulator picture. It is the only Android view in the app: a black
 * SurfaceView behind one interface. No controls are drawn here.
 */
@Composable
fun GameSurface(modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            SurfaceView(context).apply {
                setBackgroundColor(Color.BLACK)
                holder.setFormat(android.graphics.PixelFormat.RGBA_8888)
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}
