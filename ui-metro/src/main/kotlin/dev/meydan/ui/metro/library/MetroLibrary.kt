package dev.meydan.ui.metro.library

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/** The game files this build can list. The core opens them later. */
val MetroGameExtensions = setOf("cia", "3ds", "cci", "cxi", "app")

/** One game file in the library. Data only, no Compose. */
data class MetroGame(
    val path: String,
    val title: String,
    val sizeBytes: Long,
    val modified: Long,
) {
    val file: File get() = File(path)

    constructor(file: File) : this(
        path = file.absolutePath,
        title = file.nameWithoutExtension,
        sizeBytes = file.length(),
        modified = file.lastModified(),
    )
}

enum class LibraryNotice {
    Installed,
    NotAGame,
    InstallFailed,
    CoreMissing,
    Removed,
    RemoveFailed,
}

/**
 * The library state: a list of real files in `groups/games`, the favorites,
 * and the install copy. No database, no content provider.
 */
class MetroLibraryController(private val context: Context) {

    private val prefs = context.getSharedPreferences("meydan_settings", Context.MODE_PRIVATE)

    var games by mutableStateOf<List<MetroGame>>(emptyList())
        private set

    var favorites by mutableStateOf(loadFavorites())
        private set

    var notice by mutableStateOf<LibraryNotice?>(null)
        private set

    private val gamesDir: File
        get() = (context.getExternalFilesDir(null) ?: context.filesDir).resolve("games")

    fun clearNotice() {
        notice = null
    }

    fun showCoreMissing() {
        notice = LibraryNotice.CoreMissing
    }

    fun isFavorite(game: MetroGame): Boolean = game.path in favorites

    fun toggleFavorite(game: MetroGame) {
        favorites = if (game.path in favorites) favorites - game.path else favorites + game.path
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
    }

    suspend fun refresh() {
        val found = withContext(Dispatchers.IO) {
            runCatching {
                gamesDir.mkdirs()
                gamesDir.listFiles { file ->
                    file.isFile && file.extension.lowercase(Locale.US) in MetroGameExtensions
                }
                    ?.sortedBy { it.name.lowercase(Locale.US) }
                    ?.map { MetroGame(it) }
                    ?: emptyList()
            }.getOrDefault(emptyList())
        }
        games = found
    }

    suspend fun install(uri: Uri) {
        val rawName = displayName(uri)
        if (rawName == null) {
            notice = LibraryNotice.InstallFailed
            return
        }
        val extension = rawName.substringAfterLast('.', "").lowercase(Locale.US)
        if (extension !in MetroGameExtensions) {
            notice = LibraryNotice.NotAGame
            return
        }
        val copied = withContext(Dispatchers.IO) {
            runCatching {
                gamesDir.mkdirs()
                val target = uniqueFile(safeName(rawName))
                context.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                } ?: error("no input stream")
            }.isSuccess
        }
        if (!copied) {
            notice = LibraryNotice.InstallFailed
            return
        }
        refresh()
        notice = LibraryNotice.Installed
    }

    suspend fun remove(game: MetroGame) {
        val removed = withContext(Dispatchers.IO) { game.file.delete() }
        if (!removed) {
            notice = LibraryNotice.RemoveFailed
            return
        }
        refresh()
        notice = LibraryNotice.Removed
    }

    private fun displayName(uri: Uri): String? {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) return cursor.getString(index)
                }
            }
        }
        return uri.lastPathSegment
    }

    private fun safeName(raw: String): String {
        val cleaned = raw.replace(Regex("[\\\\/:*?\"<>|\\u0000]"), "_").trim()
        return cleaned.ifEmpty { "game.cia" }
    }

    private fun uniqueFile(name: String): File {
        val dir = gamesDir.apply { mkdirs() }
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val extension = if (dot > 0) name.substring(dot) else ""
        var candidate = File(dir, name)
        var index = 2
        while (candidate.exists()) {
            candidate = File(dir, "$base ($index)$extension")
            index++
        }
        return candidate
    }

    private fun loadFavorites(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    private companion object {
        const val KEY_FAVORITES = "library_favorites"
    }
}

/** The controller plus the one action that needs the activity result API. */
class MetroLibrary(
    val controller: MetroLibraryController,
    val openInstaller: () -> Unit,
)

/**
 * Builds the library once and scans it. The installer copies the picked file
 * into the app game folder, then rescans.
 */
@Composable
fun rememberMetroLibrary(): MetroLibrary {
    val context = LocalContext.current
    val controller = remember(context) {
        MetroLibraryController(context.applicationContext)
    }
    val scope = rememberCoroutineScope()
    LaunchedEffect(controller) { controller.refresh() }
    val installer = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch { controller.install(uri) }
        }
    }
    return remember(controller, installer) {
        MetroLibrary(
            controller = controller,
            openInstaller = { installer.launch(arrayOf("*/*")) },
        )
    }
}
