package com.javohir.bilimdaftar.presentation.note

import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory

data class NoteState(
    val category: NoteCategory = NoteCategory.KOTLIN,
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val errorReason: String? = null
)
