package com.hanif.pemutarmusik

import android.Manifest
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

// =========================
// Tautan Konfigurasi (Edit di sini!)
// =========================

private const val GITHUB_PROFILE_URL = "https://github.com/HanifSuamiRyoo"
private const val BUG_REPORT_URL = "https://github.com/HanifSuamiRyoo/pemutar-musik/issues"
// Isi dengan link Trakteer / Saweria kamu (misal: "https://trakteer.id/usernamekamu")
private const val SUPPORT_URL = ""

private fun openExternalUrl(
    context: Context,
    url: String,
    emptyMessage: String = "Tautan belum diatur"
) {
    val trimmed = url.trim()
    if (trimmed.isBlank()) {
        Toast.makeText(context, emptyMessage, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
    }
}

private fun getAppVersionName(context: Context): String {
    return try {
        val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        pInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }
}

// =========================
// Data Models
// =========================

data class SongItem(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: Uri,
    val albumArtUri: Uri?,
    val folderPath: String,
    val folderName: String,
    val format: String,
    val dateAdded: Long
)

data class SongOverride(
    val title: String,
    val artist: String
)

data class PlaylistItem(
    val id: String,
    val name: String,
    val iconKey: String = "music",
    val customImageUri: String?,
    val songIds: List<Long>
)

enum class MainTab(val label: String, val icon: ImageVector) {
    SONGS("Lagu", Icons.Rounded.LibraryMusic),
    PLAYLISTS("Playlist", Icons.Rounded.QueueMusic),
    FOLDERS("Folder", Icons.Rounded.Folder),
    THEME("Tema", Icons.Rounded.Palette)
}

enum class SortMode(val label: String) {
    TITLE("Judul"),
    ARTIST("Artis"),
    NEWEST("Terbaru")
}

private data class AccentPreset(val name: String, val hex: Long)

private val AccentPresets = listOf(
    AccentPreset("Ryo Blue", 0xFF38BDF8L),
    AccentPreset("Silver", 0xFFE5E7EBL),
    AccentPreset("Indigo", 0xFF818CF8L),
    AccentPreset("Emerald", 0xFF34D399L),
    AccentPreset("Rose", 0xFFFB7185L),
    AccentPreset("Amber", 0xFFFBBF24L),
    AccentPreset("Crimson", 0xFFEF4444L)
)

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}

private fun formatRemaining(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

// =========================
// Smart Artist / Title Parser
// =========================

private val YouTubeTagRegex = Regex(
    pattern = """\s*[(\[](?:official\s*(?:lyric|music)?\s*video|official\s*audio|official\s*visualizer|official|lyric\s*video|lyrics?|visualizer|audio|music\s*video|mv|hd|hq|lirik|video\s*lirik|video\s*resmi|audio\s*resmi|mp3|\d{2,3}\s*kbps)[)\]]""",
    option = RegexOption.IGNORE_CASE
)

private val TrailingBitrateRegex = Regex(
    pattern = """\s*[-–—]\s*(?:128|160|192|256|320)(?:k|kbps)?$""",
    option = RegexOption.IGNORE_CASE
)

private val TrailingDashRegex = Regex("""\s*[-–—]\s*$""")

private val MultiSpaceRegex = Regex("""\s{2,}""")

private fun cleanSongTitle(raw: String): String {
    var cleaned = raw.trim()
    cleaned = YouTubeTagRegex.replace(cleaned, "")
    cleaned = TrailingBitrateRegex.replace(cleaned, "")
    cleaned = MultiSpaceRegex.replace(cleaned, " ")
    cleaned = TrailingDashRegex.replace(cleaned, "")
    return cleaned.trim()
}

private fun parseArtistAndTitle(
    rawTitle: String,
    rawArtist: String?
): Pair<String, String> {
    val isArtistMissing = rawArtist.isNullOrBlank() ||
        rawArtist.equals("<unknown>", ignoreCase = true) ||
        rawArtist.equals("unknown", ignoreCase = true) ||
        rawArtist.equals("unknown artist", ignoreCase = true)

    val cleanedTitle = cleanSongTitle(rawTitle)
        .ifBlank { rawTitle.trim().ifBlank { "Tanpa Judul" } }

    if (isArtistMissing) {
        val separators = listOf(" - ", " – ", " — ")
        for (sep in separators) {
            val idx = cleanedTitle.indexOf(sep)
            if (idx > 0) {
                val parsedArtist = cleanedTitle.substring(0, idx).trim()
                val parsedTitle = cleanedTitle.substring(idx + sep.length).trim()
                if (parsedArtist.isNotEmpty() && parsedTitle.isNotEmpty()) {
                    return parsedArtist to parsedTitle
                }
            }
        }
        return "Artis Tidak Diketahui" to cleanedTitle
    }

    val safeArtist = rawArtist?.trim().orEmpty()
    val redundantPrefixes = listOf("$safeArtist - ", "$safeArtist – ", "$safeArtist — ")
    val finalTitle = redundantPrefixes.firstOrNull { prefix ->
        cleanedTitle.startsWith(prefix, ignoreCase = true) && cleanedTitle.length > prefix.length
    }?.let { prefix ->
        cleanedTitle.substring(prefix.length).trim()
    } ?: cleanedTitle

    return safeArtist to finalTitle
}

// =========================
// Local Persistence
// =========================

private object PrefsStore {
    private const val PREFS_NAME = "pemutar_musik_prefs"
    private const val KEY_PLAYLISTS = "playlists_json"
    private const val KEY_HIDDEN_FOLDERS = "hidden_folders"
    private const val KEY_SONG_OVERRIDES = "song_overrides_json"
    private const val KEY_WALLPAPER_URI = "wallpaper_uri"
    private const val KEY_BLUR_DP = "blur_dp"
    private const val KEY_DIM_ALPHA = "dim_alpha"
    private const val KEY_ACCENT_HEX = "accent_hex"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPlaylists(context: Context): List<PlaylistItem> {
        val raw = prefs(context).getString(KEY_PLAYLISTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val idsArr = obj.optJSONArray("songIds") ?: JSONArray()
                    val ids = buildList {
                        for (j in 0 until idsArr.length()) {
                            add(idsArr.getLong(j))
                        }
                    }
                    val customUri = obj.optString("customImageUri", "").ifBlank { null }
                    add(
                        PlaylistItem(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            iconKey = obj.optString("iconKey", "music"),
                            customImageUri = customUri,
                            songIds = ids
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun savePlaylists(context: Context, playlists: List<PlaylistItem>) {
        val arr = JSONArray()
        playlists.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("name", item.name)
            obj.put("iconKey", item.iconKey)
            obj.put("customImageUri", item.customImageUri ?: "")
            val idsArr = JSONArray()
            item.songIds.forEach { idsArr.put(it) }
            obj.put("songIds", idsArr)
            arr.put(obj)
        }
        prefs(context).edit().putString(KEY_PLAYLISTS, arr.toString()).apply()
    }

    fun loadSongOverrides(context: Context): Map<Long, SongOverride> {
        val raw = prefs(context).getString(KEY_SONG_OVERRIDES, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<Long, SongOverride>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val songId = key.toLongOrNull() ?: continue
                val entry = obj.optJSONObject(key) ?: continue
                val title = entry.optString("title", "").trim()
                val artist = entry.optString("artist", "").trim()
                if (title.isNotEmpty() && artist.isNotEmpty()) {
                    map[songId] = SongOverride(title = title, artist = artist)
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveSongOverrides(context: Context, overrides: Map<Long, SongOverride>) {
        val obj = JSONObject()
        overrides.forEach { (id, override) ->
            val entry = JSONObject()
            entry.put("title", override.title)
            entry.put("artist", override.artist)
            obj.put(id.toString(), entry)
        }
        prefs(context).edit().putString(KEY_SONG_OVERRIDES, obj.toString()).apply()
    }

    fun loadHiddenFolders(context: Context): Set<String> {
        return prefs(context).getStringSet(KEY_HIDDEN_FOLDERS, emptySet())?.toSet() ?: emptySet()
    }

    fun saveHiddenFolders(context: Context, hiddenFolders: Set<String>) {
        prefs(context).edit().putStringSet(KEY_HIDDEN_FOLDERS, hiddenFolders).apply()
    }

    fun loadTheme(context: Context): ThemeConfig {
        val p = prefs(context)
        return ThemeConfig(
            wallpaperPath = p.getString(KEY_WALLPAPER_URI, null)?.ifBlank { null },
            blurRadius = p.getFloat(KEY_BLUR_DP, 12f),
            dimAlpha = p.getFloat(KEY_DIM_ALPHA, 0.68f),
            accentColorHex = p.getLong(KEY_ACCENT_HEX, 0xFF38BDF8L)
        )
    }

    fun saveTheme(context: Context, config: ThemeConfig) {
        prefs(context).edit()
            .putString(KEY_WALLPAPER_URI, config.wallpaperPath ?: "")
            .putFloat(KEY_BLUR_DP, config.blurRadius)
            .putFloat(KEY_DIM_ALPHA, config.dimAlpha)
            .putLong(KEY_ACCENT_HEX, config.accentColorHex)
            .apply()
    }
}

private fun copyImageToInternalStorage(
    context: Context,
    uri: Uri,
    fileNamePrefix: String
): String? {
    return try {
        val coversDir = File(context.filesDir, "playlist_covers")
        if (!coversDir.exists()) coversDir.mkdirs()

        val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.US)
        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            else -> "jpg"
        }
        val destFile = File(coversDir, "${fileNamePrefix}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return null

        if (destFile.length() > 0L) {
            Uri.fromFile(destFile).toString()
        } else {
            destFile.delete()
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun deleteInternalCoverIfOwned(context: Context, uriString: String?) {
    if (uriString.isNullOrBlank()) return
    try {
        val parsed = Uri.parse(uriString)
        if (parsed.scheme == "file") {
            val filePath = parsed.path ?: return
            val coversDir = File(context.filesDir, "playlist_covers").canonicalPath + File.separator
            val target = File(filePath)
            if (target.canonicalPath.startsWith(coversDir) && target.exists()) {
                target.delete()
            }
        }
    } catch (_: Exception) {
        // Abaikan jika gagal menghapus file cover lama
    }
}

// =========================
// MediaStore Audio Scanner
// =========================

private suspend fun scanDeviceAudio(context: Context): List<SongItem> = withContext(Dispatchers.IO) {
    val result = mutableListOf<SongItem>()
    val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val projection = buildList {
        add(MediaStore.Audio.Media._ID)
        add(MediaStore.Audio.Media.TITLE)
        add(MediaStore.Audio.Media.ARTIST)
        add(MediaStore.Audio.Media.ALBUM)
        add(MediaStore.Audio.Media.ALBUM_ID)
        add(MediaStore.Audio.Media.DURATION)
        add(MediaStore.Audio.Media.DISPLAY_NAME)
        add(MediaStore.Audio.Media.MIME_TYPE)
        add(MediaStore.Audio.Media.DATE_ADDED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            add(MediaStore.Audio.Media.RELATIVE_PATH)
        }
        add(MediaStore.Audio.Media.DATA)
    }.toTypedArray()

    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
    val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
    val supportedExtensions = setOf("mp3", "m4a", "flac", "ogg", "opus", "wav", "aac")

    try {
        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
            val displayNameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
            val dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
            val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                -1
            }

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val duration = if (durationCol >= 0) cursor.getLong(durationCol) else 0L
                val displayName = if (displayNameCol >= 0) cursor.getString(displayNameCol) ?: "" else ""
                val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: "" else ""
                val ext = displayName.substringAfterLast('.', "").lowercase(Locale.US)

                if (duration < 1000L) continue
                if (ext.isNotEmpty() && ext !in supportedExtensions && !mime.startsWith("audio/")) {
                    continue
                }

                val rawTitle = if (titleCol >= 0) cursor.getString(titleCol) else null
                val fallbackTitle = rawTitle?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBeforeLast('.').ifBlank { "Tanpa Judul" }

                val rawArtist = if (artistCol >= 0) cursor.getString(artistCol) else null
                val (artist, title) = parseArtistAndTitle(fallbackTitle, rawArtist)

                val rawAlbum = if (albumCol >= 0) cursor.getString(albumCol) else null
                val album = if (rawAlbum.isNullOrBlank() || rawAlbum == "<unknown>") {
                    "Album Lokal"
                } else {
                    rawAlbum
                }

                val albumId = if (albumIdCol >= 0) cursor.getLong(albumIdCol) else -1L
                val albumArtUri = if (albumId > 0L) {
                    ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    )
                } else {
                    null
                }

                val contentUri = ContentUris.withAppendedId(collection, id)

                val dataPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                val relativePath = if (relPathCol >= 0) cursor.getString(relPathCol) else null
                val folderPath = when {
                    !relativePath.isNullOrBlank() -> relativePath.trimEnd('/')
                    !dataPath.isNullOrBlank() -> File(dataPath).parent ?: "Penyimpanan"
                    else -> "Penyimpanan"
                }
                val folderName = folderPath.substringAfterLast('/').ifBlank { "Penyimpanan" }

                val formatLabel = when {
                    ext == "flac" || mime.contains("flac", ignoreCase = true) -> "FLAC"
                    ext == "m4a" || mime.contains("mp4", ignoreCase = true) -> "M4A"
                    ext == "mp3" || mime.contains("mpeg", ignoreCase = true) -> "MP3"
                    ext == "wav" -> "WAV"
                    ext == "ogg" || ext == "opus" -> ext.uppercase(Locale.US)
                    ext.isNotBlank() -> ext.uppercase(Locale.US)
                    else -> "AUDIO"
                }

                val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L

                result.add(
                    SongItem(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        durationMs = duration,
                        contentUri = contentUri,
                        albumArtUri = albumArtUri,
                        folderPath = folderPath,
                        folderName = folderName,
                        format = formatLabel,
                        dateAdded = dateAdded
                    )
                )
            }
        }
    } catch (_: SecurityException) {
        return@withContext emptyList()
    } catch (_: Exception) {
        return@withContext result
    }

    result
}

private fun SongItem.toMediaItem(): MediaItem {
    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(album)
        .setArtworkUri(albumArtUri)
        .build()

    return MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(contentUri)
        .setMediaMetadata(metadata)
        .build()
}

private fun requiredAudioPermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
}

private fun hasAudioPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        requiredAudioPermission()
    ) == PackageManager.PERMISSION_GRANTED
}

private fun takePersistableReadPermission(context: Context, uri: Uri) {
    try {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    } catch (_: SecurityException) {
        // Beberapa picker tidak mengizinkan persistable URI permission
    } catch (_: Exception) {
        // Abaikan agar aplikasi tetap berjalan normal
    }
}

// =========================
// Main Activity
// =========================

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaControllerState by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        initMediaController()

        setContent {
            MusicPlayerRoot(mediaController = mediaControllerState)
        }
    }

    private fun initMediaController() {
        val sessionToken = SessionToken(
            this,
            ComponentName(this, PlaybackService::class.java)
        )
        val future = MediaController.Builder(this, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    mediaControllerState = future.get()
                } catch (_: Exception) {
                    mediaControllerState = null
                }
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaControllerState = null
        super.onDestroy()
    }
}

// =========================
// Root Composable
// =========================

@Composable
private fun MusicPlayerRoot(mediaController: MediaController?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val appVersion = remember(context) { getAppVersionName(context) }

    var themeConfig by remember { mutableStateOf(PrefsStore.loadTheme(context)) }
    val accentColor = remember(themeConfig.accentColorHex) { Color(themeConfig.accentColorHex) }

    val colorScheme = remember(accentColor) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color.Black,
            secondary = accentColor.copy(alpha = 0.8f),
            background = Color(0xFF000000),
            surface = Color(0xFF0E0E12),
            surfaceVariant = Color(0xFF18181E),
            onBackground = Color(0xFFF4F4F5),
            onSurface = Color(0xFFF4F4F5),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF27272A)
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        var permissionGranted by remember { mutableStateOf(hasAudioPermission(context)) }
        var allSongs by remember { mutableStateOf<List<SongItem>>(emptyList()) }
        var songOverrides by remember { mutableStateOf(PrefsStore.loadSongOverrides(context)) }
        var isScanning by remember { mutableStateOf(false) }
        var scanTrigger by remember { mutableIntStateOf(0) }

        var playlists by remember { mutableStateOf(PrefsStore.loadPlaylists(context)) }
        var hiddenFolders by remember { mutableStateOf(PrefsStore.loadHiddenFolders(context)) }

        var selectedTab by remember { mutableStateOf(MainTab.SONGS) }
        var sortMode by remember { mutableStateOf(SortMode.TITLE) }
        var searchVisible by remember { mutableStateOf(false) }
        var searchQuery by remember { mutableStateOf("") }

        var activePlaylistId by remember { mutableStateOf<String?>(null) }
        var showCreatePlaylistDialog by remember { mutableStateOf(false) }
        var editingPlaylist by remember { mutableStateOf<PlaylistItem?>(null) }
        var editingSong by remember { mutableStateOf<SongItem?>(null) }
        var songForPlaylistDialog by remember { mutableStateOf<SongItem?>(null) }
        var showNowPlaying by remember { mutableStateOf(false) }
        var showCreditsDialog by remember { mutableStateOf(false) }
        var showSleepTimerDialog by remember { mutableStateOf(false) }

        // Playback state mirrored from MediaController
        var currentSongId by remember { mutableStateOf<Long?>(null) }
        var isPlaying by remember { mutableStateOf(false) }
        var positionMs by remember { mutableLongStateOf(0L) }
        var durationMs by remember { mutableLongStateOf(0L) }
        var shuffleEnabled by remember { mutableStateOf(false) }
        var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }

        // Sleep timer state
        var sleepEndTimeMillis by remember { mutableLongStateOf(0L) }
        var sleepRemainingMs by remember { mutableLongStateOf(0L) }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            val audioPerm = requiredAudioPermission()
            permissionGranted = results[audioPerm] == true || hasAudioPermission(context)
        }

        val wallpaperPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                takePersistableReadPermission(context, uri)
                val updated = themeConfig.copy(wallpaperPath = uri.toString())
                themeConfig = updated
                PrefsStore.saveTheme(context, updated)
            }
        }

        // Load audio when permission granted or refresh triggered
        LaunchedEffect(permissionGranted, scanTrigger) {
            if (permissionGranted) {
                isScanning = true
                allSongs = scanDeviceAudio(context)
                isScanning = false
            }
        }

        // Sync MediaController state & listener
        DisposableEffect(mediaController) {
            if (mediaController == null) {
                onDispose { }
            } else {
                fun syncFromPlayer() {
                    isPlaying = mediaController.isPlaying
                    currentSongId = mediaController.currentMediaItem?.mediaId?.toLongOrNull()
                    durationMs = mediaController.duration.coerceAtLeast(0L)
                    positionMs = mediaController.currentPosition.coerceAtLeast(0L)
                    shuffleEnabled = mediaController.shuffleModeEnabled
                    repeatMode = mediaController.repeatMode
                }

                syncFromPlayer()

                val listener = object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        isPlaying = playing
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        currentSongId = mediaItem?.mediaId?.toLongOrNull()
                        durationMs = mediaController.duration.coerceAtLeast(0L)
                        positionMs = mediaController.currentPosition.coerceAtLeast(0L)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        durationMs = mediaController.duration.coerceAtLeast(0L)
                    }

                    override fun onShuffleModeEnabledChanged(enabled: Boolean) {
                        shuffleEnabled = enabled
                    }

                    override fun onRepeatModeChanged(mode: Int) {
                        repeatMode = mode
                    }
                }

                mediaController.addListener(listener)
                onDispose {
                    mediaController.removeListener(listener)
                }
            }
        }

        // Position polling loop
        LaunchedEffect(mediaController, isPlaying, currentSongId) {
            while (mediaController != null && (isPlaying || showNowPlaying)) {
                positionMs = mediaController.currentPosition.coerceAtLeast(0L)
                val dur = mediaController.duration
                if (dur > 0L) durationMs = dur
                delay(400L)
            }
        }

        // Sleep timer countdown
        LaunchedEffect(sleepEndTimeMillis) {
            if (sleepEndTimeMillis <= 0L) {
                sleepRemainingMs = 0L
                return@LaunchedEffect
            }
            while (true) {
                val left = sleepEndTimeMillis - System.currentTimeMillis()
                if (left <= 0L) {
                    sleepRemainingMs = 0L
                    sleepEndTimeMillis = 0L
                    mediaController?.pause()
                    break
                }
                sleepRemainingMs = left
                delay(1000L)
            }
        }

        // Derived data (termasuk custom override Judul & Artis per lagu)
        val rawSongById = remember(allSongs) { allSongs.associateBy { it.id } }
        val resolvedSongs = remember(allSongs, songOverrides) {
            allSongs.map { song ->
                val override = songOverrides[song.id]
                if (override != null) {
                    song.copy(title = override.title, artist = override.artist)
                } else {
                    song
                }
            }
        }
        val songById = remember(resolvedSongs) { resolvedSongs.associateBy { it.id } }
        val currentSong = remember(currentSongId, songById) {
            currentSongId?.let { songById[it] }
        }

        val visibleSongs = remember(resolvedSongs, hiddenFolders, searchQuery, sortMode) {
            val filtered = resolvedSongs.filter { song ->
                song.folderPath !in hiddenFolders &&
                    (searchQuery.isBlank() ||
                        song.title.contains(searchQuery, ignoreCase = true) ||
                        song.artist.contains(searchQuery, ignoreCase = true) ||
                        song.album.contains(searchQuery, ignoreCase = true))
            }
            when (sortMode) {
                SortMode.TITLE -> filtered.sortedBy { it.title.lowercase(Locale.US) }
                SortMode.ARTIST -> filtered.sortedBy { it.artist.lowercase(Locale.US) }
                SortMode.NEWEST -> filtered.sortedByDescending { it.dateAdded }
            }
        }

        val folderGroups = remember(resolvedSongs) {
            resolvedSongs.groupBy { it.folderPath }
                .entries
                .sortedBy { it.value.firstOrNull()?.folderName?.lowercase(Locale.US) ?: "" }
                .map { it.key to it.value }
        }

        val isViewingPlaylistDetail = selectedTab == MainTab.PLAYLISTS &&
            activePlaylistId != null &&
            playlists.any { it.id == activePlaylistId }

        fun playQueue(queue: List<SongItem>, startIndex: Int, enableShuffle: Boolean = false) {
            val controller = mediaController ?: return
            if (queue.isEmpty()) return
            val safeIndex = startIndex.coerceIn(0, queue.lastIndex)
            controller.shuffleModeEnabled = enableShuffle
            controller.setMediaItems(queue.map { it.toMediaItem() }, safeIndex, 0L)
            controller.prepare()
            controller.play()
        }

        fun updatePlaylists(updated: List<PlaylistItem>) {
            playlists = updated
            PrefsStore.savePlaylists(context, updated)
        }

        fun updateSongOverrides(updated: Map<Long, SongOverride>) {
            songOverrides = updated
            PrefsStore.saveSongOverrides(context, updated)
        }

        fun swapSongTitleAndArtist(song: SongItem) {
            val previousOverride = songOverrides[song.id]
            val swapped = SongOverride(title = song.artist, artist = song.title)
            updateSongOverrides(songOverrides + (song.id to swapped))

            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val res = snackbarHostState.showSnackbar(
                    message = "Ditukar: ${swapped.title} — ${swapped.artist}",
                    actionLabel = "Urungkan",
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    if (previousOverride != null) {
                        updateSongOverrides(songOverrides + (song.id to previousOverride))
                    } else {
                        updateSongOverrides(songOverrides - song.id)
                    }
                }
            }
        }

        fun toggleFolderHidden(folderPath: String) {
            val updated = if (folderPath in hiddenFolders) {
                hiddenFolders - folderPath
            } else {
                hiddenFolders + folderPath
            }
            hiddenFolders = updated
            PrefsStore.saveHiddenFolders(context, updated)
        }

        fun updateTheme(updated: ThemeConfig) {
            themeConfig = updated
            PrefsStore.saveTheme(context, updated)
        }

        // Back button navigation
        BackHandler(enabled = showNowPlaying || activePlaylistId != null || searchVisible) {
            when {
                showNowPlaying -> showNowPlaying = false
                searchVisible -> {
                    searchVisible = false
                    searchQuery = ""
                }
                activePlaylistId != null -> activePlaylistId = null
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
        ) {
            // Optional custom blurred wallpaper background
            if (!themeConfig.wallpaperPath.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(Uri.parse(themeConfig.wallpaperPath))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(themeConfig.blurRadius.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = themeConfig.dimAlpha.coerceIn(0.25f, 0.94f)))
                )
            }

            if (!permissionGranted) {
                PermissionScreen(
                    accentColor = accentColor,
                    onRequestPermission = {
                        val perms = mutableListOf(requiredAudioPermission())
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // Header (disembunyikan saat membuka detail playlist agar tidak dobel & cover lebih lega)
                    if (!isViewingPlaylistDetail) {
                        HeaderBar(
                            title = selectedTab.label,
                            subtitle = when (selectedTab) {
                                MainTab.SONGS -> if (isScanning) "Memindai..." else "${visibleSongs.size} lagu"
                                MainTab.PLAYLISTS -> "${playlists.size} playlist"
                                MainTab.FOLDERS -> "${folderGroups.size} folder"
                                MainTab.THEME -> "Tampilan & Kredit"
                            },
                            accentColor = accentColor,
                            showSearch = selectedTab == MainTab.SONGS,
                            searchVisible = searchVisible,
                            searchQuery = searchQuery,
                            onSearchToggle = {
                                searchVisible = !searchVisible
                                if (!searchVisible) searchQuery = ""
                            },
                            onSearchChange = { searchQuery = it },
                            onRefresh = { scanTrigger++ }
                        )
                    }

                    // Main Tab Content
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (selectedTab) {
                            MainTab.SONGS -> SongsTab(
                                songs = visibleSongs,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                sortMode = sortMode,
                                accentColor = accentColor,
                                onSortChange = { sortMode = it },
                                onPlayAll = { playQueue(visibleSongs, 0, enableShuffle = false) },
                                onShuffleAll = {
                                    if (visibleSongs.isNotEmpty()) {
                                        val start = (visibleSongs.indices).random()
                                        playQueue(visibleSongs, start, enableShuffle = true)
                                    }
                                },
                                onSongClick = { index -> playQueue(visibleSongs, index) },
                                onAddToPlaylist = { songForPlaylistDialog = it },
                                onSwapSong = { swapSongTitleAndArtist(it) },
                                onEditSong = { editingSong = it }
                            )

                            MainTab.PLAYLISTS -> {
                                val openedPlaylist = playlists.find { it.id == activePlaylistId }
                                if (openedPlaylist != null) {
                                    PlaylistDetailView(
                                        playlist = openedPlaylist,
                                        songs = openedPlaylist.songIds.mapNotNull { songById[it] },
                                        currentSongId = currentSongId,
                                        isPlaying = isPlaying,
                                        accentColor = accentColor,
                                        onBack = { activePlaylistId = null },
                                        onEditPlaylist = { editingPlaylist = openedPlaylist },
                                        onPlaySong = { list, index -> playQueue(list, index) },
                                        onLongClickSong = { editingSong = it },
                                        onPlayAll = { list -> playQueue(list, 0) },
                                        onRemoveSong = { removedIndex, removedSong ->
                                            val targetPlaylistId = openedPlaylist.id
                                            val originalRawIndex = openedPlaylist.songIds
                                                .indexOfFirst { it == removedSong.id }
                                                .takeIf { it >= 0 } ?: removedIndex
                                            val actualRemoveIndex = if (
                                                removedIndex in openedPlaylist.songIds.indices &&
                                                openedPlaylist.songIds[removedIndex] == removedSong.id
                                            ) {
                                                removedIndex
                                            } else {
                                                originalRawIndex
                                            }

                                            val updated = playlists.map { pl ->
                                                if (pl.id == targetPlaylistId) {
                                                    val mutableIds = pl.songIds.toMutableList()
                                                    if (actualRemoveIndex in mutableIds.indices &&
                                                        mutableIds[actualRemoveIndex] == removedSong.id
                                                    ) {
                                                        mutableIds.removeAt(actualRemoveIndex)
                                                    } else {
                                                        mutableIds.remove(removedSong.id)
                                                    }
                                                    pl.copy(songIds = mutableIds)
                                                } else {
                                                    pl
                                                }
                                            }
                                            updatePlaylists(updated)

                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Dihapus: ${removedSong.title}",
                                                    actionLabel = "Urungkan",
                                                    duration = SnackbarDuration.Short
                                                )
                                                if (result == SnackbarResult.ActionPerformed) {
                                                    val restored = playlists.map { pl ->
                                                        if (pl.id == targetPlaylistId) {
                                                            val mutableIds = pl.songIds.toMutableList()
                                                            val insertIndex = actualRemoveIndex.coerceIn(0, mutableIds.size)
                                                            mutableIds.add(insertIndex, removedSong.id)
                                                            pl.copy(songIds = mutableIds)
                                                        } else {
                                                            pl
                                                        }
                                                    }
                                                    updatePlaylists(restored)
                                                }
                                            }
                                        },
                                        onDeletePlaylist = {
                                            deleteInternalCoverIfOwned(context, openedPlaylist.customImageUri)
                                            updatePlaylists(playlists.filterNot { it.id == openedPlaylist.id })
                                            activePlaylistId = null
                                        }
                                    )
                                } else {
                                    PlaylistsTab(
                                        playlists = playlists,
                                        accentColor = accentColor,
                                        onCreateClick = {
                                            editingPlaylist = null
                                            showCreatePlaylistDialog = true
                                        },
                                        onPlaylistClick = { activePlaylistId = it.id },
                                        onPlayPlaylist = { pl ->
                                            val plSongs = pl.songIds.mapNotNull { songById[it] }
                                            if (plSongs.isNotEmpty()) {
                                                playQueue(plSongs, 0)
                                            }
                                        },
                                        onDeletePlaylist = { pl ->
                                            deleteInternalCoverIfOwned(context, pl.customImageUri)
                                            updatePlaylists(playlists.filterNot { it.id == pl.id })
                                        }
                                    )
                                }
                            }

                            MainTab.FOLDERS -> FoldersTab(
                                folders = folderGroups,
                                hiddenFolders = hiddenFolders,
                                accentColor = accentColor,
                                onToggleFolder = { toggleFolderHidden(it) }
                            )

                            MainTab.THEME -> ThemeTab(
                                config = themeConfig,
                                appVersion = appVersion,
                                accentColor = accentColor,
                                onPickWallpaper = { wallpaperPickerLauncher.launch(arrayOf("image/*")) },
                                onClearWallpaper = { updateTheme(themeConfig.copy(wallpaperPath = null)) },
                                onBlurChange = { updateTheme(themeConfig.copy(blurRadius = it)) },
                                onDimChange = { updateTheme(themeConfig.copy(dimAlpha = it)) },
                                onAccentChange = { updateTheme(themeConfig.copy(accentColorHex = it)) },
                                onOpenCredits = { showCreditsDialog = true }
                            )
                        }
                    }

                    // Snackbar Host (Undo hapus lagu dari playlist / tukar judul)
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = Color(0xFF18181E),
                            contentColor = Color.White,
                            actionColor = accentColor,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    // Mini Player Bar
                    AnimatedVisibility(
                        visible = currentSong != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        currentSong?.let { song ->
                            MiniPlayerBar(
                                song = song,
                                isPlaying = isPlaying,
                                progress = if (durationMs > 0L) {
                                    (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                },
                                accentColor = accentColor,
                                onClick = { showNowPlaying = true },
                                onPlayPause = {
                                    val c = mediaController ?: return@MiniPlayerBar
                                    if (c.isPlaying) c.pause() else c.play()
                                },
                                onNext = { mediaController?.seekToNextMediaItem() }
                            )
                        }
                    }

                    // Floating Pill Bottom Navigation Bar
                    Surface(
                        color = Color(0xFF0A0A0D).copy(alpha = 0.96f),
                        shape = RoundedCornerShape(32.dp),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets(0, 0, 0, 0)
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        selectedTab = tab
                                        if (tab != MainTab.PLAYLISTS) activePlaylistId = null
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = accentColor,
                                        selectedTextColor = accentColor,
                                        indicatorColor = accentColor.copy(alpha = 0.16f),
                                        unselectedIconColor = Color(0xFF71717A),
                                        unselectedTextColor = Color(0xFF71717A)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Now Playing Overlay (clean layer above everything)
            AnimatedVisibility(
                visible = showNowPlaying && currentSong != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f)
            ) {
                currentSong?.let { song ->
                    NowPlayingOverlay(
                        song = song,
                        wallpaperPath = themeConfig.wallpaperPath,
                        blurRadius = themeConfig.blurRadius,
                        isPlaying = isPlaying,
                        positionMs = positionMs,
                        durationMs = durationMs.takeIf { it > 0L } ?: song.durationMs,
                        shuffleEnabled = shuffleEnabled,
                        repeatMode = repeatMode,
                        sleepRemainingMs = sleepRemainingMs,
                        accentColor = accentColor,
                        onDismiss = { showNowPlaying = false },
                        onPlayPause = {
                            val c = mediaController ?: return@NowPlayingOverlay
                            if (c.isPlaying) c.pause() else c.play()
                        },
                        onPrevious = { mediaController?.seekToPreviousMediaItem() },
                        onNext = { mediaController?.seekToNextMediaItem() },
                        onSeek = { targetMs ->
                            positionMs = targetMs
                            mediaController?.seekTo(targetMs)
                        },
                        onToggleShuffle = {
                            val c = mediaController ?: return@NowPlayingOverlay
                            c.shuffleModeEnabled = !c.shuffleModeEnabled
                        },
                        onCycleRepeat = {
                            val c = mediaController ?: return@NowPlayingOverlay
                            c.repeatMode = when (c.repeatMode) {
                                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                else -> Player.REPEAT_MODE_OFF
                            }
                        },
                        onOpenPlaylistPicker = { songForPlaylistDialog = song },
                        onEditSong = { editingSong = song },
                        onOpenSleepTimer = { showSleepTimerDialog = true },
                        onOpenCredits = { showCreditsDialog = true }
                    )
                }
            }

            // Dialogs
            if (showCreatePlaylistDialog || editingPlaylist != null) {
                PlaylistEditorDialog(
                    initialPlaylist = editingPlaylist,
                    accentColor = accentColor,
                    onDismiss = {
                        showCreatePlaylistDialog = false
                        editingPlaylist = null
                    },
                    onSave = { name, customUri ->
                        val target = editingPlaylist
                        showCreatePlaylistDialog = false
                        editingPlaylist = null
                        if (target == null) {
                            val newId = UUID.randomUUID().toString()
                            scope.launch {
                                val finalUri = if (!customUri.isNullOrBlank()) {
                                    val copied = withContext(Dispatchers.IO) {
                                        copyImageToInternalStorage(context, Uri.parse(customUri), newId)
                                    }
                                    copied ?: customUri
                                } else {
                                    null
                                }
                                val newPl = PlaylistItem(
                                    id = newId,
                                    name = name.trim(),
                                    iconKey = "music",
                                    customImageUri = finalUri,
                                    songIds = emptyList()
                                )
                                updatePlaylists(playlists + newPl)
                            }
                        } else {
                            scope.launch {
                                val oldUri = playlists.find { it.id == target.id }?.customImageUri
                                val finalUri = when {
                                    customUri.isNullOrBlank() -> {
                                        deleteInternalCoverIfOwned(context, oldUri)
                                        null
                                    }
                                    customUri == oldUri -> oldUri
                                    else -> {
                                        val copied = withContext(Dispatchers.IO) {
                                            copyImageToInternalStorage(context, Uri.parse(customUri), target.id)
                                        }
                                        val resolved = copied ?: customUri
                                        if (resolved != oldUri) {
                                            deleteInternalCoverIfOwned(context, oldUri)
                                        }
                                        resolved
                                    }
                                }
                                val updated = playlists.map { pl ->
                                    if (pl.id == target.id) {
                                        pl.copy(
                                            name = name.trim(),
                                            customImageUri = finalUri
                                        )
                                    } else {
                                        pl
                                    }
                                }
                                updatePlaylists(updated)
                            }
                        }
                    }
                )
            }

            editingSong?.let { targetSong ->
                val rawSong = rawSongById[targetSong.id]
                EditSongInfoDialog(
                    song = targetSong,
                    originalSong = rawSong,
                    hasOverride = songOverrides.containsKey(targetSong.id),
                    accentColor = accentColor,
                    onDismiss = { editingSong = null },
                    onSave = { newTitle, newArtist ->
                        val cleanedTitle = newTitle.trim()
                        val cleanedArtist = newArtist.trim()
                        if (cleanedTitle.isNotEmpty() && cleanedArtist.isNotEmpty()) {
                            updateSongOverrides(
                                songOverrides + (
                                    targetSong.id to SongOverride(
                                        title = cleanedTitle,
                                        artist = cleanedArtist
                                    )
                                )
                            )
                            Toast.makeText(context, "Info lagu disimpan", Toast.LENGTH_SHORT).show()
                        }
                        editingSong = null
                    },
                    onReset = {
                        updateSongOverrides(songOverrides - targetSong.id)
                        Toast.makeText(context, "Info lagu dikembalikan ke asli", Toast.LENGTH_SHORT).show()
                        editingSong = null
                    }
                )
            }

            songForPlaylistDialog?.let { targetSong ->
                AddToPlaylistDialog(
                    song = targetSong,
                    playlists = playlists,
                    accentColor = accentColor,
                    onDismiss = { songForPlaylistDialog = null },
                    onSelectPlaylist = { pl ->
                        if (targetSong.id !in pl.songIds) {
                            val updated = playlists.map {
                                if (it.id == pl.id) it.copy(songIds = it.songIds + targetSong.id) else it
                            }
                            updatePlaylists(updated)
                        }
                        songForPlaylistDialog = null
                    },
                    onCreateNew = {
                        songForPlaylistDialog = null
                        editingPlaylist = null
                        showCreatePlaylistDialog = true
                    }
                )
            }

            if (showSleepTimerDialog) {
                SleepTimerDialog(
                    remainingMs = sleepRemainingMs,
                    accentColor = accentColor,
                    onDismiss = { showSleepTimerDialog = false },
                    onSelectMinutes = { minutes ->
                        sleepEndTimeMillis = if (minutes <= 0) {
                            0L
                        } else {
                            System.currentTimeMillis() + minutes * 60_000L
                        }
                        showSleepTimerDialog = false
                    }
                )
            }

            if (showCreditsDialog) {
                CreditsDialog(
                    appVersion = appVersion,
                    accentColor = accentColor,
                    onDismiss = { showCreditsDialog = false }
                )
            }
        }
    }
}

// =========================
// UI Components
// =========================

@Composable
private fun PermissionScreen(
    accentColor: Color,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF141419))
                .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LibraryMusic,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Izin Akses Musik",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Izinkan aplikasi memindai file MP3, M4A, dan FLAC lokal di penyimpanan HP kamu.",
            fontSize = 14.sp,
            color = Color(0xFFA1A1AA),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(text = "Berikan Izin", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HeaderBar(
    title: String,
    subtitle: String,
    accentColor: Color,
    showSearch: Boolean,
    searchVisible: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA)
                )
            }
            if (showSearch) {
                IconButton(onClick = onSearchToggle) {
                    Icon(
                        imageVector = if (searchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Cari",
                        tint = if (searchVisible) accentColor else Color(0xFFD4D4D8)
                    )
                }
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Pindai Ulang",
                    tint = Color(0xFFD4D4D8)
                )
            }
        }

        AnimatedVisibility(visible = searchVisible && showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari judul, artis, album...", color = Color(0xFF71717A)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = accentColor,
                    focusedContainerColor = Color(0xFF111115),
                    unfocusedContainerColor = Color(0xFF111115)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun SongsTab(
    songs: List<SongItem>,
    currentSongId: Long?,
    isPlaying: Boolean,
    sortMode: SortMode,
    accentColor: Color,
    onSortChange: (SortMode) -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onSongClick: (Int) -> Unit,
    onAddToPlaylist: (SongItem) -> Unit,
    onSwapSong: (SongItem) -> Unit,
    onEditSong: (SongItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                ActionChipButton(
                    label = "Putar",
                    icon = Icons.Rounded.PlayArrow,
                    containerColor = accentColor,
                    contentColor = Color.Black,
                    onClick = onPlayAll
                )
            }
            item {
                ActionChipButton(
                    label = "Acak",
                    icon = Icons.Rounded.Shuffle,
                    containerColor = Color(0xFF18181E),
                    contentColor = Color.White,
                    borderColor = Color(0xFF2C2C35),
                    onClick = onShuffleAll
                )
            }
            items(SortMode.entries) { mode ->
                val active = mode == sortMode
                ActionChipButton(
                    label = mode.label,
                    icon = null,
                    containerColor = if (active) accentColor.copy(alpha = 0.18f) else Color(0xFF111115),
                    contentColor = if (active) accentColor else Color(0xFFA1A1AA),
                    borderColor = if (active) accentColor.copy(alpha = 0.5f) else Color(0xFF27272A),
                    onClick = { onSortChange(mode) }
                )
            }
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada lagu terdeteksi.\nPastikan file musik ada di memori HP dan folder tidak disembunyikan.",
                    color = Color(0xFF71717A),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(songs, key = { _, item -> item.id }) { index, song ->
                    var menuExpanded by remember { mutableStateOf(false) }

                    SongRow(
                        song = song,
                        isCurrent = song.id == currentSongId,
                        isPlaying = isPlaying && song.id == currentSongId,
                        accentColor = accentColor,
                        onClick = { onSongClick(index) },
                        onLongClick = { onEditSong(song) },
                        trailingContent = {
                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "Opsi Lagu",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    modifier = Modifier.background(Color(0xFF18181E))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Tambah ke Playlist", color = Color.White, fontSize = 13.sp) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.PlaylistAdd,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onAddToPlaylist(song)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Tukar Judul ↔ Artis", color = Color.White, fontSize = 13.sp) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.SwapVert,
                                                contentDescription = null,
                                                tint = Color(0xFFD4D4D8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onSwapSong(song)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Edit Info Lagu", color = Color.White, fontSize = 13.sp) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = Color(0xFFD4D4D8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onEditSong(song)
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    icon: ImageVector?,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun AlbumArtThumb(
    uri: Uri?,
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 12
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF18181E))
            .border(1.dp, Color(0xFF2C2C35), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = accentColor.copy(alpha = 0.7f),
            modifier = Modifier.size(22.dp)
        )
        if (uri != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(uri)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SongRow(
    song: SongItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit
) {
    val rowShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(
                if (isCurrent) accentColor.copy(alpha = 0.12f)
                else Color(0xFF101014).copy(alpha = 0.78f)
            )
            .border(
                width = 1.dp,
                color = if (isCurrent) accentColor.copy(alpha = 0.45f) else Color(0xFF1F1F26),
                shape = rowShape
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtThumb(
            uri = song.albumArtUri,
            accentColor = accentColor,
            modifier = Modifier.size(46.dp),
            cornerRadius = 10
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isPlaying) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .size(14.dp)
                            .padding(end = 4.dp)
                    )
                }
                Text(
                    text = song.title,
                    fontSize = 14.sp,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isCurrent) accentColor else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = song.artist,
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• ${song.format} • ${formatDuration(song.durationMs)}",
                    fontSize = 11.sp,
                    color = Color(0xFF71717A),
                    maxLines = 1
                )
            }
        }
        trailingContent()
    }
}

@Composable
private fun PlaylistsTab(
    playlists: List<PlaylistItem>,
    accentColor: Color,
    onCreateClick: () -> Unit,
    onPlaylistClick: (PlaylistItem) -> Unit,
    onPlayPlaylist: (PlaylistItem) -> Unit,
    onDeletePlaylist: (PlaylistItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onCreateClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Playlist Baru", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (playlists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada playlist.\nBuat playlist baru dan tambahkan lagu favorit kamu.",
                    color = Color(0xFF71717A),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(playlists, key = { it.id }) { pl ->
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Color(0xFF121217).copy(alpha = 0.88f))
                            .border(1.dp, Color(0xFF27272A), shape)
                            .clickable { onPlaylistClick(pl) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlaylistCover(
                            playlist = pl,
                            accentColor = accentColor,
                            modifier = Modifier.size(64.dp),
                            cornerRadius = 14.dp,
                            iconSize = 30.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pl.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${pl.songIds.size} lagu",
                                fontSize = 12.sp,
                                color = Color(0xFFA1A1AA)
                            )
                        }
                        IconButton(onClick = { onPlayPlaylist(pl) }) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Putar Playlist",
                                tint = accentColor
                            )
                        }
                        IconButton(onClick = { onDeletePlaylist(pl) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Hapus",
                                tint = Color(0xFF71717A)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistCover(
    playlist: PlaylistItem,
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    iconSize: Dp = 26.dp,
    borderWidth: Dp = 1.dp
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF1A1A22))
            .border(borderWidth, accentColor.copy(alpha = 0.4f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(iconSize)
        )
        if (!playlist.customImageUri.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(playlist.customImageUri))
                    .crossfade(true)
                    .build(),
                contentDescription = playlist.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        }
    }
}

@Composable
private fun PlaylistDetailView(
    playlist: PlaylistItem,
    songs: List<SongItem>,
    currentSongId: Long?,
    isPlaying: Boolean,
    accentColor: Color,
    onBack: () -> Unit,
    onEditPlaylist: () -> Unit,
    onPlaySong: (List<SongItem>, Int) -> Unit,
    onLongClickSong: (SongItem) -> Unit,
    onPlayAll: (List<SongItem>) -> Unit,
    onRemoveSong: (index: Int, song: SongItem) -> Unit,
    onDeletePlaylist: () -> Unit
) {
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        label = "playlistTopFade"
    )
    val bottomFadeAlpha by animateFloatAsState(
        targetValue = if (listState.canScrollForward) 1f else 0f,
        label = "playlistBottomFade"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Action Bar (Kembali, Edit, Hapus)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Kembali",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEditPlaylist) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit Playlist",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onDeletePlaylist) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus Playlist",
                        tint = Color(0xFFA1A1AA)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        if (size.height > 0f && (topFadeAlpha > 0.01f || bottomFadeAlpha > 0.01f)) {
                            val topFadeStop = (36.dp.toPx() / size.height).coerceIn(0f, 0.25f)
                            val bottomFadeStart = (1f - (22.dp.toPx() / size.height)).coerceIn(0.75f, 1f)
                            val topColor = Color.Black.copy(alpha = 1f - topFadeAlpha)
                            val bottomColor = Color.Black.copy(alpha = 1f - bottomFadeAlpha)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to topColor,
                                    topFadeStop to Color.Black,
                                    bottomFadeStart to Color.Black,
                                    1f to bottomColor
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    },
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Hero Header bersih (edit playlist hanya lewat ikon pensil di kanan atas)
                item(key = "playlist_hero_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlaylistCover(
                            playlist = playlist,
                            accentColor = accentColor,
                            modifier = Modifier.size(204.dp),
                            cornerRadius = 22.dp,
                            iconSize = 74.dp,
                            borderWidth = 1.5.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = playlist.name,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${songs.size} lagu",
                            fontSize = 12.sp,
                            color = Color(0xFFA1A1AA),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { if (songs.isNotEmpty()) onPlayAll(songs) },
                            enabled = songs.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.Black,
                                disabledContainerColor = Color(0xFF27272A),
                                disabledContentColor = Color(0xFF71717A)
                            ),
                            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Putar", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                if (songs.isEmpty()) {
                    item(key = "playlist_empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Playlist masih kosong.\nTambahkan lagu dari tab Lagu lewat menu ⋮.",
                                color = Color(0xFF71717A),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(songs, key = { index, item -> "${item.id}_$index" }) { index, song ->
                        SongRow(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isPlaying = isPlaying && song.id == currentSongId,
                            accentColor = accentColor,
                            onClick = { onPlaySong(songs, index) },
                            onLongClick = { onLongClickSong(song) },
                            trailingContent = {
                                IconButton(onClick = { onRemoveSong(index, song) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus dari Playlist",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoldersTab(
    folders: List<Pair<String, List<SongItem>>>,
    hiddenFolders: Set<String>,
    accentColor: Color,
    onToggleFolder: (String) -> Unit
) {
    if (folders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tidak ada folder audio ditemukan.",
                color = Color(0xFF71717A),
                fontSize = 14.sp
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Matikan sakelar untuk menyembunyikan audio dari folder tertentu (misalnya rekaman atau audio pesan).",
                color = Color(0xFFA1A1AA),
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        items(folders, key = { it.first }) { (path, itemsInFolder) ->
            val isVisible = path !in hiddenFolders
            val folderName = itemsInFolder.firstOrNull()?.folderName ?: path.substringAfterLast('/')
            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF121217).copy(alpha = 0.85f))
                    .border(
                        1.dp,
                        if (isVisible) Color(0xFF27272A) else Color(0xFF1F1F24),
                        shape
                    )
                    .clickable { onToggleFolder(path) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isVisible) Icons.Rounded.Folder else Icons.Rounded.FolderOff,
                    contentDescription = null,
                    tint = if (isVisible) accentColor else Color(0xFF52525B),
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folderName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isVisible) Color.White else Color(0xFF71717A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${itemsInFolder.size} audio • $path",
                        fontSize = 11.sp,
                        color = Color(0xFF71717A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = isVisible,
                    onCheckedChange = { onToggleFolder(path) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = Color(0xFF71717A),
                        uncheckedTrackColor = Color(0xFF1F1F24)
                    )
                )
            }
        }
    }
}

@Composable
private fun ThemeTab(
    config: ThemeConfig,
    appVersion: String,
    accentColor: Color,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onBlurChange: (Float) -> Unit,
    onDimChange: (Float) -> Unit,
    onAccentChange: (Long) -> Unit,
    onOpenCredits: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF121217).copy(alpha = 0.88f))
                    .border(1.dp, Color(0xFF27272A), cardShape)
                    .padding(16.dp)
            ) {
