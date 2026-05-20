package com.javohir.bilimdaftar.domain.usecase

import com.javohir.bilimdaftar.domain.repository.NoteRepository
import javax.inject.Inject

class SyncPendingNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke() = repository.syncPendingNotes()
}
