package com.example.rytham.screens

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rytham.MusicEvent
import com.example.rytham.MusicViewModel
import com.example.rytham.service.PlayerAction
import com.example.rytham.Util
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MusicListScreen(
    musicViewModel: MusicViewModel,
    onSelectedAudio: (musicState: MusicEvent) -> Unit
) {
    val musicState by musicViewModel.musicState.collectAsStateWithLifecycle()

    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val mediaPermissionState = rememberPermissionState(permission = permission)
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364),
            Color(0xFF6A11CB)
        )
    )
    val scale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1.03f)
        scale.animateTo(1f)
    }
    Box(modifier = Modifier
        .fillMaxSize()
        .background(bgGradient)) {
            if (mediaPermissionState.status.isGranted) {
                LaunchedEffect(Unit) {
                    musicViewModel.loadFile()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header
                        Text(
                            text = "Rytham",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Feel the Music 🎧",
                            color = Color.LightGray,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Music List
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 120.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(musicState.musicList) { index, music ->
                                MusicItem(
                                    name = Util.truncateName(music.name ?: ""),
                                    duration = Util.calculateDuration(music.duration ?: 0L),
                                    onClick = { onSelectedAudio(MusicEvent.Start(music)) }
                                )
                            }
                        }
                    }

                    // Modern Bottom Player
                    musicState.playerState?.let { player ->
                        player.music?.let { selectedMusic ->
                            BottomPlayer(
                                title = Util.truncateName(selectedMusic.name ?: ""),
                                currentProgress = musicState.sliderState,
                                totalDuration = (selectedMusic.duration ?: 0L).toFloat(),
                                isPlaying = player.action != PlayerAction.PAUSE,
                                onPlayPause = {
                                    if (player.action == PlayerAction.PAUSE) {
                                        onSelectedAudio(MusicEvent.Play)
                                    } else {
                                        onSelectedAudio(MusicEvent.Pause)
                                    }
                                },
                                onNext = { onSelectedAudio(MusicEvent.Next) },
                                onPrevious = { onSelectedAudio(MusicEvent.Previous) },
                                onSliderChange = { onSelectedAudio(MusicEvent.SliderChange(it)) },
                                onOpenPlayer = {
                                    onSelectedAudio(MusicEvent.Start(selectedMusic))
                                }
                            )
                        }
                    }
                }
            } else {
                PermissionRequestScreen { mediaPermissionState.launchPermissionRequest() }
            }
//        }
    }
}

@Composable
fun MusicItem(
    name: String,
    duration: String,
    onClick: () -> Unit
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1.03f)
        scale.animateTo(1f)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .scale(scale.value)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.07f)
        )
    ) {
        Row(
            modifier = Modifier.padding(8.dp)
                .clip(shape = RoundedCornerShape(16.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF00C6FF),
                                Color(0xFF0072FF),
                                Color(0xFF6A11CB)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = duration,
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }

            // Optional trailing icon
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}
@Composable
fun BoxScope.BottomPlayer(
    title: String,
    currentProgress: Float,
    totalDuration: Float,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSliderChange: (Float) -> Unit,
    onOpenPlayer: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00C6FF),
            Color(0xFF0072FF),
            Color(0xFF6A11CB),
            Color(0xFF2575FC)
        )
    )
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .clickable { onOpenPlayer() }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black.copy(alpha = 0.6f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPrevious) {
                            Icon(
                                Icons.Default.SkipPrevious,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color.White, Color(0xFF00C6FF))
                                    )
                                )
                                .clickable(onClick = onPlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black
                            )
                        }
                        IconButton(onClick = onNext) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Slider(
                    value = currentProgress,
                    onValueChange = onSliderChange,
                    valueRange = 0f..totalDuration,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.Gray.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.height(20.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        Util.calculateDuration(currentProgress.toLong()),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        Util.calculateDuration(totalDuration.toLong()),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionRequestScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Access to your music is required to enjoy Rytham.",
            color = Color.White,
            textAlign = TextAlign.Center,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRequestPermission,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
        ) {
            Text("Grant Permission")
        }
    }
}