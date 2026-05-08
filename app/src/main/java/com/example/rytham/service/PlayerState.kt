package com.example.rytham.service

import android.os.Parcelable
import com.example.rytham.models.MusicData
import kotlinx.parcelize.Parcelize

@Parcelize
data class PlayerState(
    val id : Long? = null,
    val music: MusicData? = null,
    var progress: Long? = null,
    var action: PlayerAction = PlayerAction.START
) : Parcelable

enum class PlayerAction{
    START,
    PLAY,
    PAUSE,
    NEXT,
    PREVIOUS
}
