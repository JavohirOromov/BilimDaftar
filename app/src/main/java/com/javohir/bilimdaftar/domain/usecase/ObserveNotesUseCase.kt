package com.javohir.bilimdaftar.domain.usecase

import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import com.javohir.bilimdaftar.domain.repository.NoteRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(category: NoteCategory): Flow<List<Note>> = repository.observeNotes(category)
}
