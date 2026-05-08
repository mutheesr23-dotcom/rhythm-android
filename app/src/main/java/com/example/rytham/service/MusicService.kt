package com.example.rytham.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.rytham.MainActivity
import com.example.rytham.models.MusicData
import com.example.rytham.R
import com.example.rytham.Util
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MusicService: Service() {
    private val CHANNEL_ID = "MusicPlayerChannel"

    private lateinit var mediaPlayer: MediaPlayer
    private var scope = CoroutineScope(Dispatchers.Default)

    val playerStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                val playerState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    it.getParcelableExtra(Util.PLAYER, PlayerState::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    it.getParcelableExtra(Util.PLAYER)
                }
                playerState?.let { play ->
                    onPlayerAction(play)
                }
            }
        }
    }
    val sliderChangeReceiver = object : BroadcastReceiver(){
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                val value = it.getFloatExtra(Util.SLIDER_CHANGE_VALUE, 0f)
                updateDuration(value)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        mediaPlayer = MediaPlayer()
        createNotificationChannel()
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startNotification()

        val playerFilter = IntentFilter(Util.PLAYER_STATE_CHANNEL)
        val sliderFilter = IntentFilter(Util.SLIDER_STATE_CHANNEL)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            registerReceiver(
                playerStateReceiver,
                playerFilter,
                null,
                null,
                Context.RECEIVER_NOT_EXPORTED
            )

            registerReceiver(
                sliderChangeReceiver,
                sliderFilter,
                null,
                null,
                Context.RECEIVER_NOT_EXPORTED
            )

        } else {
            registerReceiver(playerStateReceiver, playerFilter)
            registerReceiver(sliderChangeReceiver, sliderFilter)
        }

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Music Player Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mediaPlayer.isPlaying){
            mediaPlayer.stop()
        }
        mediaPlayer.release()
        scope.cancel()
        unregisterReceiver(playerStateReceiver)
        unregisterReceiver(sliderChangeReceiver)
    }
    


    private fun onPlayerAction(state : PlayerState){
        scope.launch {
            when(state.action){
                PlayerAction.PLAY -> {
                    mediaPlayer.start()
                    sendBroadcast(Intent(Util.PROGRESS_CHANNEL).apply {
                        putExtra("action", "Play")
                        putExtra("currentPosition", mediaPlayer.currentPosition.toLong())
                        putExtra("duration", mediaPlayer.duration.toLong())
                    })
                }
                PlayerAction.PAUSE -> {
                    mediaPlayer.pause()
                    sendBroadcast(Intent(Util.PROGRESS_CHANNEL).apply {
                        putExtra("action", "Pause")
                        putExtra("currentPosition", mediaPlayer.currentPosition.toLong())
                        putExtra("duration", mediaPlayer.duration.toLong())
                    })
                }
                PlayerAction.START,
                PlayerAction.NEXT ,
                PlayerAction.PREVIOUS -> changeMediaSource(state.music)
            }
        }
    }

    private fun changeMediaSource(mediaFile: MusicData?){
        mediaFile?.let {
            try {
                if (mediaPlayer.isPlaying){
                    mediaPlayer.stop()
                }
                mediaPlayer.reset()
                mediaPlayer.setDataSource(it.filePath)
                mediaPlayer.isLooping = false
                mediaPlayer.setOnPreparedListener {
                    mediaPlayer.start()
                }
                mediaPlayer.prepareAsync()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateDuration(value: Float) {
        if (value != 0f){
            mediaPlayer.seekTo(value.roundToInt())
        }
    }

    private fun startNotification(){
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingInt : PendingIntent = PendingIntent
            .getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Playing Audio")
            .setContentText("Your audio is playing in the background")
            .setSmallIcon(R.drawable.play_arrow)
            .setContentIntent(pendingInt)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(1, notification)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}