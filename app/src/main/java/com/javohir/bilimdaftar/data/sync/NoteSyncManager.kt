package com.javohir.bilimdaftar.data.sync

import com.javohir.bilimdaftar.domain.repository.NoteRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteSyncManager @Inject constructor(
    private val repository: NoteRepository
) {
    suspend fun sync() = repository.syncPendingNotes()
}
