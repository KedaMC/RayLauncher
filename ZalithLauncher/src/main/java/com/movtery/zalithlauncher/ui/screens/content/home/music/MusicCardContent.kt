/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home.music

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ButtonDefaults
import com.movtery.zalithlauncher.ui.components.TextButton
import com.movtery.zalithlauncher.ui.theme.onCardColor
import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.music.AudioSpectrumBus
import com.movtery.zalithlauncher.music.MusicArtwork
import com.movtery.zalithlauncher.music.MusicManager
import com.movtery.zalithlauncher.music.MusicState
import com.movtery.zalithlauncher.music.MusicStatus
import com.movtery.zalithlauncher.music.ShizukuAccess
import com.movtery.zalithlauncher.music.ShizukuState
import com.movtery.zalithlauncher.music.hasRecordAudioPermission
import com.movtery.zalithlauncher.setting.enums.MusicSourceType
import com.movtery.zalithlauncher.ui.components.IconButton
import com.movtery.zalithlauncher.ui.components.LiquidGlassSurface
import com.movtery.zalithlauncher.ui.components.liquidGlassPressAnimation
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.components.liquidGlassBackdrop
import com.movtery.zalithlauncher.ui.components.MarqueeText
import kotlinx.coroutines.delay

/** Height of the artwork, track info and visualizer row */
private val HEADER_HEIGHT = 88.dp

/** Resting height of every bar as a share of the tallest one: the static waveform */
private val VisualizerShape = floatArrayOf(0f, 0.45f, 1f, 0.35f, 0.6f, 0.9f, 0.3f, 0f)
private const val VISUALIZER_FRAME_NANOS = 32_000_000L

/** Level every bar settles on while there is no live audio data (paused): the static pattern */
private const val STATIC_LEVEL = 0.5f

/**
 * The Music Card: album artwork, title / artist / source app, an audio visualizer, the
 * progress bar and the playback controls. It only shows the unified [MusicManager] state, so local
 * music and the music of other apps look and behave the same.
 */
@Composable
fun CardState.MusicCardContent() {
    val lifecycleOwner = LocalLifecycleOwner.current

    //The manager only runs while a Music Card is composed and the app is on the screen
    DisposableEffect(lifecycleOwner) {
        MusicManager.acquire()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> MusicManager.onStart()
                Lifecycle.Event.ON_STOP -> MusicManager.onStop()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            MusicManager.release()
        }
    }

    val music by MusicManager.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    //The visualizer of other apps' music needs the microphone permission: tapping it asks for it
    var permissionTick by remember { mutableIntStateOf(0) }
    val recordAudio = remember(permissionTick, music.status, music.isPlaying) { hasRecordAudioPermission(context) }
    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        permissionTick++
        MusicManager.refresh()
    }
    val needsAudioPermission = music.source == MusicSourceType.BACKGROUND &&
            music.status == MusicStatus.READY && !recordAudio

    //Liquid Glass: same surface the other home cards draw behind their content
    val glassBackdrop = liquidGlassBackdrop()
    Box(modifier = Modifier.fillMaxSize()) {
        if (glassBackdrop != null) {
            LiquidGlassSurface(
                backdrop = glassBackdrop,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = onCardColor(),
                blurRadius = 10.dp
            ) {}
        }

        CompositionLocalProvider(LocalContentColor provides onCardColor()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    //Fixed height: long status texts must never take space from the playback controls
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HEADER_HEIGHT),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MusicArtworkView(music = music)
                    TrackInfo(
                        modifier = Modifier.weight(1f),
                        music = music
                    )
                    MusicVisualizer(
                        modifier = Modifier
                            .width(54.dp)
                            .height(HEADER_HEIGHT)
                            .then(
                                if (needsAudioPermission) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                                } else {
                                    Modifier
                                }
                            ),
                        playing = music.isPlaying,
                        color = mediaAccent
                    )
                }

                MusicProgress(music = music)
                MusicControls(music = music)
            }
        }
    }
}

/** White while liquid glass is active, the theme color otherwise */
private val mediaAccent: Color
    @Composable get() = if (liquidGlassBackdrop() != null) Color.White else MaterialTheme.colorScheme.primary

@Composable
private fun MusicArtworkView(music: MusicState) {
    val shape = RoundedCornerShape(16.dp)
    val accent = mediaAccent
    Box(
        modifier = Modifier
            .size(HEADER_HEIGHT)
            .clip(shape)
            .background(accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        when (val artwork = music.artwork) {
            is MusicArtwork.Image -> {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    bitmap = artwork.bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            }
            is MusicArtwork.LocalFile -> ArtworkModel(model = java.io.File(artwork.path))
            is MusicArtwork.Remote -> ArtworkModel(model = artwork.uri)
            null -> {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(R.drawable.ic_music_note_filled),
                    contentDescription = null,
                    tint = accent
                )
            }
        }
    }
}

@Composable
private fun ArtworkModel(model: Any) {
    val context = LocalContext.current
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(model)
            .crossfade(true)
            .build()
    }
    AsyncImage(
        modifier = Modifier.fillMaxSize(),
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun TrackInfo(
    music: MusicState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (music.status) {
            MusicStatus.READY -> {
                MarqueeText(
                    text = music.title.ifBlank { stringResource(R.string.music_card_unknown_title) },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (music.artist.isNotBlank()) {
                    Text(
                        modifier = Modifier.alpha(0.7f),
                        text = music.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SourceBadge(music = music)
            }
            MusicStatus.LIBRARY_EMPTY -> {
                StatusText(
                    title = stringResource(R.string.music_card_empty_title),
                    summary = stringResource(R.string.music_card_empty_summary)
                )
            }
            MusicStatus.ACCESS_REQUIRED -> {
                val shizukuState = music.shizukuState
                StatusText(
                    title = stringResource(R.string.music_card_shizuku_title),
                    //Leaves room for the button below
                    summaryMaxLines = 1,
                    summary = stringResource(
                        when (shizukuState) {
                            ShizukuState.NOT_INSTALLED -> R.string.music_card_shizuku_not_installed
                            ShizukuState.NOT_RUNNING -> R.string.music_card_shizuku_not_running
                            else -> R.string.music_card_shizuku_permission
                        }
                    )
                )
                TextButton(
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = mediaAccent),
                    onClick = {
                        if (shizukuState == ShizukuState.PERMISSION_NEEDED) {
                            ShizukuAccess.requestPermission(context)
                        } else {
                            ShizukuAccess.openShizuku(context)
                        }
                    }
                ) {
                    Text(
                        text = stringResource(
                            when (shizukuState) {
                                ShizukuState.NOT_INSTALLED -> R.string.music_card_shizuku_get
                                ShizukuState.NOT_RUNNING -> R.string.music_card_shizuku_open
                                else -> R.string.music_card_access_grant
                            }
                        )
                    )
                }
            }
            MusicStatus.NO_SESSION -> {
                StatusText(
                    title = stringResource(R.string.music_card_no_session_title),
                    summary = stringResource(R.string.music_card_no_session_summary)
                )
            }
        }
    }
}

@Composable
private fun StatusText(title: String, summary: String, summaryMaxLines: Int = 3) {
    MarqueeText(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
    Text(
        modifier = Modifier.alpha(0.7f),
        text = summary,
        style = MaterialTheme.typography.bodySmall,
        maxLines = summaryMaxLines,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Small badge under the artist that shows which app plays the music. It never replaces the album
 * artwork: the icon of the source app is read through the PackageManager.
 */
@Composable
private fun SourceBadge(music: MusicState) {
    val accent = mediaAccent
    val icon = music.sourceIcon
    val label = music.sourceLabel ?: stringResource(R.string.music_source_local)
    val clickable = music.source == MusicSourceType.BACKGROUND && music.sourcePackage != null
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .then(if (clickable) Modifier.clickable { MusicManager.openSourceApp() } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Image(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape),
                bitmap = icon.asImageBitmap(),
                contentDescription = label
            )
        } else {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_music_note_filled),
                contentDescription = null,
                tint = accent
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Waveform of rounded vertical bars, mirrored around the middle line. The bar heights follow the
 * frequency bands that are measured from the audio that is playing. Without live audio data (paused,
 * or no data source) the bars settle on a static pattern.
 * Frames are only produced while the card is resumed and something is moving.
 */
@Composable
private fun MusicVisualizer(
    playing: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val bands = remember { FloatArray(AudioSpectrumBus.BANDS) }
    val shown = remember { FloatArray(VisualizerShape.size) { STATIC_LEVEL } }
    val tick = remember { mutableLongStateOf(0L) }

    LaunchedEffect(playing, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastFrame = 0L
            while (true) {
                val live = playing && AudioSpectrumBus.read(bands)
                val settled = shown.all { kotlin.math.abs(it - STATIC_LEVEL) < 0.01f }
                if (!live && settled) {
                    //Nothing is moving: stop producing frames until the music state changes
                    if (!playing) break
                    //Playing without a data source yet: look again shortly, no per-frame work
                    delay(200)
                    continue
                }
                val frame = androidx.compose.runtime.withFrameNanos { it }
                if (frame - lastFrame < VISUALIZER_FRAME_NANOS) continue
                lastFrame = frame

                for (bar in shown.indices) {
                    val band = bar * (AudioSpectrumBus.BANDS - 1) / (shown.size - 1)
                    val target = if (live) bands[band] else STATIC_LEVEL
                    val current = shown[bar]
                    //Quick attack, slower decay: smooth without hiding the beat
                    val factor = if (target > current) 0.6f else 0.16f
                    val next = current + (target - current) * factor
                    shown[bar] = if (kotlin.math.abs(next - STATIC_LEVEL) < 0.004f && !live) STATIC_LEVEL else next
                }
                tick.longValue = frame
            }
        }
    }

    androidx.compose.foundation.Canvas(modifier = modifier) {
        tick.longValue //Redraw only, no recomposition
        val count = VisualizerShape.size
        //Bars and gaps of the same width
        val barWidth = size.width / (count * 2 - 1)
        val maxHeight = size.height * 0.45f
        for (bar in 0 until count) {
            //The static level shows the pattern as is, louder audio makes the bars taller
            val shape = VisualizerShape[bar] + (shown[bar] - STATIC_LEVEL) * 1.2f
            val height = barWidth + (maxHeight - barWidth) * shape.coerceIn(0f, 1f)
            drawRoundRect(
                color = color,
                topLeft = Offset(bar * barWidth * 2, (size.height - height) / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}

@Composable
private fun MusicProgress(music: MusicState) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var position by remember { mutableLongStateOf(music.currentPositionMs()) }
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    //The position is extrapolated from the last reported state, a few times per second, only while playing
    LaunchedEffect(music, lifecycleOwner) {
        position = music.currentPositionMs()
        if (music.playbackSpeed <= 0f) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                position = music.currentPositionMs()
                delay(250)
            }
        }
    }

    val duration = music.durationMs
    val fraction = dragFraction
        ?: if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val shownPosition = dragFraction?.let { (it * duration).toLong() } ?: position
    val seekable = music.status == MusicStatus.READY && music.canSeek && duration > 0L

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SeekBar(
            fraction = fraction,
            enabled = seekable,
            onPreview = { dragFraction = it },
            onCommit = { value ->
                dragFraction = null
                val target = (value * duration).toLong()
                position = target
                MusicManager.seekTo(target)
            },
            onCancel = { dragFraction = null }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(0.7f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = formatTime(shownPosition), style = MaterialTheme.typography.labelMedium)
            Text(text = formatTime(duration), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SeekBar(
    fraction: Float,
    enabled: Boolean,
    onPreview: (Float) -> Unit,
    onCommit: (Float) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = mediaAccent
    val track = onCardColor().copy(alpha = 0.2f)
    var latest by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    onCommit((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        latest = (offset.x / size.width).coerceIn(0f, 1f)
                        onPreview(latest)
                    },
                    onDragEnd = { onCommit(latest) },
                    onDragCancel = onCancel,
                    onHorizontalDrag = { change, _ ->
                        latest = (change.position.x / size.width).coerceIn(0f, 1f)
                        onPreview(latest)
                    }
                )
            }
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val thickness = 4.dp.toPx()
            val top = (size.height - thickness) / 2f
            val radius = CornerRadius(thickness / 2f)
            drawRoundRect(color = track, topLeft = Offset(0f, top), size = Size(size.width, thickness), cornerRadius = radius)
            val progress = size.width * fraction.coerceIn(0f, 1f)
            if (progress > 0f) {
                drawRoundRect(color = accent, topLeft = Offset(0f, top), size = Size(progress, thickness), cornerRadius = radius)
            }
        }
    }
}

@Composable
private fun MusicControls(music: MusicState) {
    val accent = mediaAccent
    val ready = music.status == MusicStatus.READY
    //Local music always has a playlist to start; other apps decide what they allow
    val canPlay = music.canPlayPause

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        IconButton(
            onClick = { MusicManager.previous() },
            enabled = ready && music.canPrevious
        ) {
            Icon(
                modifier = Modifier.size(28.dp),
                painter = painterResource(R.drawable.ic_music_skip_previous_filled),
                contentDescription = stringResource(R.string.music_card_previous)
            )
        }

        val playIcon = painterResource(
            if (music.isPlaying) R.drawable.ic_music_pause_filled else R.drawable.ic_play_arrow_filled
        )
        val playDescription = stringResource(
            if (music.isPlaying) R.string.music_card_pause else R.string.music_card_play
        )
        val playEnabled = ready && canPlay
        val glass = liquidGlassBackdrop()
        if (glass != null) {
            //Liquid glass capsule with a white icon
            LiquidGlassSurface(
                modifier = Modifier
                    .size(60.dp)
                    .then(if (playEnabled) Modifier.liquidGlassPressAnimation() else Modifier)
                    .alpha(if (playEnabled) 1f else 0.4f),
                backdrop = glass,
                shape = CircleShape,
                //Same glass as the Launch button
                containerColor = cardColor(),
                contentColor = Color.White,
                onClick = if (playEnabled) ({ MusicManager.playPause() }) else null
            ) {
                Icon(
                    modifier = Modifier
                        .size(30.dp)
                        .align(Alignment.Center),
                    painter = playIcon,
                    contentDescription = playDescription,
                    tint = Color.White
                )
            }
        } else {
            IconButton(
                modifier = Modifier.size(60.dp),
                onClick = { MusicManager.playPause() },
                enabled = playEnabled,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = accent,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = accent.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    modifier = Modifier.size(30.dp),
                    painter = playIcon,
                    contentDescription = playDescription
                )
            }
        }

        IconButton(
            onClick = { MusicManager.next() },
            enabled = ready && music.canNext
        ) {
            Icon(
                modifier = Modifier.size(28.dp),
                painter = painterResource(R.drawable.ic_music_skip_next_filled),
                contentDescription = stringResource(R.string.music_card_next)
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
