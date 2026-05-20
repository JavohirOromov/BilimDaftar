package com.javohir.bilimdaftar.presentation.mapper

import com.javohir.bilimdaftar.R
import com.javohir.bilimdaftar.domain.model.NoteCategory

fun NoteCategory.bannerIconRes(): Int = when (this) {
    NoteCategory.KOTLIN -> R.drawable.kotlin_img
    NoteCategory.JAVA -> R.drawable.java_img
    NoteCategory.UI -> R.drawable.compose_img
    NoteCategory.ANDROID -> R.drawable.android_img
    NoteCategory.PROGRAMMING -> R.drawable.programming_img
}
