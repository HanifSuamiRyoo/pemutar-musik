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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.window.Dialog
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
// App Links & Helpers
// =========================

private object AppLinks {
    const val GITHUB_PROFILE = "https://github.com/HanifSuamiRyoo"
    const val GITHUB_ISSUES = "https://github.com/HanifSuamiRyoo/pemutar-musik/issues/new"
    const val SUPPORT_URL = "https://trakteer.id/wtfjjdzewsmgrjlquktv"
}

private fun getAppVersionName(context: Context): String {
    return try {
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        pkgInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }
}

private fun openExternalUrl(context: Context, url: String) {
    if (url.contains("USERNAME_KAMU")) {
        Toast.makeText(context, "Link dukungan belum diatur", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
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

private data class SongMetaOverride(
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

private val TrailingNoiseSuffixRegex = Regex(
    pattern = """\s*[-–—]\s*(?:1dhq|hq|hd|official(?:\s*(?:video|audio|mv|lyric(?:\s*video)?))?|lyrics?)$""",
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
    cleaned = TrailingNoiseSuffixRegex.replace(cleaned, "")
    cleaned = TrailingBitrateRegex.replace(cleaned, "")
    cleaned = MultiSpaceRegex.replace(cleaned, " ")
    cleaned = TrailingDashRegex.replace(cleaned, "")
    return cleaned.trim()
}

private fun splitArtistAndTitleForEdit(rawTitle: String): Pair<String, String>? {
    val separators = listOf(" - ", " – ", " — ")
    for (sep in separators) {
        val idx = rawTitle.indexOf(sep)
        if (idx > 0 && idx + sep.length < rawTitle.length) {
            val left = rawTitle.substring(0, idx).trim()
            val right = rawTitle.substring(idx + sep.length).trim()
            if (left.isNotEmpty() && right.isNotEmpty()) {
                return left to right
            }
        }
    }
    return null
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
        val split = splitArtistAndTitleForEdit(cleanedTitle)
        if (split != null) {
            return split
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
    private const val KEY_WALLPAPER_URI = "wallpaper_uri"
    private const val KEY_BLUR_DP = "blur_dp"
    private const val KEY_DIM_ALPHA = "dim_alpha"
    private const val KEY_ACCENT_HEX = "accent_hex"
    private const val KEY_SONG_OVERRIDES = "song_meta_overrides_json"
    private const val KEY_GLASS_MODE = "glass_mode"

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

    fun loadSongOverrides(context: Context): Map<Long, SongMetaOverride> {
        val raw = prefs(context).getString(KEY_SONG_OVERRIDES, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<Long, SongMetaOverride>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val songId = key.toLongOrNull() ?: continue
                val item = obj.optJSONObject(key) ?: continue
                val title = item.optString("title", "").trim()
                val artist = item.optString("artist", "").trim()
                if (title.isNotEmpty() || artist.isNotEmpty()) {
                    result[songId] = SongMetaOverride(title = title, artist = artist)
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveSongOverrides(context: Context, overrides: Map<Long, SongMetaOverride>) {
        val obj = JSONObject()
        overrides.forEach { (id, meta) ->
            val item = JSONObject()
            item.put("title", meta.title)
            item.put("artist", meta.artist)
            obj.put(id.toString(), item)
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

    fun loadGlassMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GLASS_MODE, true)

    fun saveGlassMode(context: Context, isGlass: Boolean) {
        prefs(context).edit().putBoolean(KEY_GLASS_MODE, isGlass).apply()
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
    val appVersionName = remember(context) { getAppVersionName(context) }

    var themeConfig by remember { mutableStateOf(PrefsStore.loadTheme(context)) }
    val accentColor = remember(themeConfig.accentColorHex) { Color(themeConfig.accentColorHex) }
    var isGlassMode by remember { mutableStateOf(PrefsStore.loadGlassMode(context)) }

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
        LaunchedEffect(mediaController, isPlaying, currentSongId, showNowPlaying) {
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

        // Derived data (termasuk override judul & artis dari user)
        val displaySongs = remember(allSongs, songOverrides) {
            allSongs.map { song ->
                val ov = songOverrides[song.id]
                if (ov != null) {
                    song.copy(
                        title = ov.title.ifBlank { song.title },
                        artist = ov.artist.ifBlank { song.artist }
                    )
                } else {
                    song
                }
            }
        }
        val songById = remember(displaySongs) { displaySongs.associateBy { it.id } }
        val currentSong = remember(currentSongId, songById) {
            currentSongId?.let { songById[it] }
        }

        val visibleSongs = remember(displaySongs, hiddenFolders, searchQuery, sortMode) {
            val filtered = displaySongs.filter { song ->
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

        val folderGroups = remember(displaySongs) {
            displaySongs.groupBy { it.folderPath }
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

        fun saveSongOverride(songId: Long, title: String, artist: String) {
            val updated = songOverrides.toMutableMap()
            updated[songId] = SongMetaOverride(
                title = title.trim(),
                artist = artist.trim()
            )
            songOverrides = updated
            PrefsStore.saveSongOverrides(context, updated)
        }

        fun resetSongOverride(songId: Long) {
            val updated = songOverrides.toMutableMap()
            updated.remove(songId)
            songOverrides = updated
            PrefsStore.saveSongOverrides(context, updated)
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
                            showRefresh = selectedTab != MainTab.THEME,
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
                                onEditSong = { editingSong = it },
                                onAddToPlaylist = { songForPlaylistDialog = it }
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
                                        onPlayAll = { list -> playQueue(list, 0) },
                                        onEditSong = { editingSong = it },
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
                                        isGlass = isGlassMode,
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
                                isGlass = isGlassMode,
                                onToggleFolder = { toggleFolderHidden(it) }
                            )

                            MainTab.THEME -> ThemeTab(
                                config = themeConfig,
                                isGlass = isGlassMode,
                                onGlassChange = { glass ->
                                    isGlassMode = glass
                                    PrefsStore.saveGlassMode(context, glass)
                                },
                                versionName = appVersionName,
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

                    AnimatedVisibility(
                        visible = currentSong != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        currentSong?.let { song ->
                            MiniPlayerBar(
                                song = song,
                                isGlass = isGlassMode,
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

                    FloatingCapsuleNavBar(
                        selectedTab = selectedTab,
                        isGlass = isGlassMode,
                        accentColor = accentColor,
                        onSelectTab = { tab ->
                            selectedTab = tab
                            if (tab != MainTab.PLAYLISTS) activePlaylistId = null
                        }
                    )    
                }
            }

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
                        isGlass = isGlassMode,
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
                        onEditInfo = { editingSong = song },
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
                EditSongInfoDialog(
                    song = targetSong,
                    hasOverride = targetSong.id in songOverrides,
                    accentColor = accentColor,
                    onDismiss = { editingSong = null },
                    onSave = { newTitle, newArtist ->
                        saveSongOverride(targetSong.id, newTitle, newArtist)
                        editingSong = null
                        Toast.makeText(context, "Info lagu disimpan", Toast.LENGTH_SHORT).show()
                    },
                    onReset = {
                        resetSongOverride(targetSong.id)
                        editingSong = null
                        Toast.makeText(context, "Dikembalikan ke info asli", Toast.LENGTH_SHORT).show()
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
                    versionName = appVersionName,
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
    showRefresh: Boolean = true,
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
            if (showRefresh) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Pindai Ulang",
                        tint = Color(0xFFD4D4D8)
                    )
                }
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
    onEditSong: (SongItem) -> Unit,
    onAddToPlaylist: (SongItem) -> Unit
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(songs, key = { _, item -> item.id }) { index, song ->
                    SongRow(
                        song = song,
                        isCurrent = song.id == currentSongId,
                        isPlaying = isPlaying && song.id == currentSongId,
                        accentColor = accentColor,
                        onClick = { onSongClick(index) },
                        onEditClick = { onEditSong(song) },
                        trailingIcon = Icons.Rounded.PlaylistAdd,
                        onTrailingClick = { onAddToPlaylist(song) }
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
            fontWeight = FontWeight.Medium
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

@Composable
private fun SongRow(
    song: SongItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    trailingIcon: ImageVector,
    onTrailingClick: () -> Unit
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
            .clickable(onClick = onClick)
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
        if (onEditClick != null) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit Info Lagu",
                    tint = Color(0xFF71717A),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        IconButton(
            onClick = onTrailingClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = "Aksi",
                tint = Color(0xFFA1A1AA),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PlaylistsTab(
    playlists: List<PlaylistItem>,
    accentColor: Color,
    isGlass: Boolean,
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
                            .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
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
    onPlayAll: (List<SongItem>) -> Unit,
    onEditSong: (SongItem) -> Unit,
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
                                text = "Playlist masih kosong.\nTambahkan lagu dari tab Lagu lewat ikon +.",
                                color = Color(0xFF71717A),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    itemsIndexed(songs, key = { _, item -> item.id }) { index, song ->
                        SongRow(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isPlaying = isPlaying && song.id == currentSongId,
                            accentColor = accentColor,
                            onClick = { onPlaySong(songs, index) },
                            onEditClick = { onEditSong(song) },
                            trailingIcon = Icons.Rounded.Close,
                            onTrailingClick = { onRemoveSong(index, song) }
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
    isGlass: Boolean,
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
                    .themedCard(isGlass = isGlass, cornerRadius = 14.dp, accentColor = accentColor)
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
    isGlass: Boolean,
    onGlassChange: (Boolean) -> Unit,
    versionName: String,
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
                    .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
                    .padding(16.dp)
            ) {
                Text("Gaya Tampilan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isGlass) "Mode kaca transparan ala iOS" else "Mode gelap solid yang tegas",
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA)
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlassSolidSwitch(
                    isGlass = isGlass,
                    accentColor = accentColor,
                    onToggle = onGlassChange
                )
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
                    .padding(16.dp)
            ) {
                Text("Warna Aksen", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(AccentPresets) { preset ->
                        val color = Color(preset.hex)
                        val selected = preset.hex == config.accentColorHex
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color(0xFF3F3F46),
                                        shape = CircleShape
                                    )
                                    .clickable { onAccentChange(preset.hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.name.substringBefore(' '),
                                fontSize = 10.sp,
                                color = if (selected) Color.White else Color(0xFF71717A)
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
                    .padding(16.dp)
            ) {
                Text("Wallpaper Latar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (config.wallpaperPath == null) "Mode OLED Hitam Polos" else "Wallpaper kustom aktif",
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onPickWallpaper,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pilih Foto")
                    }
                    if (config.wallpaperPath != null) {
                        OutlinedButton(
                            onClick = onClearWallpaper,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset Hitam", color = Color.White)
                        }
                    }
                }

                if (config.wallpaperPath != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Efek Blur: ${config.blurRadius.toInt()} dp",
                        fontSize = 12.sp,
                        color = Color(0xFFD4D4D8)
                    )
                    Slider(
                        value = config.blurRadius,
                        onValueChange = onBlurChange,
                        valueRange = 0f..24f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = Color(0xFF27272A)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Kegelapan Latar: ${(config.dimAlpha * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = Color(0xFFD4D4D8)
                    )
                    Slider(
                        value = config.dimAlpha,
                        onValueChange = onDimChange,
                        valueRange = 0.25f..0.92f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = Color(0xFF27272A)
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
                    .clickable(onClick = onOpenCredits)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kredit Aplikasi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "Hanif & Abyy • Versi $versionName",
                        fontSize = 12.sp,
                        color = Color(0xFFA1A1AA)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    song: SongItem,
    isGlass: Boolean,
    isPlaying: Boolean,
    progress: Float,
    accentColor: Color,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(shape)
            .themedCard(isGlass = isGlass, cornerRadius = 16.dp, accentColor = accentColor)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtThumb(
                uri = song.albumArtUri,
                accentColor = accentColor,
                modifier = Modifier.size(42.dp),
                cornerRadius = 10
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    fontSize = 11.sp,
                    color = Color(0xFFA1A1AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onPlayPause) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Putar/Jeda",
                    tint = accentColor
                )
            }
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Berikutnya",
                    tint = Color.White
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color(0xFF27272A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun NowPlayingOverlay(
    song: SongItem,
    isGlass: Boolean,
    wallpaperPath: String?,
    blurRadius: Float,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    sleepRemainingMs: Long,
    accentColor: Color,
    onDismiss: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenPlaylistPicker: () -> Unit,
    onEditInfo: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenCredits: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var showLyrics by remember { mutableStateOf(false) }
    var showLyricsEditor by remember(song.id) { mutableStateOf(false) }
    var rawLrc by remember(song.id) { mutableStateOf("") }

    LaunchedEffect(song.id) {
        rawLrc = withContext(Dispatchers.IO) {
            LyricsStore.load(context, song.id).orEmpty()
        }
    }

    BackHandler(enabled = showLyrics && !showLyricsEditor) {
        showLyrics = false
    }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val sliderValue = if (isDraggingSlider) {
        dragFraction
    } else {
        (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }

    val artworkShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        val backdropUri = song.albumArtUri ?: wallpaperPath?.let { Uri.parse(it) }
        if (backdropUri != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(backdropUri)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blurRadius.coerceAtLeast(14f).dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Black.copy(alpha = 0.85f),
                            Color(0xFF050507).copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Tutup",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SEDANG DIPUTAR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = if (sleepRemainingMs > 0L) {
                            "${song.format} • Tidur ${formatRemaining(sleepRemainingMs)}"
                        } else {
                            song.format
                        },
                        fontSize = 11.sp,
                        color = Color(0xFFA1A1AA)
                    )
                }

                IconButton(onClick = onOpenCredits) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Kredit",
                        tint = Color(0xFFD4D4D8)
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (showLyrics) {
                    SyncedLyricsView(
                        isGlass = isGlass,
                        rawLrc = rawLrc,
                        positionMs = positionMs,
                        accentColor = accentColor,
                        onSeek = onSeek,
                        onImportLrc = { imported ->
                            val targetSongId = song.id
                            rawLrc = imported
                            scope.launch(Dispatchers.IO) {
                                LyricsStore.save(context, targetSongId, imported)
                            }
                        },
                        onEditClick = { showLyricsEditor = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val maxW = maxWidth * 0.84f
                    val maxH = maxHeight * 0.92f
                    val artSize = if (maxW < maxH) maxW else maxH

                    Box(
                        modifier = Modifier
                            .size(artSize)
                            .clip(artworkShape)
                            .background(Color(0xFF141419))
                            .border(1.5.dp, Color(0xFF3A3A46), artworkShape)
                            .clickable { showLyrics = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.65f),
                            modifier = Modifier.size(92.dp)
                        )
                        if (song.albumArtUri != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(song.albumArtUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(artworkShape)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${song.artist} • ${song.album}",
                        fontSize = 14.sp,
                        color = Color(0xFFA1A1AA),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .themedCard(
                            isGlass = isGlass,
                            cornerRadius = 14.dp,
                            accentColor = accentColor,
                            isActive = showLyrics
                        )
                        .clickable { showLyrics = !showLyrics },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showLyrics) Icons.Rounded.Album else Icons.Rounded.MusicNote,
                        contentDescription = if (showLyrics) "Tampilkan Cover" else "Tampilkan Lirik",
                        tint = if (showLyrics) accentColor else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Slider(
                value = sliderValue,
                onValueChange = { fraction ->
                    isDraggingSlider = true
                    dragFraction = fraction
                },
                onValueChangeFinished = {
                    val target = (dragFraction * safeDuration).toLong()
                    isDraggingSlider = false
                    onSeek(target)
                },
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = Color(0xFF2E2E38)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val displayedPos = if (isDraggingSlider) {
                    (dragFraction * safeDuration).toLong()
                } else {
                    positionMs
                }
                Text(
                    text = formatDuration(displayedPos),
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA)
                )
                Text(
                    text = formatDuration(safeDuration),
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Acak",
                        tint = if (shuffleEnabled) accentColor else Color(0xFF71717A),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Sebelumnya",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Putar/Jeda",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Berikutnya",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = onCycleRepeat) {
                    val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Ulangi",
                        tint = if (repeatMode == Player.REPEAT_MODE_OFF) Color(0xFF71717A) else accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActionChipButton(
                    label = "Playlist",
                    icon = Icons.Rounded.PlaylistAdd,
                    containerColor = Color(0xFF18181E),
                    contentColor = Color.White,
                    borderColor = Color(0xFF2C2C35),
                    onClick = onOpenPlaylistPicker
                )
                ActionChipButton(
                    label = "Edit",
                    icon = Icons.Rounded.Edit,
                    containerColor = Color(0xFF18181E),
                    contentColor = Color.White,
                    borderColor = Color(0xFF2C2C35),
                    onClick = onEditInfo
                )
                ActionChipButton(
                    label = if (sleepRemainingMs > 0L) formatRemaining(sleepRemainingMs) else "Timer",
                    icon = Icons.Rounded.Timer,
                    containerColor = if (sleepRemainingMs > 0L) accentColor.copy(alpha = 0.2f) else Color(0xFF18181E),
                    contentColor = if (sleepRemainingMs > 0L) accentColor else Color.White,
                    borderColor = if (sleepRemainingMs > 0L) accentColor.copy(alpha = 0.5f) else Color(0xFF2C2C35),
                    onClick = onOpenSleepTimer
                )
            }
        }

        if (showLyricsEditor) {
            LyricsEditorDialog(
                title = song.title,
                initialRawLrc = rawLrc,
                currentPositionMs = positionMs,
                isGlass = isGlass,
                accentColor = accentColor,
                onDismiss = { showLyricsEditor = false },
                onSave = { finalText ->
                    val targetSongId = song.id
                    val trimmed = finalText.trim()
                    rawLrc = trimmed
                    showLyricsEditor = false
                    scope.launch(Dispatchers.IO) {
                        LyricsStore.save(context, targetSongId, trimmed)
                    }
                    Toast.makeText(
                        context,
                        if (trimmed.isBlank()) "Lirik dihapus" else "Lirik disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

// =========================
// Dialogs
// =========================

@Composable
private fun EditSongInfoDialog(
    song: SongItem,
    hasOverride: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String) -> Unit,
    onReset: () -> Unit
) {
    var title by remember(song.id, song.title) { mutableStateOf(song.title) }
    var artist by remember(song.id, song.artist) { mutableStateOf(song.artist) }
    val splitPreview = remember(title) { splitArtistAndTitleForEdit(title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14141A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFD4D4D8),
        title = { Text("Edit Info Lagu", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Lagu") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF3F3F46),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artis") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF3F3F46),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val tmp = title
                            title = artist
                            artist = tmp
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("⇄ Tukar", color = accentColor, fontSize = 12.sp, maxLines = 1)
                    }

                    if (splitPreview != null) {
                        OutlinedButton(
                            onClick = {
                                artist = splitPreview.first
                                title = splitPreview.second
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text("✂ Pecah", color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
                if (hasOverride) {
                    TextButton(
                        onClick = onReset,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Reset ke info asli file", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color(0xFFA1A1AA))
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && artist.isNotBlank(),
                onClick = { onSave(title, artist) }
            ) {
                Text(
                    text = "Simpan",
                    color = if (title.isNotBlank() && artist.isNotBlank()) accentColor else Color(0xFF52525B)
                )
            }
        }
    )
}

@Composable
private fun PlaylistEditorDialog(
    initialPlaylist: PlaylistItem?,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (name: String, customUri: String?) -> Unit
) {
    val context = LocalContext.current
    val isEditMode = initialPlaylist != null
    var name by remember(initialPlaylist?.id) { mutableStateOf(initialPlaylist?.name ?: "") }
    var customImageUri by remember(initialPlaylist?.id) {
        mutableStateOf(initialPlaylist?.customImageUri)
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            takePersistableReadPermission(context, uri)
            customImageUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14141A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFD4D4D8),
        title = {
            Text(
                text = if (isEditMode) "Edit Playlist" else "Buat Playlist Baru",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A1A22))
                            .border(1.5.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable { imagePicker.launch(arrayOf("image/*")) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(48.dp)
                        )
                        if (!customImageUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(Uri.parse(customImageUri))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Preview Cover Playlist",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { customImageUri = null }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus Foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Pilih Foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama playlist") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF3F3F46),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave(name, customImageUri) }
            ) {
                Text(
                    text = if (isEditMode) "Simpan Perubahan" else "Simpan",
                    color = if (name.isNotBlank()) accentColor else Color(0xFF52525B)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color(0xFFA1A1AA))
            }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    song: SongItem,
    playlists: List<PlaylistItem>,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSelectPlaylist: (PlaylistItem) -> Unit,
    onCreateNew: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14141A),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFD4D4D8),
        title = {
            Text(
                text = "Tambah ke Playlist",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = song.title,
                    fontSize = 13.sp,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (playlists.isEmpty()) {
                    Text(
                        text = "Belum ada playlist. Buat satu dulu yuk!",
                        fontSize = 13.sp,
                        color = Color(0xFFA1A1AA)
                    )
                } else {
                    playlists.forEach { pl ->
                        val shape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(Color(0xFF1C1C24))
                                .border(1.dp, Color(0xFF2E2E38), shape)
                                .clickable { onSelectPlaylist(pl) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlaylistCover(
                                playlist = pl,
                                accentColor = accentColor,
                                modifier = Modifier.size(34.dp),
                                cornerRadius = 8.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = pl.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (song.id in pl.songIds) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Sudah ada",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCreateNew) {
                Text("Playlist Baru", color = accentColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Color(0xFFA1A1AA))
            }
        }
    )
}

@Composable
private fun SleepTimerDialog(
    remainingMs: Long,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSelectMinutes: (Int) -> Unit
) {
    val options = listOf(0 to "Matikan", 10 to "10 menit", 15 to "15 menit", 30 to "30 menit", 45 to "45 menit", 60 to "60 menit")
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF14141A),
        titleContentColor = Color.White,
        title = { Text("Timer Tidur", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (remainingMs > 0L) {
                    Text(
                        text = "Sisa waktu: ${formatRemaining(remainingMs)}",
                        color = accentColor,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                options.forEach { (minutes, label) ->
                    val shape = RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Color(0xFF1C1C24))
                            .clickable { onSelectMinutes(minutes) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = Color(0xFFA1A1AA))
            }
        }
    )
}

@Composable
private fun CreditsDialog(
    versionName: String,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var versionTaps by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF111116),
            border = BorderStroke(1.dp, Color(0xFF27272A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Kredit Aplikasi",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CreatorCreditItem(
                        resId = R.drawable.avatar_hanif,
                        name = "Hanif",
                        role = "Creator",
                        accentColor = accentColor,
                        onClick = { openExternalUrl(context, AppLinks.GITHUB_PROFILE) }
                    )
                    CreatorCreditItem(
                        resId = R.drawable.avatar_abyy,
                        name = "Abyy",
                        role = "Partner Dev",
                        accentColor = accentColor,
                       onClick = {
    val pesan = listOf(
        "Hayo ngapain nyentuh-nyentuh? Malu tau ditap-tap terus 😳💙",
        "Jangan cuma di-tap, tombol Dukung di bawah juga boleh di-tap lho~ 🍧😉",
        "Selamat menikmati lagu favoritmu! ✨🎵"
    ).random()
    Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
}
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF191921),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            versionTaps++
                            if (versionTaps >= 5) {
                                versionTaps = 0
                                Toast.makeText(
                                    context,
                                    "Easter egg ketemu! Dibuat sepenuh hati oleh Hanif × Abyy 🤫💋",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Pemutar Musik Offline",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Versi $versionName",
                            color = Color(0xFFA1A1AA),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, AppLinks.SUPPORT_URL) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text("🍧 Dukung", color = accentColor, fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, AppLinks.GITHUB_ISSUES) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text("🐞 Lapor Bug", color = Color(0xFFE4E4E7), fontSize = 12.sp, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Tutup", color = accentColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorCreditItem(
    resId: Int,
    name: String,
    role: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Foto $name",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .border(2.dp, accentColor, CircleShape)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(name, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
        Text(role, color = Color(0xFFA1A1AA), fontSize = 11.sp)
    }
}
