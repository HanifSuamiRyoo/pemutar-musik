package com.hanif.pemutarmusik

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String,
    val albumArtUri: String,
    val folder: String,
    val path: String
)

data class Playlist(
    val id: String,
    val name: String,
    val iconKey: String = "music",
    val customIconPath: String? = null,
    val songIds: List<Long> = emptyList()
)

data class ThemeConfig(
    val wallpaperPath: String? = null,
    val dimAlpha: Float = 0.72f,
    val blurRadius: Float = 6f,
    val accentColorHex: Long = 0xFF60A5FAL,
    val excludedFolders: Set<String> = defaultExcludedFolders,
    val hanifPhotoPath: String? = null,
    val abyyPhotoPath: String? = null
) {
    companion object {
        val defaultExcludedFolders = setOf(
            "WhatsApp Audio",
            "WhatsApp Voice Notes",
            "Notifications",
            "Ringtones",
            "Alarms",
            "CallRecord"
        )
    }
}
