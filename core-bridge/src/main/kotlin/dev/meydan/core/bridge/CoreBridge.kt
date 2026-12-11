package dev.meydan.core.bridge

import android.graphics.Bitmap

/**
 * The only place that knows the Azahar core. Compose must not be imported here.
 *
 * The core is used as a library behind this interface. It starts only when a
 * game starts, and it is never loaded with the shell.
 */
interface EmulatorCore {
    fun startGame(path: String): GameSession
}

/** One running game. The picture comes back as a bitmap surface. */
interface GameSession {
    fun frame(): Bitmap
    fun input(state: InputState)
    fun pause()
    fun resume()
    fun stop()
}

/**
 * One frame of input. `buttons` is a bit mask, the circle pad is -1..1 on each
 * axis, and the touch point is in emulated screen pixels, or null.
 */
class InputState(
    val buttons: Int = 0,
    val circleX: Float = 0f,
    val circleY: Float = 0f,
    val touchX: Int = -1,
    val touchY: Int = -1,
)

/** Raised when a build has no core yet. The shell never calls this path. */
class CoreNotAvailable : IllegalStateException("The Azahar core is not linked in this build")

/**
 * Placeholder while the core submodule and its JNI glue are not built.
 * Later this returns the one real implementation, still behind the interface.
 */
object CoreBridge {
    fun isAvailable(): Boolean = false

    fun create(): EmulatorCore = throw CoreNotAvailable()
}
