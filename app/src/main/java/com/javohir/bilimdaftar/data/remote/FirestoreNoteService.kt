package com.javohir.bilimdaftar.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class FirestoreNote(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val timestamp: Long = 0L
)

@Singleton
class FirestoreNoteService @Inject constructor(
    firestore: FirebaseFirestore
) {
    private val notes = firestore.collection("notes")

    suspend fun getNotesByCategory(category: NoteCategory): List<Note> {
        return notes.whereEqualTo("category", category.name).get().await().documents.mapNotNull { doc ->
            doc.toObject<FirestoreNote>()?.copy(id = doc.id)?.toDomain()
        }
    }

    suspend fun upsert(note: Note) {
        notes.document(note.id).set(
            mapOf(
                "id" to note.id,
                "title" to note.title,
                "description" to note.description,
                "category" to note.category.name,
                "timestamp" to note.timestamp
            )
        ).await()
    }

    suspend fun delete(noteId: String) {
        notes.document(noteId).delete().await()
    }
}

private fun FirestoreNote.toDomain(): Note = Note(
    id = id,
    title = title,
    description = description,
    category = NoteCategory.fromStorage(category),
    timestamp = timestamp
)

