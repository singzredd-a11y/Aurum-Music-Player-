package com.example.ui.components.dialogs

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.example.ui.glass.LiquidGlassAlertDialog
import com.example.ui.glass.LiquidGlassDialogCard
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import com.example.ui.glass.LiquidGlassBackdropState
import com.example.ui.glass.LocalLiquidGlassBackdrop
import com.example.ui.glass.LocalLiquidGlassEnabled
import com.liquidglass.LiquidGlassStyle as EngineGlassStyle
import com.liquidglass.LiquidGlassSurface as EngineLiquidGlassSurface
import com.liquidglass.LocalLiquidGlassScene
import kotlinx.coroutines.launch
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.model.PlaylistEntity
import com.example.data.model.TrackEntity
import com.example.data.model.trackIds
import com.example.ui.components.ArtworkImage
import com.example.ui.components.bounceClick
import java.io.File

/**
 * Bottom Sheet displaying the 9-item action menu for a playlist:
 * 1. Play all
 * 2. Shuffle
 * 3. Add songs
 * 4. Rename
 * 5. Clear
 * 6. Delete
 * 7. Export M3U
 * 8. Import
 * 9. Close
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistOptionsMenuSheet(
    playlist: PlaylistEntity,
    tracks: List<TrackEntity>,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddSongs: () -> Unit,
    onRename: () -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onImport: () -> Unit,
    onDismiss: () -> Unit,
    backdropState: LiquidGlassBackdropState? = LocalLiquidGlassBackdrop.current
) {
    val context = LocalContext.current
    val isLiquidGlassEnabled = LocalLiquidGlassEnabled.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val menuContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (isLiquidGlassEnabled) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 10.dp)
                        .size(width = 38.dp, height = 4.5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f))
                        .align(Alignment.CenterHorizontally)
                )
            }
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${playlist.trackIds.size} songs",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.60f)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.70f))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 1. Play all
            PlaylistMenuItem(
                icon = Icons.Rounded.PlayArrow,
                title = "Play all",
                onClick = onPlayAll
            )

            // 2. Shuffle
            PlaylistMenuItem(
                icon = Icons.Rounded.Shuffle,
                title = "Shuffle",
                onClick = onShuffle
            )

            // 3. Add songs
            PlaylistMenuItem(
                icon = Icons.Rounded.Add,
                title = "Add songs",
                onClick = onAddSongs
            )

            // 4. Rename
            PlaylistMenuItem(
                icon = Icons.Rounded.Edit,
                title = "Rename",
                onClick = onRename
            )

            // 5. Clear
            PlaylistMenuItem(
                icon = Icons.Rounded.DeleteSweep,
                title = "Clear",
                tint = Color(0xFFFFB74D),
                onClick = onClear
            )

            // 6. Delete
            PlaylistMenuItem(
                icon = Icons.Rounded.Delete,
                title = "Delete",
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete
            )

            // 7. Export M3U
            PlaylistMenuItem(
                icon = Icons.Rounded.FileDownload,
                title = "Export M3U",
                onClick = {
                    exportPlaylistToM3U(context, playlist, tracks)
                    onDismiss()
                }
            )

            // 8. Import
            PlaylistMenuItem(
                icon = Icons.Rounded.FileUpload,
                title = "Import",
                onClick = onImport
            )

            // 9. Close
            PlaylistMenuItem(
                icon = Icons.Rounded.Close,
                title = "Close",
                tint = Color.White.copy(alpha = 0.60f),
                onClick = onDismiss
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (isLiquidGlassEnabled) {
        val scope = rememberCoroutineScope()
        val enterAnim = remember { Animatable(0f) }
        val dragOffsetY = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            enterAnim.animateTo(1f, spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow))
        }
        val dismissWithAnim: () -> Unit = {
            scope.launch {
                enterAnim.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
                onDismiss()
            }
        }
        BackHandler(onBack = dismissWithAnim)

        val activeScene = backdropState?.graphicsLayer ?: LocalLiquidGlassScene.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(92f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.38f * enterAnim.value.coerceIn(0f, 1f)))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = dismissWithAnim
                    )
            )
            EngineLiquidGlassSurface(
                cornerRadius = 30.dp,
                style = EngineGlassStyle.Menu,
                isDark = true,
                accentColor = MaterialTheme.colorScheme.primary,
                sceneLayer = activeScene,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .graphicsLayer {
                        val slideIn = (1f - enterAnim.value) * 320f
                        translationY = (slideIn + dragOffsetY.value).coerceAtLeast(0f)
                        alpha = enterAnim.value.coerceIn(0f, 1f)
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffsetY.value > 180f) {
                                    dismissWithAnim()
                                } else {
                                    scope.launch {
                                        dragOffsetY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium))
                                    }
                                }
                            },
                            onVerticalDrag = { _, dragAmount ->
                                scope.launch {
                                    dragOffsetY.snapTo((dragOffsetY.value + dragAmount).coerceAtLeast(0f))
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                menuContent()
            }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color(0xFF1E1E28),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            menuContent()
        }
    }
}

@Composable
private fun PlaylistMenuItem(
    icon: ImageVector,
    title: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = tint
        )
    }
}

private fun exportPlaylistToM3U(
    context: Context,
    playlist: PlaylistEntity,
    tracks: List<TrackEntity>
) {
    try {
        val sb = StringBuilder()
        sb.append("#EXTM3U\n")
        sb.append("#PLAYLIST:").append(playlist.name).append("\n\n")

        val trackMap = tracks.associateBy { it.id }
        playlist.trackIds.mapNotNull { trackMap[it] }.forEach { t ->
            val durationSec = (t.durationMs / 1000).coerceAtLeast(0)
            sb.append("#EXTINF:").append(durationSec).append(",").append(t.artist).append(" - ").append(t.title).append("\n")
            sb.append(if (!t.filePath.isNullOrBlank()) t.filePath else (t.contentUri ?: "")).append("\n\n")
        }

        val safeName = playlist.name.replace("[^a-zA-Z0-9_ -]".toRegex(), "_")
        val cacheFile = File(context.cacheDir, "$safeName.m3u")
        cacheFile.writeText(sb.toString())

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/x-mpegurl"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "$safeName.m3u")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export ${playlist.name} M3U"))
        Toast.makeText(context, "Exported $safeName.m3u", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Could not export playlist: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

/**
 * Confirmation dialog before deleting a playlist.
 */
@Composable
fun DeletePlaylistConfirmDialog(
    playlistName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    LiquidGlassAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Delete Playlist", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Text(
                "Are you sure you want to delete \"$playlistName\"? This action cannot be undone.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    "Delete",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontSize = 16.sp)
            }
        }
    )
}

/**
 * Confirmation dialog before clearing all songs from a playlist.
 */
@Composable
fun ClearPlaylistConfirmDialog(
    playlistName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    LiquidGlassAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Clear Playlist", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Text(
                "Are you sure you want to remove all songs from \"$playlistName\"?",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    "Clear",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontSize = 16.sp)
            }
        }
    )
}

/**
 * Dialog to rename a playlist.
 */
@Composable
fun RenamePlaylistDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }

    LiquidGlassAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Rename Playlist", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Playlist Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = nameInput.trim()
                    if (trimmed.isNotBlank()) {
                        onConfirm(trimmed)
                    }
                },
                enabled = nameInput.isNotBlank()
            ) {
                Text("Rename", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontSize = 16.sp)
            }
        }
    )
}

/**
 * Full dialog allowing the user to add or remove songs from a playlist with search filtering.
 */
@Composable
fun AddSongsToPlaylistDialog(
    playlist: PlaylistEntity,
    allTracks: List<TrackEntity>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf<Set<String>>(playlist.trackIds.toSet()) }

    val filteredTracks = remember(allTracks, searchQuery) {
        if (searchQuery.isBlank()) {
            allTracks
        } else {
            allTracks.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassDialogCard(
            cornerRadius = 24.dp,
            accentColor = MaterialTheme.colorScheme.primary,
            fallbackContainerColor = Color(0xFF1E1E28),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Add Songs",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${selectedIds.size} songs selected",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.75f))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search songs or artists...", color = Color.White.copy(alpha = 0.45f)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.60f))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White.copy(alpha = 0.60f))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.20f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Select All / Deselect All quick row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            selectedIds = selectedIds + filteredTracks.map { it.id }
                        }
                    ) {
                        Text("Select All", fontSize = 13.sp)
                    }

                    TextButton(
                        onClick = {
                            selectedIds = selectedIds - filteredTracks.map { it.id }.toSet()
                        }
                    ) {
                        Text("Clear Matches", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Track List with Checkboxes
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredTracks, key = { it.id }) { track ->
                        val isChecked = selectedIds.contains(track.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedIds = if (isChecked) selectedIds - track.id else selectedIds + track.id
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ArtworkImage(
                                artworkPath = track.artworkPath,
                                fallbackFilePath = track.filePath,
                                fallbackContentUri = track.contentUri,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist.ifBlank { "Unknown Artist" },
                                    fontSize = 12.5.sp,
                                    color = Color.White.copy(alpha = 0.60f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) selectedIds + track.id else selectedIds - track.id
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary,
                                    uncheckedColor = Color.White.copy(alpha = 0.40f)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Buttons: Cancel / Done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.75f), fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            onSave(selectedIds.toList())
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Done (${selectedIds.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
