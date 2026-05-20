package com.javohir.bilimdaftar.domain.model

data class Note(
    val id: String,
    val title: String,
    val description: String,
    val category: NoteCategory,
    val timestamp: Long
)
