package com.javohir.bilimdaftar.domain.model

enum class NoteCategory(val title: String) {
    KOTLIN("Kotlin"),
    JAVA("Java"),
    UI("UI"),
    ANDROID("Android"),
    PROGRAMMING("Programming");

    companion object {
        fun fromStorage(value: String): NoteCategory {
            return when (value.uppercase()) {
                else -> entries.firstOrNull { it.name == value.uppercase() } ?: KOTLIN
            }
        }
    }
}