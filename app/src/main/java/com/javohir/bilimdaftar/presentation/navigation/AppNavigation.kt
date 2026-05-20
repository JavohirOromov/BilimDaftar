package com.javohir.bilimdaftar.presentation.navigation

import com.javohir.bilimdaftar.R
import com.javohir.bilimdaftar.domain.model.NoteCategory

enum class AppDestination(
    val route: String,
    val title: String,
    val icon: Int,
    val category: NoteCategory
) {
    KOTLIN(route = "kotlin", title = "Kotlin", icon = R.drawable.kotlin_ic, category = NoteCategory.KOTLIN),
    JAVA(route = "java", title = "Java", icon = R.drawable.java_ic, category = NoteCategory.JAVA),
    UI(route = "ui", title = "UI", icon = R.drawable.compose_ic, category = NoteCategory.UI),
    ANDROID(route = "android", title = "Android", icon = R.drawable.android_ic, category = NoteCategory.ANDROID),
    PROGRAMMING(route = "programming", title = "Coding", icon = R.drawable.programming_ic, category = NoteCategory.PROGRAMMING)
}
