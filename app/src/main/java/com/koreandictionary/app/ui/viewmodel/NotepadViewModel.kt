package com.koreandictionary.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.koreandictionary.app.data.local.NoteDao
import com.koreandictionary.app.data.local.NoteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotepadViewModel(
    private val noteDao: NoteDao,
) : ViewModel() {

    val notes: StateFlow<List<NoteEntity>> = noteDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getById(id)

    fun saveNote(id: Long, title: String, body: String) {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() && cleanBody.isEmpty()) {
            if (id > 0L) {
                viewModelScope.launch { noteDao.deleteById(id) }
            }
            return
        }
        viewModelScope.launch {
            noteDao.upsert(
                NoteEntity(
                    id = if (id > 0L) id else 0L,
                    title = cleanTitle.ifEmpty { "Untitled" },
                    body = body,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            noteDao.deleteById(id)
        }
    }

    fun restoreNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.upsert(note)
        }
    }

    companion object {
        fun factory(noteDao: NoteDao): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotepadViewModel(noteDao) as T
            }
        }
    }
}
