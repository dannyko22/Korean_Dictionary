package com.koreandictionary.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.koreandictionary.app.data.dictionary.DictionaryRepository
import com.koreandictionary.app.data.local.FavoriteDao
import com.koreandictionary.app.data.local.FavoriteEntity
import com.koreandictionary.app.data.local.SearchHistoryDao
import com.koreandictionary.app.data.local.SearchHistoryEntity
import com.koreandictionary.app.data.model.DictionaryEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val query: String = "",
    val results: List<DictionaryEntry> = emptyList(),
    val isSearching: Boolean = false,
    val totalWordCount: Int = 0,
    val favoriteIds: Set<Int> = emptySet(),
    val recentSearches: List<String> = emptyList(),
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class DictionaryViewModel(
    private val dictionaryRepository: DictionaryRepository,
    private val favoriteDao: FavoriteDao,
    private val searchHistoryDao: SearchHistoryDao,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _isSearching = MutableStateFlow(false)
    private val _totalWordCount = MutableStateFlow(0)

    private val searchResults: StateFlow<List<DictionaryEntry>> = _query
        .debounce(150)
        .distinctUntilChanged()
        .mapLatest { q ->
            val trimmed = q.trim()
            if (trimmed.isEmpty()) {
                _isSearching.value = false
                emptyList()
            } else {
                _isSearching.value = true
                val list = dictionaryRepository.search(trimmed)
                _isSearching.value = false
                list
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = favoriteDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val favoriteIds: StateFlow<Set<Int>> = favoriteDao.observeFavoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val recentSearches: StateFlow<List<String>> = searchHistoryDao.observeRecent(12)
        .map { list -> list.map { it.query } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<DictionaryUiState> = combine(
        _query,
        searchResults,
        _isSearching,
        _totalWordCount,
        favoriteIds,
        recentSearches,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        DictionaryUiState(
            query = values[0] as String,
            results = values[1] as List<DictionaryEntry>,
            isSearching = values[2] as Boolean,
            totalWordCount = values[3] as Int,
            favoriteIds = values[4] as Set<Int>,
            recentSearches = values[5] as List<String>,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DictionaryUiState())

    private val _selectedEntry = MutableStateFlow<DictionaryEntry?>(null)
    val selectedEntry: StateFlow<DictionaryEntry?> = _selectedEntry.asStateFlow()

    init {
        viewModelScope.launch {
            _totalWordCount.value = runCatching { dictionaryRepository.getTotalCount() }.getOrDefault(0)
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun recordSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            viewModelScope.launch {
                searchHistoryDao.upsert(SearchHistoryEntity(query = trimmed))
            }
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            searchHistoryDao.delete(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            searchHistoryDao.clearAll()
        }
    }

    fun loadEntry(wordId: Int) {
        viewModelScope.launch {
            _selectedEntry.value = dictionaryRepository.getById(wordId)
        }
    }

    fun toggleFavorite(entry: DictionaryEntry) {
        viewModelScope.launch {
            if (favoriteIds.value.contains(entry.id)) {
                favoriteDao.deleteByWordId(entry.id)
            } else {
                favoriteDao.upsert(
                    FavoriteEntity(
                        wordId = entry.id,
                        english = entry.english,
                        korean = entry.korean,
                    )
                )
            }
        }
    }

    fun removeFavorite(wordId: Int) {
        viewModelScope.launch {
            favoriteDao.deleteByWordId(wordId)
        }
    }

    companion object {
        fun factory(
            dictionaryRepository: DictionaryRepository,
            favoriteDao: FavoriteDao,
            searchHistoryDao: SearchHistoryDao,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DictionaryViewModel(dictionaryRepository, favoriteDao, searchHistoryDao) as T
            }
        }
    }
}
