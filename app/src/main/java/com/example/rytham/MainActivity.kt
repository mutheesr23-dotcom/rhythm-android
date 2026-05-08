package com.example.rytham

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rytham.screens.MainMusicScreen
import com.example.rytham.screens.MusicListScreen
import com.example.rytham.screens.SplashScreen
import com.example.rytham.service.MusicService
import com.example.rytham.ui.theme.RythamTheme

class MainActivity : ComponentActivity() {

    private val musicViewModel by viewModels<MusicViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(Intent(this, MusicService::class.java))
            } else {
                startService(Intent(this, MusicService::class.java))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

//        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            RythamTheme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(onFinished = { 
                        showSplash = false 
                    })
                } else {
//                    MusicListScreen(
//                        musicViewModel = musicViewModel,
//                        onSelectedAudio = { musicEvent ->
//                            musicViewModel.onAction(musicEvent)
//
//                            if (musicEvent is MusicEvent.SliderChange) {
//                                sendBroadcast(Intent(Util.SLIDER_STATE_CHANNEL).apply {
//                                    putExtra(Util.SLIDER_CHANGE_VALUE, musicEvent.duration)
//                                })
//                            } else {
//                                val currentState = musicViewModel.musicState.value
//                                sendBroadcast(Intent(Util.PLAYER_STATE_CHANNEL).apply {
//                                    putExtra("player", currentState.playerState)
//                                })
//                            }
//                        }
//                    )

                    MainMusicScreen(
                        musicViewModel = musicViewModel,

                        onEvent = { musicEvent ->

                            // ✅ 1. Update ViewModel
                            musicViewModel.onAction(musicEvent)

                            // ✅ 2. Send Broadcast to Service
                            when (musicEvent) {

                                is MusicEvent.SliderChange -> {
                                    sendBroadcast(
                                        Intent(Util.SLIDER_STATE_CHANNEL).apply {
                                            putExtra(
                                                Util.SLIDER_CHANGE_VALUE,
                                                musicEvent.duration
                                            )
                                        }
                                    )
                                }

                                else -> {
                                    sendBroadcast(
                                        Intent(Util.PLAYER_STATE_CHANNEL).apply {
                                            putExtra(
                                                "player",
                                                musicViewModel.musicState.value.playerState
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
        musicViewModel.setContentResolver(contentResolver)
        musicViewModel.setContext(this)
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(Util.PROGRESS_CHANNEL)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                musicViewModel.progressReceiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            registerReceiver(musicViewModel.progressReceiver, filter)
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(musicViewModel.progressReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}