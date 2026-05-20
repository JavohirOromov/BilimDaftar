package com.javohir.bilimdaftar.data.repository

import com.javohir.bilimdaftar.data.local.NoteDao
import com.javohir.bilimdaftar.data.local.SyncStatus
import com.javohir.bilimdaftar.data.mapper.toDomain
import com.javohir.bilimdaftar.data.mapper.toEntity
import com.javohir.bilimdaftar.data.remote.FirestoreNoteService
import com.javohir.bilimdaftar.data.sync.NetworkMonitor
import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import com.javohir.bilimdaftar.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
    private val firestore: FirestoreNoteService,
    private val networkMonitor: NetworkMonitor
) : NoteRepository {

    override fun observeNotes(category: NoteCategory): Flow<List<Note>> {
        return noteDao.observeNotesByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refresh(category: NoteCategory) {
        syncPendingNotes()
        if (!networkMonitor.isOnline()) return
        val remoteNotes = firestore.getNotesByCategory(category)
        noteDao.upsertAll(remoteNotes.map { it.toEntity(SyncStatus.SYNCED) })
    }

    override suspend fun addNote(note: Note) {
        // Har doim avval lokalga yozamiz: UI darhol yangilanadi.
        noteDao.upsert(note.toEntity(SyncStatus.PENDING_CREATE))
        if (!networkMonitor.isOnline()) return

        runCatching {
            firestore.upsert(note)
            noteDao.upsert(note.toEntity(SyncStatus.SYNCED))
        }.onFailure { throwable ->
            // Local holat PENDING_CREATE bo'lib qoladi, keyin sync() yuboradi.
            throw throwable
        }
    }

    override suspend fun updateNote(note: Note) {
        noteDao.upsert(note.toEntity(SyncStatus.PENDING_UPDATE))
        if (!networkMonitor.isOnline()) return

        runCatching {
            firestore.upsert(note)
            noteDao.upsert(note.toEntity(SyncStatus.SYNCED))
        }.onFailure { throwable ->
            // Local holat PENDING_UPDATE bo'lib qoladi.
            throw throwable
        }
    }

    override suspend fun deleteNote(note: Note) {
        if (!networkMonitor.isOnline()) {
            noteDao.upsert(note.toEntity(SyncStatus.PENDING_DELETE))
            return
        }
        runCatching {
            firestore.delete(note.id)
            noteDao.hardDelete(note.id)
        }.onFailure { throwable ->
            noteDao.upsert(note.toEntity(SyncStatus.PENDING_DELETE))
            throw throwable
        }
    }

    override suspend fun syncPendingNotes() {
        if (!networkMonitor.isOnline()) return
        noteDao.getPendingNotes().forEach { pending ->
            when (pending.syncStatus) {
                SyncStatus.PENDING_CREATE, SyncStatus.PENDING_UPDATE -> {
                    firestore.upsert(pending.toDomain())
                    noteDao.upsert(pending.copy(syncStatus = SyncStatus.SYNCED))
                }

                SyncStatus.PENDING_DELETE -> {
                    firestore.delete(pending.id)
                    noteDao.hardDelete(pending.id)
                }

                SyncStatus.SYNCED -> Unit
            }
        }
    }
}
