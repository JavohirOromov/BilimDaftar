package com.javohir.bilimdaftar.presentation.note

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javohir.bilimdaftar.data.sync.NetworkMonitor
import com.javohir.bilimdaftar.data.sync.NoteSyncManager
import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import com.javohir.bilimdaftar.domain.usecase.AddNoteUseCase
import com.javohir.bilimdaftar.domain.usecase.DeleteNoteUseCase
import com.javohir.bilimdaftar.domain.usecase.ObserveNotesUseCase
import com.javohir.bilimdaftar.domain.usecase.RefreshNotesUseCase
import com.javohir.bilimdaftar.domain.usecase.UpdateNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val observeNotesUseCase: ObserveNotesUseCase,
    private val refreshNotesUseCase: RefreshNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val syncManager: NoteSyncManager,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {
    private val _state = MutableStateFlow(NoteState(isLoading = true))
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<NoteEvent>()
    val events = _events.asSharedFlow()

    private var currentCategory: NoteCategory = NoteCategory.KOTLIN
    private var observeJob: Job? = null
    private var refreshJob: Job? = null

    fun onIntent(intent: NoteIntent) {
        when (intent) {
            is NoteIntent.ChangeCategory -> changeCategory(intent.category)
            NoteIntent.Load -> load()
            NoteIntent.Refresh -> refresh()
            is NoteIntent.Add -> add(intent.title, intent.description)
            is NoteIntent.Update -> update(intent.note, intent.title, intent.description)
            is NoteIntent.Delete -> delete(intent.note)
        }
    }

    private fun changeCategory(category: NoteCategory) {
        if (category == currentCategory && observeJob != null) return
        currentCategory = category
        _state.update {
            it.copy(
                category = category,
                notes = emptyList(),
                isLoading = true,
                errorMessage = null,
                errorReason = null
            )
        }
        load()
    }

    private fun load() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            observeNotesUseCase(currentCategory).collectLatest { notes ->
                _state.update {
                    it.copy(
                        notes = notes,
                        isLoading = false,
                        errorMessage = null,
                        errorReason = null
                    )
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                syncManager.sync()
                refreshNotesUseCase(currentCategory)
            }
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, errorMessage = null, errorReason = null) }
            runCatching {
                syncManager.sync()
                refreshNotesUseCase(currentCategory)
            }.onFailure { throwable ->
                val hasLocalData = _state.value.notes.isNotEmpty()
                _state.update {
                    it.copy(
                        errorMessage = "Yangilashda xatolik",
                        errorReason = throwable.errorReason()
                    )
                }
                val message = when {
                    !networkMonitor.isOnline() -> "Internet yo'q: lokal ma'lumotlar ko'rsatildi"
                    hasLocalData -> "Server bilan sinxronlashmadi, lokal ma'lumotlar ishlatilmoqda"
                    else -> "Ma'lumotlar yangilanmadi"
                }
                _events.emit(NoteEvent.ShowToast(message))
            }

            delay(700)
            _state.update { it.copy(isRefreshing = false, isLoading = false) }
        }
    }

    private fun add(title: String, description: String) {
        viewModelScope.launch {
            val wasOnlineAtStart = networkMonitor.isOnline()
            val message = if (wasOnlineAtStart) {
                "Internet bor: note lokalga saqlandi, Firebase ga yuborilmoqda"
            } else {
                "Internet yo'q: note local bazaga saqlandi (sync kutilmoqda)"
            }
            _events.emit(NoteEvent.ShowToast(message))

            runCatching {
                addNoteUseCase(
                    Note(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        description = description,
                        category = currentCategory,
                        timestamp = System.currentTimeMillis()
                    )
                )
                if (wasOnlineAtStart) {
                    _events.emit(NoteEvent.ShowToast("Firebasega muvaffaqiyatli yuborildi"))
                }
            }.onFailure { throwable ->
                _events.emit(NoteEvent.ShowToast("Firebasega yuborilmadi: ${throwable.errorReason()}"))
            }
        }
    }

    private fun update(note: Note, title: String, description: String) {
        viewModelScope.launch {
            runCatching {
                updateNoteUseCase(
                    note.copy(
                        title = title,
                        description = description
                    )
                )
                _events.emit(NoteEvent.ShowToast("Note yangilandi"))
            }.onFailure {
                _events.emit(NoteEvent.ShowToast("Yangilashda xatolik"))
            }
        }
    }

    private fun delete(note: Note) {
        viewModelScope.launch {
            runCatching {
                deleteNoteUseCase(note)
                _events.emit(NoteEvent.ShowToast("Note o'chirildi"))
            }.onFailure {
                _events.emit(NoteEvent.ShowToast("O'chirishda xatolik"))
            }
        }
    }
}

private fun Throwable.errorReason(): String {
    val root = generateSequence(this) { it.cause }.last()
    val type = root::class.simpleName ?: "UnknownError"
    val detail = root.message ?: "Noma'lum sabab"
    return "$type: $detail"
}
