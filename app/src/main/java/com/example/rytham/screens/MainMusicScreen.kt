package com.example.rytham.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rytham.MusicEvent
import com.example.rytham.MusicViewModel
import com.example.rytham.Util
import com.example.rytham.models.MusicData
import com.example.rytham.service.PlayerAction

@Composable
fun MainMusicScreen(
    musicViewModel: MusicViewModel,
    onEvent: (MusicEvent) -> Unit
) {
    var selectedMusic by remember { mutableStateOf<MusicData?>(null) }

    val musicState by musicViewModel.musicState.collectAsStateWithLifecycle()

    if (selectedMusic == null) {
        MusicListScreen(
            musicViewModel = musicViewModel,
            onSelectedAudio = { event ->

                if (event is MusicEvent.Start) {
                    selectedMusic = event.musicFile
                }

                onEvent(event) // ✅ use shared event handler
            }
        )

    } else {
        val player = musicState.playerState

        NowPlayingScreen(
            title = selectedMusic?.name ?: "",
            artist = "Unknown Artist",
            progress = musicState.sliderState,
            duration = (selectedMusic?.duration ?: 0L).toFloat(),
            isPlaying = player?.action != PlayerAction.PAUSE,

            onBack = { selectedMusic = null },

            onPlayPause = {
                onEvent(
                    if (player?.action == PlayerAction.PAUSE)
                        MusicEvent.Play
                    else
                        MusicEvent.Pause
                )
            },

            onNext = { onEvent(MusicEvent.Next) },

            onPrevious = { onEvent(MusicEvent.Previous) },

            onSeek = { value ->
                onEvent(MusicEvent.SliderChange(value))
            }
        )
    }
}

@Composable
fun NowPlayingScreen(
    title: String,
    artist: String,
    progress: Float,
    duration: Float,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit
) {

    val infinite = rememberInfiniteTransition()
    val scale by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        )
    )

    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF2C5364),
            Color(0xFF533483),
            Color(0xFF1A1A2E)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

//            Spacer(Modifier.height(40.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Filled.ArrowBackIosNew,
                        null,
                        tint = Color.White)
                }
                Text("NOW PLAYING", color = Color.White)
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(Modifier.height(40.dp))

            // 🔥 Animated Glow Circle
            Box(contentAlignment = Alignment.Center) {

                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .scale(scale)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.Cyan.copy(0.4f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(60.dp))
                }
            }

            Spacer(Modifier.height(40.dp))

            Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(artist, color = Color.LightGray)

            Spacer(Modifier.height(30.dp))

            Slider(
                value = progress,
                onValueChange = onSeek,
                valueRange = 0f..duration,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Cyan,
                    activeTrackColor = Color.Cyan
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(Util.calculateDuration(progress.toLong()), color = Color.LightGray)
                Text(Util.calculateDuration(duration.toLong()), color = Color.LightGray)
            }

            Spacer(Modifier.height(30.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {

                IconButton(onClick = onPrevious) {
                    Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(40.dp))
                }

                Spacer(Modifier.width(20.dp))

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color.Cyan, Color.Blue))
                        )
                        .clickable { onPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(Modifier.width(20.dp))

                IconButton(onClick = onNext) {
                    Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}