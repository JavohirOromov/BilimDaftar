package com.javohir.bilimdaftar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val timestamp: Long,
    val syncStatus: SyncStatus
)
