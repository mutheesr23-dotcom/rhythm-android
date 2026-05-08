package com.example.rytham

import com.example.rytham.models.MusicData
import com.example.rytham.service.PlayerState

data class MusicState(
    val musicList : MutableList<MusicData> = mutableListOf(),
    val playerState : PlayerState? = null,
    val sliderState: Float = 0f,
)
