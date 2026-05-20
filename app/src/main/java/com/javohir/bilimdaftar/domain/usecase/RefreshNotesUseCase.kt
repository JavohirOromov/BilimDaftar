package com.javohir.bilimdaftar.domain.usecase

import com.javohir.bilimdaftar.domain.model.NoteCategory
import com.javohir.bilimdaftar.domain.repository.NoteRepository
import javax.inject.Inject

class RefreshNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(category: NoteCategory) = repository.refresh(category)
}
