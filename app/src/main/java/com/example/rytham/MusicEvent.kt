package com.example.rytham

import com.example.rytham.models.MusicData

sealed interface MusicEvent {
    data class Start(val musicFile: MusicData) : MusicEvent

    object Play : MusicEvent
    object Pause : MusicEvent
    object Next : MusicEvent
    object Previous : MusicEvent

    data class SliderChange(val duration: Float) : MusicEvent
}