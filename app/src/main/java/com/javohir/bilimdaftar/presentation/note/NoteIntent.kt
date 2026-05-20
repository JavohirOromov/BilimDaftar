package com.javohir.bilimdaftar.presentation.note

import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory

sealed interface NoteIntent {
    data class ChangeCategory(val category: NoteCategory) : NoteIntent
    data object Load : NoteIntent
    data object Refresh : NoteIntent
    data class Add(val title: String, val description: String) : NoteIntent
    data class Update(val note: Note, val title: String, val description: String) : NoteIntent
    data class Delete(val note: Note) : NoteIntent
}
