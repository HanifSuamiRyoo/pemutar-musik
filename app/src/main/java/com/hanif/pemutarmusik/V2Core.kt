package com.hanif.pemutarmusik

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale

// =========================
// Glass vs Solid (Ringan buat Redmi Note 7)
// =========================

fun Modifier.themedCard(
    isGlass: Boolean,
    cornerRadius: Dp = 16.dp,
    accentColor: Color? = null,
    isActive: Boolean = false
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return if (isGlass) {
        val fillBrush = if (isActive && accentColor != null) {
            Brush.verticalGradient(
                listOf(
                    accentColor.copy(alpha = 0.24f),
                    accentColor.copy(alpha = 0.08f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.11f),
                    Color.White.copy(alpha = 0.04f)
                )
            )
        }
        val borderBrush = Brush.verticalGradient(
            listOf(
                if (isActive && accentColor != null) accentColor.copy(alpha = 0.65f)
                else Color.White.copy(alpha = 0.26f),
                if (isActive && accentColor != null) accentColor.copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.06f)
            )
        )
        this
            .clip(shape)
            .background(fillBrush, shape)
            .border(1.dp, borderBrush, shape)
    } else {
        val solidBg = if (isActive && accentColor != null) {
            accentColor.copy(alpha = 0.14f)
        } else {
            Color(0xFF14141A)
        }
        val solidBorder = if (isActive && accentColor != null) {
            accentColor.copy(alpha = 0.45f)
        } else {
            Color(0xFF27272A)
        }
        this
            .clip(shape)
            .background(solidBg, shape)
            .border(1.dp, solidBorder, shape)
    }
}

// =========================
// Engine Lirik (.lrc Parser & Storage Lokal)
// =========================

data class LrcLine(
    val timeMs: Long,
    val text: String
)

private val LrcTimestampRegex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")

fun parseLrc(raw: String): List<LrcLine> {
    val lines = mutableListOf<LrcLine>()
    raw.lineSequence().forEach { line ->
        val matches = LrcTimestampRegex.findAll(line).toList()
        if (matches.isEmpty()) return@forEach
        val text = LrcTimestampRegex.replace(line, "").trim()
        if (text.isEmpty()) return@forEach
        matches.forEach { m ->
            val min = m.groupValues[1].toLongOrNull() ?: return@forEach
            val sec = m.groupValues[2].toLongOrNull() ?: return@forEach
            val fracRaw = m.groupValues[3]
            val fracMs = when (fracRaw.length) {
                1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                3 -> fracRaw.toLongOrNull() ?: 0L
                else -> 0L
            }
            lines.add(LrcLine(timeMs = min * 60_000L + sec * 1_000L + fracMs, text = text))
        }
    }
    return lines.sortedBy { it.timeMs }
}

fun formatLrcTime(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val min = clamped / 60_000L
    val sec = (clamped % 60_000L) / 1_000L
    val centi = (clamped % 1_000L) / 10L
    return String.format(Locale.US, "%02d:%02d.%02d", min, sec, centi)
}

fun serializeLrc(lines: List<LrcLine>): String =
    lines.sortedBy { it.timeMs }
        .joinToString("\n") { "[${formatLrcTime(it.timeMs)}]${it.text}" }

fun activeLrcIndex(lines: List<LrcLine>, positionMs: Long): Int {
    if (lines.isEmpty()) return -1
    var active = -1
    for (i in lines.indices) {
        if (lines[i].timeMs <= positionMs + 150L) active = i else break
    }
    return active
}

object LyricsStore {
    private fun dir(context: Context): File =
        File(context.filesDir, "lyrics").apply { if (!exists()) mkdirs() }

    fun load(context: Context, songId: Long): String? {
        val file = File(dir(context), "$songId.lrc")
        return if (file.exists()) runCatching { file.readText() }.getOrNull() else null
    }

    fun save(context: Context, songId: Long, rawLrc: String) {
        val file = File(dir(context), "$songId.lrc")
        if (rawLrc.isBlank()) {
            if (file.exists()) file.delete()
        } else {
            file.writeText(rawLrc.trim())
        }
    }
}
