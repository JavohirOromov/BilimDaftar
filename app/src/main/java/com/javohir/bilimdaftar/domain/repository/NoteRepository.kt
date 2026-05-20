package com.javohir.bilimdaftar.domain.repository

import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(category: NoteCategory): Flow<List<Note>>
    suspend fun refresh(category: NoteCategory)
    suspend fun addNote(note: Note)
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun syncPendingNotes()
}
