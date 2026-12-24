package com.hanif.pemutarmusik

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class AppStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("pemutar_musik_prefs", Context.MODE_PRIVATE)

    fun saveImageFromUri(uri: Uri, targetFileName: String): String? {
        return try {
            val dest = File(context.filesDir, targetFileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun deleteFileIfExists(path: String?) {
        if (!path.isNullOrBlank()) {
            try {
                File(path).delete()
            } catch (_: Exception) {
            }
        }
    }

    fun loadThemeConfig(): ThemeConfig {
        val wallpaper = prefs.getString("wallpaper_path", null)?.takeIf { File(it).exists() }
        val hanifPhoto = prefs.getString("hanif_photo_path", null)?.takeIf { File(it).exists() }
        val abyyPhoto = prefs.getString("abyy_photo_path", null)?.takeIf { File(it).exists() }
        val excluded = prefs.getStringSet("excluded_folders", null)?.toSet()
            ?: ThemeConfig.defaultExcludedFolders

        return ThemeConfig(
            wallpaperPath = wallpaper,
            dimAlpha = prefs.getFloat("dim_alpha", 0.72f),
            blurRadius = prefs.getFloat("blur_radius", 6f),
            accentColorHex = prefs.getLong("accent_hex", 0xFF60A5FAL),
            excludedFolders = excluded,
            hanifPhotoPath = hanifPhoto,
            abyyPhotoPath = abyyPhoto
        )
    }

    fun saveThemeConfig(config: ThemeConfig) {
        prefs.edit()
            .putString("wallpaper_path", config.wallpaperPath)
            .putFloat("dim_alpha", config.dimAlpha)
            .putFloat("blur_radius", config.blurRadius)
            .putLong("accent_hex", config.accentColorHex)
            .putStringSet("excluded_folders", HashSet(config.excludedFolders))
            .putString("hanif_photo_path", config.hanifPhotoPath)
            .putString("abyy_photo_path", config.abyyPhotoPath)
            .apply()
    }

    fun loadPlaylists(): List<Playlist> {
        val raw = prefs.getString("playlists_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<Playlist>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val idsArr = obj.optJSONArray("songIds") ?: JSONArray()
                val songIds = mutableListOf<Long>()
                for (j in 0 until idsArr.length()) {
                    songIds.add(idsArr.getLong(j))
                }
                val customPath = obj.optString("customIconPath", "")
                    .takeIf { it.isNotBlank() && File(it).exists() }
                result.add(
                    Playlist(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        iconKey = obj.optString("iconKey", "music"),
                        customIconPath = customPath,
                        songIds = songIds
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun savePlaylists(playlists: List<Playlist>) {
        val arr = JSONArray()
        playlists.forEach { p ->
            val ids = JSONArray()
            p.songIds.forEach { ids.put(it) }
            val obj = JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("iconKey", p.iconKey)
                .put("customIconPath", p.customIconPath ?: "")
                .put("songIds", ids)
            arr.put(obj)
        }
        prefs.edit().putString("playlists_json", arr.toString()).apply()
    }
}
