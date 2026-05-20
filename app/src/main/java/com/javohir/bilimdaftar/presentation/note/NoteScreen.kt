package com.javohir.bilimdaftar.presentation.note

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.javohir.bilimdaftar.domain.model.Note
import com.javohir.bilimdaftar.domain.model.NoteCategory
import com.javohir.bilimdaftar.presentation.component.NoteDetailDialog
import com.javohir.bilimdaftar.presentation.component.NoteEditorDialog
import com.javohir.bilimdaftar.presentation.component.SwipeNoteItem
import com.javohir.bilimdaftar.presentation.mapper.bannerIconRes
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    category: NoteCategory,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreate by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var previewNote by remember { mutableStateOf<Note?>(null) }
    var deleteCandidate by remember { mutableStateOf<Note?>(null) }
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = state.isRefreshing)

    LaunchedEffect(category) {
        viewModel.onIntent(NoteIntent.ChangeCategory(category))
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            if (event is NoteEvent.ShowToast) {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    if (showCreate) {
        NoteEditorDialog(
            onDismiss = { showCreate = false },
            onSave = { title, description ->
                viewModel.onIntent(NoteIntent.Add(title, description))
                showCreate = false
            }
        )
    }

    editingNote?.let { note ->
        NoteEditorDialog(
            initialTitle = note.title,
            initialDescription = note.description,
            onDismiss = { editingNote = null },
            onSave = { title, description ->
                viewModel.onIntent(NoteIntent.Update(note, title, description))
                editingNote = null
            }
        )
    }

    previewNote?.let { note ->
        NoteDetailDialog(
            note = note,
            onDismiss = { previewNote = null }
        )
    }

    deleteCandidate?.let { note ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Note o'chirilsinmi?") },
            text = { Text("\"${note.title}\" note o'chiriladi.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onIntent(NoteIntent.Delete(note))
                        deleteCandidate = null
                    }
                ) { Text("O'chirish") }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Bekor qilish") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(
                category.title,
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            )
            })
                 },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) {
                Icon(Icons.Default.Add, contentDescription = "Qo'shish")
            }
        }
    ) { padding ->
        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = { viewModel.onIntent(NoteIntent.Refresh) },
            modifier = Modifier.padding(padding)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    return@Box
                }

                if (state.notes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Image(
                                painter = painterResource(id = category.bannerIconRes()),
                                contentDescription = "${category.title} banner",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Text(
                            text = "Hozircha note yo'q",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    return@Box
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    state.errorMessage?.let { message ->
                        Text(
                            text = message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 12.dp, end = 12.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    state.errorReason?.let { reason ->
                        Text(
                            text = reason,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = category.bannerIconRes()),
                                    contentDescription = "${category.title} banner",
                                    modifier = Modifier.fillMaxWidth(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                        items(state.notes, key = { it.id }) { note ->
                            SwipeNoteItem(
                                note = note,
                                onEdit = { editingNote = it },
                                onOpen = { previewNote = it },
                                onDelete = { deleteCandidate = it }
                            )
                        }
                    }
                }
            }
        }
    }
}
