package com.javohir.bilimdaftar.data.mapper

import com.javohir.bilimdaftar.data.local.NoteEntity
import com.javohir.bilimdaftar.data.local.SyncStatus
import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    description = description,
    category = NoteCategory.fromStorage(category),
    timestamp = timestamp
)

fun Note.toEntity(syncStatus: SyncStatus): NoteEntity = NoteEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    timestamp = timestamp,
    syncStatus = syncStatus
)
