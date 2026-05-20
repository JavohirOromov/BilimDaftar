package com.javohir.bilimdaftar.domain.usecase

import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note) = repository.deleteNote(note)
}
