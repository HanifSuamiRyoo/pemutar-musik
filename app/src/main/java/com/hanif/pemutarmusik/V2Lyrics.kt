package com.hanif.pemutarmusik

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private fun readTextFromUri(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader().use { it.readText() }
        }
    }.getOrNull()
}

private fun buildSyncLinesFromText(raw: String): List<LrcLine> {
    val parsed = parseLrc(raw)
    return if (parsed.isNotEmpty()) {
        parsed
    } else {
        raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { LrcLine(timeMs = 0L, text = it) }
    }
}

@Composable
fun SyncedLyricsView(
    isGlass: Boolean,
    rawLrc: String,
    positionMs: Long,
    accentColor: Color,
    onSeek: (Long) -> Unit,
    onImportLrc: (String) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val parsedLines = remember(rawLrc) { parseLrc(rawLrc) }
    val plainLines = remember(rawLrc, parsedLines) {
        if (parsedLines.isEmpty() && rawLrc.isNotBlank()) {
            rawLrc.lines().map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }
    }
    val activeIdx = remember(parsedLines, positionMs) { activeLrcIndex(parsedLines, positionMs) }
    val listState = rememberLazyListState()

    val lrcPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            if (!text.isNullOrBlank()) {
                onImportLrc(text)
                Toast.makeText(context, "Lirik berhasil diimpor!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal baca file lirik", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(activeIdx, parsedLines.size) {
        if (parsedLines.isNotEmpty() && activeIdx in parsedLines.indices) {
            listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .themedCard(isGlass = isGlass, cornerRadius = 22.dp, accentColor = accentColor)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (parsedLines.isNotEmpty()) "Lirik Sinkron" else "Lirik Lagu",
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { lrcPicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Impor .lrc",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit Lirik",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            parsedLines.isNotEmpty() -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 24.dp, horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = parsedLines,
                        key = { idx, line -> "$idx-${line.timeMs}" }
                    ) { idx, line ->
                        val isActive = idx == activeIdx
                        val scale by animateFloatAsState(
                            targetValue = if (isActive) 1.07f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "lyricScale"
                        )
                        val alpha by animateFloatAsState(
                            targetValue = if (isActive) 1f else 0.45f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "lyricAlpha"
                        )
                        val color by animateColorAsState(
                            targetValue = if (isActive) accentColor else Color.White,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "lyricColor"
                        )

                        Text(
                            text = line.text,
                            color = color,
                            fontSize = 17.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSeek(line.timeMs) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                }
                        )
                    }
                }
            }

            plainLines.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = plainLines,
                        key = { idx, _ -> idx }
                    ) { _, text ->
                        Text(
                            text = text,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = accentColor.copy(alpha = 0.65f),
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Belum ada lirik nih beb",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { lrcPicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Impor .lrc", color = accentColor, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Tulis Lirik", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LyricsEditorDialog(
    title: String,
    initialRawLrc: String,
    currentPositionMs: Long,
    isGlass: Boolean,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    var modeSync by remember { mutableStateOf(false) }
    var rawText by remember(initialRawLrc) { mutableStateOf(initialRawLrc) }
    var syncLines by remember(initialRawLrc) { mutableStateOf(buildSyncLinesFromText(initialRawLrc)) }

    val lrcPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = readTextFromUri(context, uri)
            if (!text.isNullOrBlank()) {
                rawText = text
                syncLines = buildSyncLinesFromText(text)
                Toast.makeText(context, "File .lrc masuk!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal baca file lirik", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .themedCard(isGlass = isGlass, cornerRadius = 24.dp, accentColor = accentColor),
            color = if (isGlass) Color(0xFF0E1118).copy(alpha = 0.88f) else Color(0xFF14141A),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Edit Lirik",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = title,
                            color = Color(0xFFA1A1AA),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFFA1A1AA)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val textSelected = !modeSync
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (textSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF1B1B22)
                            )
                            .border(
                                1.dp,
                                if (textSelected) accentColor else Color(0xFF2E2E38),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (modeSync) {
                                    rawText = serializeLrc(syncLines)
                                    modeSync = false
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mode Teks",
                            color = if (textSelected) accentColor else Color(0xFFA1A1AA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (modeSync) accentColor.copy(alpha = 0.2f) else Color(0xFF1B1B22)
                            )
                            .border(
                                1.dp,
                                if (modeSync) accentColor else Color(0xFF2E2E38),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (!modeSync) {
                                    syncLines = buildSyncLinesFromText(rawText)
                                    modeSync = true
                                }
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sync ${formatLrcTime(currentPositionMs)}",
                            color = if (modeSync) accentColor else Color(0xFFA1A1AA),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!modeSync) {
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        placeholder = {
                            Text(
                                text = "Tempel lirik .lrc atau ketik satu baris per bait...",
                                color = Color(0xFF71717A),
                                fontSize = 13.sp
                            )
                        },
                        singleLine = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = Color(0xFF3F3F46),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = accentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 190.dp, max = 300.dp)
                    )
                } else if (syncLines.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Isi lirik dulu di Mode Teks ya beb~",
                            color = Color(0xFFA1A1AA),
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 190.dp, max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(
                            items = syncLines,
                            key = { idx, _ -> idx }
                        ) { idx, line ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B1B22))
                                    .border(1.dp, Color(0xFF2E2E38), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatLrcTime(line.timeMs),
                                    color = if (line.timeMs > 0L) accentColor else Color(0xFF71717A),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(62.dp)
                                )
                                Text(
                                    text = line.text,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        syncLines = syncLines.mapIndexed { i, item ->
                                            if (i == idx) item.copy(timeMs = currentPositionMs) else item
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Cap waktu sekarang",
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { lrcPicker.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Impor .lrc", color = Color.White, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismiss) {
                            Text("Batal", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            onClick = {
                                val finalText = if (modeSync) serializeLrc(syncLines) else rawText
                                onSave(finalText)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Simpan", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
