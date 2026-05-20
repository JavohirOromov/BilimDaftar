package com.javohir.bilimdaftar.presentation.note

sealed interface NoteEvent {
    data class ShowToast(val message: String) : NoteEvent
}
