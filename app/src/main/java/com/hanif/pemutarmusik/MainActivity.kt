package com.hanif.pemutarmusik

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF0E1117),
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                PemutarMusikApp()
            }
        }
    }
}

private val accentPresets = listOf(
    "Biru" to 0xFF60A5FAL,
    "Putih" to 0xFFE5E7EBL,
    "Ungu" to 0xFFA78BFAL,
    "Hijau" to 0xFF34D399L,
    "Merah Muda" to 0xFFFB7185L,
    "Oranye" to 0xFFFBBF24L
)

private val playlistIconOptions = listOf(
    "music" to "Musik",
    "favorite" to "Favorit",
    "star" to "Bintang",
    "headphones" to "Headphone",
    "album" to "Album",
    "bolt" to "Energi",
    "graphic" to "Santai"
)

private fun hasAudioPermission(context: Context): Boolean {
    val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

private fun playlistIconForKey(key: String): ImageVector {
    return when (key) {
        "favorite" -> Icons.Rounded.Favorite
        "star" -> Icons.Rounded.Star
        "headphones" -> Icons.Rounded.Headphones
        "album" -> Icons.Rounded.Album
        "bolt" -> Icons.Rounded.Bolt
        "graphic" -> Icons.Rounded.GraphicEq
        else -> Icons.Rounded.MusicNote
    }
}

@Composable
private fun PemutarMusikApp() {
    val context = LocalContext.current
    val storage = remember { AppStorage(context) }
    val scope = rememberCoroutineScope()

    var themeConfig by remember { mutableStateOf(storage.loadThemeConfig()) }
    var playlists by remember { mutableStateOf(storage.loadPlaylists()) }
    var allSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var audioGranted by remember { mutableStateOf(hasAudioPermission(context)) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var openedPlaylistId by remember { mutableStateOf<String?>(null) }
    var showNowPlaying by remember { mutableStateOf(false) }

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var deletingPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var songForPlaylist by remember { mutableStateOf<Song?>(null) }
    var pendingIconPlaylistId by remember { mutableStateOf<String?>(null) }

    var controller by remember { mutableStateOf<MediaController?>(null) }
    var currentSongId by remember { mutableStateOf<Long?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    val accent = Color(themeConfig.accentColorHex)

    val updateTheme: (ThemeConfig) -> Unit = { updated ->
        themeConfig = updated
        storage.saveThemeConfig(updated)
    }

    val updatePlaylists: (List<Playlist>) -> Unit = { updated ->
        playlists = updated
        storage.savePlaylists(updated)
    }

    val rescanSongs: () -> Unit = {
        if (hasAudioPermission(context)) {
            scope.launch {
                isScanning = true
                val scanned = withContext(Dispatchers.IO) {
                    MusicScanner.scanAllSongs(context)
                }
                allSongs = scanned
                isScanning = false
            }
        }
    }

    val requiredPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = hasAudioPermission(context)
        audioGranted = granted
        if (granted) rescanSongs()
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val oldPath = themeConfig.wallpaperPath
            val saved = storage.saveImageFromUri(uri, "wallpaper_${System.currentTimeMillis()}.jpg")
            if (saved != null) {
                storage.deleteFileIfExists(oldPath)
                updateTheme(themeConfig.copy(wallpaperPath = saved))
            }
        }
    }

    val hanifPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val oldPath = themeConfig.hanifPhotoPath
            val saved = storage.saveImageFromUri(uri, "avatar_hanif_${System.currentTimeMillis()}.jpg")
            if (saved != null) {
                storage.deleteFileIfExists(oldPath)
                updateTheme(themeConfig.copy(hanifPhotoPath = saved))
            }
        }
    }

    val abyyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val oldPath = themeConfig.abyyPhotoPath
            val saved = storage.saveImageFromUri(uri, "avatar_abyy_${System.currentTimeMillis()}.jpg")
            if (saved != null) {
                storage.deleteFileIfExists(oldPath)
                updateTheme(themeConfig.copy(abyyPhotoPath = saved))
            }
        }
    }

    val playlistIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val targetId = pendingIconPlaylistId
        pendingIconPlaylistId = null
        if (uri != null && targetId != null) {
            val target = playlists.find { it.id == targetId }
            val oldPath = target?.customIconPath
            val saved = storage.saveImageFromUri(
                uri,
                "playlist_${targetId}_${System.currentTimeMillis()}.jpg"
            )
            if (saved != null) {
                storage.deleteFileIfExists(oldPath)
                updatePlaylists(
                    playlists.map { p ->
                        if (p.id == targetId) p.copy(customIconPath = saved) else p
                    }
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (audioGranted) {
            rescanSongs()
        }
    }

    DisposableEffect(context) {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        var listenerRef: Player.Listener? = null
        future.addListener(
            {
                try {
                    val mc = future.get()
                    controller = mc
                    currentSongId = mc.currentMediaItem?.mediaId?.toLongOrNull()
                    isPlaying = mc.isPlaying
                    shuffleEnabled = mc.shuffleModeEnabled
                    repeatMode = mc.repeatMode
                    positionMs = mc.currentPosition.coerceAtLeast(0L)
                    durationMs = mc.duration.takeIf { it > 0L } ?: 0L

                    val listener = object : Player.Listener {
                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            currentSongId = mediaItem?.mediaId?.toLongOrNull()
                            positionMs = mc.currentPosition.coerceAtLeast(0L)
                            durationMs = mc.duration.takeIf { it > 0L } ?: 0L
                        }

                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlaying = playing
                        }

                        override fun onShuffleModeEnabledChanged(enabled: Boolean) {
                            shuffleEnabled = enabled
                        }

                        override fun onRepeatModeChanged(mode: Int) {
                            repeatMode = mode
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            durationMs = mc.duration.takeIf { it > 0L } ?: 0L
                        }
                    }
                    listenerRef = listener
                    mc.addListener(listener)
                } catch (_: Exception) {
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            listenerRef?.let { controller?.removeListener(it) }
            MediaController.releaseFuture(future)
            controller = null
        }
    }

    LaunchedEffect(controller, isPlaying) {
        while (controller != null && isPlaying) {
            val mc = controller ?: break
            positionMs = mc.currentPosition.coerceAtLeast(0L)
            val d = mc.duration
            if (d > 0L) durationMs = d
            delay(500L)
        }
    }

    val playQueue: (List<Song>, Int) -> Unit = { queue, startIndex ->
        val mc = controller
        if (mc != null && queue.isNotEmpty() && startIndex in queue.indices) {
            val items = queue.map { song ->
                MediaItem.Builder()
                    .setMediaId(song.id.toString())
                    .setUri(song.contentUri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(song.title)
                            .setArtist(song.artist)
                            .setAlbumTitle(song.album)
                            .setArtworkUri(Uri.parse(song.albumArtUri))
                            .build()
                    )
                    .build()
            }
            mc.setMediaItems(items, startIndex, 0L)
            mc.prepare()
            mc.play()
            currentSongId = queue[startIndex].id
            positionMs = 0L
            durationMs = queue[startIndex].durationMs
        }
    }

    val togglePlayPause: () -> Unit = {
        val mc = controller
        if (mc != null) {
            if (mc.isPlaying) mc.pause() else mc.play()
        }
    }

    val visibleSongs = remember(allSongs, themeConfig.excludedFolders) {
        allSongs.filterNot { it.folder in themeConfig.excludedFolders }
    }

    val filteredSongs = remember(visibleSongs, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            visibleSongs
        } else {
            visibleSongs.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true) ||
                    it.album.contains(q, ignoreCase = true) ||
                    it.folder.contains(q, ignoreCase = true)
            }
        }
    }

    val discoveredFolders = remember(allSongs) {
        (allSongs.map { it.folder } + ThemeConfig.defaultExcludedFolders).distinct().sorted()
    }

    val currentSong = remember(allSongs, currentSongId) {
        allSongs.find { it.id == currentSongId }
    }

    val openedPlaylist = remember(playlists, openedPlaylistId) {
        playlists.find { it.id == openedPlaylistId }
    }

    val wallpaperPath = themeConfig.wallpaperPath

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (wallpaperPath != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(wallpaperPath))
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
                    .background(Color.Black.copy(alpha = themeConfig.dimAlpha.coerceIn(0.2f, 0.96f)))
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (currentSong != null) {
                        MiniPlayerBar(
                            song = currentSong,
                            isPlaying = isPlaying,
                            accent = accent,
                            onOpen = { showNowPlaying = true },
                            onTogglePlay = togglePlayPause,
                            onNext = { controller?.seekToNext() }
                        )
                    }
                    NavigationBar(
                        containerColor = Color.Black.copy(alpha = 0.92f),
                        tonalElevation = 0.dp
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accent,
                            selectedTextColor = accent,
                            indicatorColor = accent.copy(alpha = 0.18f),
                            unselectedIconColor = Color.White.copy(alpha = 0.5f),
                            unselectedTextColor = Color.White.copy(alpha = 0.5f)
                        )
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                openedPlaylistId = null
                            },
                            icon = { Icon(Icons.Rounded.MusicNote, contentDescription = "Lagu") },
                            label = { Text("Lagu") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = "Playlist") },
                            label = { Text("Playlist") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                openedPlaylistId = null
                            },
                            icon = { Icon(Icons.Rounded.Palette, contentDescription = "Tampilan") },
                            label = { Text("Tampilan") },
                            colors = navColors
                        )
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == 1 && openedPlaylist == null) {
                    FloatingActionButton(
                        onClick = { showCreatePlaylistDialog = true },
                        containerColor = accent,
                        contentColor = Color.Black,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Buat Playlist")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> SongsTab(
                        audioGranted = audioGranted,
                        isScanning = isScanning,
                        songs = filteredSongs,
                        totalVisibleCount = visibleSongs.size,
                        searchQuery = searchQuery,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        accent = accent,
                        themeConfig = themeConfig,
                        onRequestPermission = { permissionLauncher.launch(requiredPermissions) },
                        onSearchChange = { searchQuery = it },
                        onRefresh = rescanSongs,
                        onPlaySong = { index -> playQueue(filteredSongs, index) },
                        onShufflePlay = {
                            val mc = controller
                            if (mc != null && filteredSongs.isNotEmpty()) {
                                mc.shuffleModeEnabled = true
                                playQueue(filteredSongs, filteredSongs.indices.random())
                            }
                        },
                        onAddToPlaylist = { songForPlaylist = it },
                        onOpenAppearance = { selectedTab = 2 }
                    )

                    1 -> {
                        val activePl = openedPlaylist
                        if (activePl == null) {
                            PlaylistsTab(
                                playlists = playlists,
                                allSongs = allSongs,
                                accent = accent,
                                onOpenPlaylist = { openedPlaylistId = it.id },
                                onEditPlaylist = { editingPlaylist = it },
                                onPickCustomIcon = {
                                    pendingIconPlaylistId = it.id
                                    playlistIconPicker.launch("image/*")
                                },
                                onDeletePlaylist = { deletingPlaylist = it }
                            )
                        } else {
                            val plSongs = activePl.songIds.mapNotNull { id ->
                                allSongs.find { it.id == id }
                            }
                            PlaylistDetailView(
                                playlist = activePl,
                                songs = plSongs,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                accent = accent,
                                onBack = { openedPlaylistId = null },
                                onPlaySong = { index -> playQueue(plSongs, index) },
                                onShufflePlay = {
                                    val mc = controller
                                    if (mc != null && plSongs.isNotEmpty()) {
                                        mc.shuffleModeEnabled = true
                                        playQueue(plSongs, plSongs.indices.random())
                                    }
                                },
                                onRemoveSong = { song ->
                                    updatePlaylists(
                                        playlists.map { p ->
                                            if (p.id == activePl.id) {
                                                p.copy(songIds = p.songIds.filterNot { it == song.id })
                                            } else {
                                                p
                                            }
                                        }
                                    )
                                },
                                onPickCustomIcon = {
                                    pendingIconPlaylistId = activePl.id
                                    playlistIconPicker.launch("image/*")
                                }
                            )
                        }
                    }

                    2 -> SettingsTab(
                        themeConfig = themeConfig,
                        discoveredFolders = discoveredFolders,
                        allSongs = allSongs,
                        accent = accent,
                        onChangeHanifPhoto = { hanifPhotoPicker.launch("image/*") },
                        onResetHanifPhoto = {
                            storage.deleteFileIfExists(themeConfig.hanifPhotoPath)
                            updateTheme(themeConfig.copy(hanifPhotoPath = null))
                        },
                        onChangeAbyyPhoto = { abyyPhotoPicker.launch("image/*") },
                        onResetAbyyPhoto = {
                            storage.deleteFileIfExists(themeConfig.abyyPhotoPath)
                            updateTheme(themeConfig.copy(abyyPhotoPath = null))
                        },
                        onPickWallpaper = { wallpaperPicker.launch("image/*") },
                        onClearWallpaper = {
                            storage.deleteFileIfExists(themeConfig.wallpaperPath)
                            updateTheme(themeConfig.copy(wallpaperPath = null))
                        },
                        onDimChange = { updateTheme(themeConfig.copy(dimAlpha = it)) },
                        onBlurChange = { updateTheme(themeConfig.copy(blurRadius = it)) },
                        onAccentChange = { updateTheme(themeConfig.copy(accentColorHex = it)) },
                        onToggleFolder = { folder, isVisible ->
                            val updatedExcluded = if (isVisible) {
                                themeConfig.excludedFolders - folder
                            } else {
                                themeConfig.excludedFolders + folder
                            }
                            updateTheme(themeConfig.copy(excludedFolders = updatedExcluded))
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showNowPlaying && currentSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            val song = currentSong
            if (song != null) {
                NowPlayingOverlay(
                    song = song,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = if (durationMs > 0L) durationMs else song.durationMs,
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    accent = accent,
                    themeConfig = themeConfig,
                    onClose = { showNowPlaying = false },
                    onSeekTo = { target ->
                        controller?.seekTo(target)
                        positionMs = target
                    },
                    onTogglePlay = togglePlayPause,
                    onPrevious = { controller?.seekToPrevious() },
                    onNext = { controller?.seekToNext() },
                    onToggleShuffle = {
                        controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
                    },
                    onCycleRepeat = {
                        controller?.let {
                            it.repeatMode = when (it.repeatMode) {
                                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                else -> Player.REPEAT_MODE_OFF
                            }
                        }
                    },
                    onAddToPlaylist = { songForPlaylist = song }
                )
            }
        }

        if (showCreatePlaylistDialog) {
            CreateOrEditPlaylistDialog(
                title = "Playlist Baru",
                initialName = "",
                initialIconKey = "music",
                accent = accent,
                onDismiss = { showCreatePlaylistDialog = false },
                onConfirm = { name, iconKey ->
                    val newPl = Playlist(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        iconKey = iconKey
                    )
                    updatePlaylists(playlists + newPl)
                    showCreatePlaylistDialog = false
                }
            )
        }

        val toEdit = editingPlaylist
        if (toEdit != null) {
            CreateOrEditPlaylistDialog(
                title = "Ubah Playlist",
                initialName = toEdit.name,
                initialIconKey = toEdit.iconKey,
                accent = accent,
                onDismiss = { editingPlaylist = null },
                onConfirm = { name, iconKey ->
                    updatePlaylists(
                        playlists.map { p ->
                            if (p.id == toEdit.id) p.copy(name = name, iconKey = iconKey) else p
                        }
                    )
                    editingPlaylist = null
                }
            )
        }

        val toDelete = deletingPlaylist
        if (toDelete != null) {
            AlertDialog(
                onDismissRequest = { deletingPlaylist = null },
                containerColor = Color(0xFF121620),
                title = { Text("Hapus Playlist?", color = Color.White) },
                text = {
                    Text(
                        "Playlist \"${toDelete.name}\" bakal dihapus. File lagu di HP tetap aman.",
                        color = Color.White.copy(alpha = 0.78f)
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            storage.deleteFileIfExists(toDelete.customIconPath)
                            updatePlaylists(playlists.filterNot { it.id == toDelete.id })
                            if (openedPlaylistId == toDelete.id) openedPlaylistId = null
                            deletingPlaylist = null
                        }
                    ) {
                        Text("Hapus", color = Color(0xFFFB7185))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deletingPlaylist = null }) {
                        Text("Batal", color = Color.White.copy(alpha = 0.7f))
                    }
                }
            )
        }

        val targetSong = songForPlaylist
        if (targetSong != null) {
            AddToPlaylistDialog(
                song = targetSong,
                playlists = playlists,
                accent = accent,
                onDismiss = { songForPlaylist = null },
                onToggleSongInPlaylist = { pl ->
                    val exists = targetSong.id in pl.songIds
                    updatePlaylists(
                        playlists.map { p ->
                            if (p.id == pl.id) {
                                val nextIds = if (exists) {
                                    p.songIds.filterNot { it == targetSong.id }
                                } else {
                                    p.songIds + targetSong.id
                                }
                                p.copy(songIds = nextIds)
                            } else {
                                p
                            }
                        }
                    )
                },
                onCreateNew = {
                    songForPlaylist = null
                    showCreatePlaylistDialog = true
                }
            )
        }
    }
}

@Composable
private fun CoupleAvatarPill(
    themeConfig: ThemeConfig,
    accent: Color,
    size: Dp = 34.dp,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val hanifModel: Any = themeConfig.hanifPhotoPath ?: R.drawable.avatar_hanif
    val abyyModel: Any = themeConfig.abyyPhotoPath ?: R.drawable.avatar_abyy

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(2.dp)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(hanifModel).crossfade(true).build(),
            contentDescription = "Hanif",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, accent, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        AsyncImage(
            model = ImageRequest.Builder(context).data(abyyModel).crossfade(true).build(),
            contentDescription = "Abyy",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
        )
    }
}

@Composable
private fun AlbumArtBox(
    albumArtUri: String,
    size: Dp,
    accent: Color,
    cornerRadius: Dp = 10.dp
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color(0xFF141925)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = accent.copy(alpha = 0.75f),
            modifier = Modifier.size(size * 0.45f)
        )
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(albumArtUri)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SongsTab(
    audioGranted: Boolean,
    isScanning: Boolean,
    songs: List<Song>,
    totalVisibleCount: Int,
    searchQuery: String,
    currentSongId: Long?,
    isPlaying: Boolean,
    accent: Color,
    themeConfig: ThemeConfig,
    onRequestPermission: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onPlaySong: (Int) -> Unit,
    onShufflePlay: () -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onOpenAppearance: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Pemutar Musik",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$totalVisibleCount lagu offline",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat Ulang",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
                CoupleAvatarPill(
                    themeConfig = themeConfig,
                    accent = accent,
                    size = 32.dp,
                    onClick = onOpenAppearance
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!audioGranted) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF111622).copy(alpha = 0.9f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Izinkan Akses Audio",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Biar aplikasi bisa baca dan muter semua file lagu offline di HP Hanif.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.Black
                        ),
                        shape = CircleShape
                    ) {
                        Text("Izinkan Sekarang", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            return
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Cari judul, artis, atau folder...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Bersihkan")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = accent,
                focusedContainerColor = Color.White.copy(alpha = 0.06f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                focusedPlaceholderColor = Color.White.copy(alpha = 0.45f),
                unfocusedPlaceholderColor = Color.White.copy(alpha = 0.45f),
                focusedLeadingIconColor = accent,
                unfocusedLeadingIconColor = Color.White.copy(alpha = 0.55f),
                focusedTrailingIconColor = Color.White.copy(alpha = 0.75f),
                unfocusedTrailingIconColor = Color.White.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { if (songs.isNotEmpty()) onPlaySong(0) },
                enabled = songs.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Putar", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onShufflePlay,
                enabled = songs.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Acak")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isScanning -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Lagi nyari lagu...", color = Color.White.copy(alpha = 0.7f))
                }
            }

            songs.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "Nggak ada lagu yang cocok." else "Belum ada lagu offline yang tampil.",
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(songs, key = { it.id }) { song ->
                        val idx = songs.indexOf(song)
                        SongRow(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isPlaying = song.id == currentSongId && isPlaying,
                            accent = accent,
                            actionIcon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            actionLabel = "Tambah ke Playlist",
                            onClick = { onPlaySong(idx) },
                            onAction = { onAddToPlaylist(song) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    accent: Color,
    actionIcon: ImageVector,
    actionLabel: String,
    onClick: () -> Unit,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCurrent) accent.copy(alpha = 0.14f) else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtBox(
            albumArtUri = song.albumArtUri,
            size = 48.dp,
            accent = accent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = if (isCurrent) accent else Color.White,
                fontSize = 15.sp,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${song.artist} • ${formatDuration(song.durationMs)}",
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isPlaying) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .size(20.dp)
                    .padding(end = 2.dp)
            )
        }
        IconButton(onClick = onAction) {
            Icon(
                imageVector = actionIcon,
                contentDescription = actionLabel,
                tint = Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun PlaylistsTab(
    playlists: List<Playlist>,
    allSongs: List<Song>,
    accent: Color,
    onOpenPlaylist: (Playlist) -> Unit,
    onEditPlaylist: (Playlist) -> Unit,
    onPickCustomIcon: (Playlist) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Playlist",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${playlists.size} koleksi buatan kamu",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (playlists.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Belum ada playlist nih.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Tekan tombol + di kanan bawah buat bikin.",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(playlists, key = { it.id }) { pl ->
                    val count = pl.songIds.count { id -> allSongs.any { it.id == id } }
                    val customIcon = pl.customIconPath
                    var menuOpen by remember { mutableStateOf(false) }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenPlaylist(pl) },
                        color = Color(0xFF101520).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (customIcon != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(File(customIcon))
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = pl.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = playlistIconForKey(pl.iconKey),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pl.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$count lagu",
                                    color = Color.White.copy(alpha = 0.58f),
                                    fontSize = 13.sp
                                )
                            }
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "Menu",
                                        tint = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuOpen,
                                    onDismissRequest = { menuOpen = false },
                                    modifier = Modifier.background(Color(0xFF151A25))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Ubah Nama / Ikon", color = Color.White) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Edit, null, tint = Color.White)
                                        },
                                        onClick = {
                                            menuOpen = false
                                            onEditPlaylist(pl)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Foto Sampul Galeri", color = Color.White) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Image, null, tint = accent)
                                        },
                                        onClick = {
                                            menuOpen = false
                                            onPickCustomIcon(pl)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Hapus", color = Color(0xFFFB7185)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Delete, null, tint = Color(0xFFFB7185))
                                        },
                                        onClick = {
                                            menuOpen = false
                                            onDeletePlaylist(pl)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailView(
    playlist: Playlist,
    songs: List<Song>,
    currentSongId: Long?,
    isPlaying: Boolean,
    accent: Color,
    onBack: () -> Unit,
    onPlaySong: (Int) -> Unit,
    onShufflePlay: () -> Unit,
    onRemoveSong: (Song) -> Unit,
    onPickCustomIcon: () -> Unit
) {
    val context = LocalContext.current
    val customIcon = playlist.customIconPath

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Text(
                text = "Kembali ke Playlist",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .clickable { onPickCustomIcon() },
                contentAlignment = Alignment.Center
            ) {
                if (customIcon != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(customIcon))
                            .crossfade(true)
                            .build(),
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = playlistIconForKey(playlist.iconKey),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${songs.size} lagu • Ketuk ikon untuk ganti foto",
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { if (songs.isNotEmpty()) onPlaySong(0) },
                enabled = songs.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Putar", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onShufflePlay,
                enabled = songs.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Acak")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Playlist kosong. Tambahkan lagu dari tab Lagu.",
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(songs, key = { it.id }) { song ->
                    val idx = songs.indexOf(song)
                    SongRow(
                        song = song,
                        isCurrent = song.id == currentSongId,
                        isPlaying = song.id == currentSongId && isPlaying,
                        accent = accent,
                        actionIcon = Icons.Rounded.Delete,
                        actionLabel = "Hapus dari Playlist",
                        onClick = { onPlaySong(idx) },
                        onAction = { onRemoveSong(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    themeConfig: ThemeConfig,
    discoveredFolders: List<String>,
    allSongs: List<Song>,
    accent: Color,
    onChangeHanifPhoto: () -> Unit,
    onResetHanifPhoto: () -> Unit,
    onChangeAbyyPhoto: () -> Unit,
    onResetAbyyPhoto: () -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onDimChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onAccentChange: (Long) -> Unit,
    onToggleFolder: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val hanifModel: Any = themeConfig.hanifPhotoPath ?: R.drawable.avatar_hanif
    val abyyModel: Any = themeConfig.abyyPhotoPath ?: R.drawable.avatar_abyy

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Tampilan & Filter",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF101520).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Foto Hanif & Abyy",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = ImageRequest.Builder(context).data(hanifModel).crossfade(true).build(),
                                contentDescription = "Hanif",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, accent, CircleShape)
                                    .clickable { onChangeHanifPhoto() }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Hanif", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (themeConfig.hanifPhotoPath != null) {
                                Text(
                                    text = "Reset",
                                    color = accent,
                                    fontSize = 11.sp,
                                    modifier = Modifier.clickable { onResetHanifPhoto() }
                                )
                            } else {
                                Text("Ketuk untuk ganti", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = ImageRequest.Builder(context).data(abyyModel).crossfade(true).build(),
                                contentDescription = "Abyy",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                    .clickable { onChangeAbyyPhoto() }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Abyy", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (themeConfig.abyyPhotoPath != null) {
                                Text(
                                    text = "Reset",
                                    color = accent,
                                    fontSize = 11.sp,
                                    modifier = Modifier.clickable { onResetAbyyPhoto() }
                                )
                            } else {
                                Text("Ketuk untuk ganti", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF101520).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Wallpaper, null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Latar Belakang & Warna",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPickWallpaper,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pilih Wallpaper", fontWeight = FontWeight.SemiBold)
                        }
                        if (themeConfig.wallpaperPath != null) {
                            OutlinedButton(
                                onClick = onClearWallpaper,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Hitam Polos")
                            }
                        }
                    }
                    if (themeConfig.wallpaperPath != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Kegelapan Latar (${(themeConfig.dimAlpha * 100).toInt()}%)",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                        Slider(
                            value = themeConfig.dimAlpha,
                            onValueChange = onDimChange,
                            valueRange = 0.2f..0.95f,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                        Text(
                            text = "Blur Latar (${themeConfig.blurRadius.toInt()} dp)",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                        Slider(
                            value = themeConfig.blurRadius,
                            onValueChange = onBlurChange,
                            valueRange = 0f..24f,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Warna Aksen",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(accentPresets) { (label, hex) ->
                            val swatchColor = Color(hex)
                            val selected = themeConfig.accentColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onAccentChange(hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = label,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF101520).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Folder, null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Folder yang Ditampilkan",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Matikan folder yang nggak mau muncul di daftar lagu (misal voice note WhatsApp).",
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    discoveredFolders.forEachIndexed { idx, folder ->
                        val isVisible = folder !in themeConfig.excludedFolders
                        val count = allSongs.count { it.folder == folder }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = folder,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (count > 0) "$count file audio" else "Filter bawaan",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = isVisible,
                                onCheckedChange = { onToggleFolder(folder, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = accent,
                                    uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f)
                                )
                            )
                        }
                        if (idx != discoveredFolders.lastIndex) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    accent: Color,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpen() },
        color = Color(0xFF141925).copy(alpha = 0.96f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtBox(albumArtUri = song.albumArtUri, size = 42.dp, accent = accent, cornerRadius = 8.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onTogglePlay) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                    tint = accent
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
    }
}

@Composable
private fun NowPlayingOverlay(
    song: Song,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    accent: Color,
    themeConfig: ThemeConfig,
    onClose: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableStateOf(0f) }
    val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1626), Color.Black, Color.Black)
                )
            )
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Tutup",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                CoupleAvatarPill(themeConfig = themeConfig, accent = accent, size = 28.dp)
                IconButton(onClick = onAddToPlaylist) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Tambah ke Playlist",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AlbumArtBox(
                albumArtUri = song.albumArtUri,
                size = 270.dp,
                accent = accent,
                cornerRadius = 24.dp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = song.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = song.artist,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(26.dp))

            Slider(
                value = if (isSeeking) seekFraction else progress,
                onValueChange = {
                    isSeeking = true
                    seekFraction = it
                },
                onValueChangeFinished = {
                    val target = (seekFraction * safeDuration).toLong().coerceIn(0L, safeDuration)
                    onSeekTo(target)
                    isSeeking = false
                },
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val shownPos = if (isSeeking) (seekFraction * safeDuration).toLong() else positionMs
                Text(formatDuration(shownPos), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                Text(formatDuration(durationMs), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Acak",
                        tint = if (shuffleEnabled) accent else Color.White.copy(alpha = 0.55f)
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Sebelumnya",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable { onTogglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Berikutnya",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = onCycleRepeat) {
                    Icon(
                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = "Ulangi",
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) {
                            accent
                        } else {
                            Color.White.copy(alpha = 0.55f)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CreateOrEditPlaylistDialog(
    title: String,
    initialName: String,
    initialIconKey: String,
    accent: Color,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIconKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121620),
        title = { Text(title, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Nama playlist...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text("Pilih Ikon", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(playlistIconOptions) { (key, label) ->
                        val isSelected = selectedIcon == key
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) accent else Color.White.copy(alpha = 0.08f)
                                )
                                .clickable { selectedIcon = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = playlistIconForKey(key),
                                contentDescription = label,
                                tint = if (isSelected) Color.Black else Color.White
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleaned = name.trim()
                    if (cleaned.isNotEmpty()) onConfirm(cleaned, selectedIcon)
                }
            ) {
                Text("Simpan", color = accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color.White.copy(alpha = 0.7f))
            }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    song: Song,
    playlists: List<Playlist>,
    accent: Color,
    onDismiss: () -> Unit,
    onToggleSongInPlaylist: (Playlist) -> Unit,
    onCreateNew: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121620),
        title = {
            Text(
                text = "Simpan ke Playlist",
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column {
                Text(
                    text = song.title,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (playlists.isEmpty()) {
                    Text(
                        text = "Belum ada playlist. Bikin dulu yuk!",
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 13.sp
                    )
                } else {
                    playlists.forEach { pl ->
                        val inPl = song.id in pl.songIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSongInPlaylist(pl) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = playlistIconForKey(pl.iconKey),
                                contentDescription = null,
                                tint = if (inPl) accent else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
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
                            if (inPl) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Sudah ada",
                                    tint = accent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai", color = accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCreateNew) {
                Text("+ Playlist Baru", color = Color.White.copy(alpha = 0.8f))
            }
        }
    )
}
