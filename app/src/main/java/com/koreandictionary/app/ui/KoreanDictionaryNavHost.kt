package com.koreandictionary.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.koreandictionary.app.ads.AdBanner
import com.koreandictionary.app.ui.screens.DictionaryScreen
import com.koreandictionary.app.ui.screens.FavoritesScreen
import com.koreandictionary.app.ui.screens.MoreScreen
import com.koreandictionary.app.ui.screens.NoteEditorScreen
import com.koreandictionary.app.ui.screens.NotepadListScreen
import com.koreandictionary.app.ui.screens.WordDetailScreen
import com.koreandictionary.app.ui.viewmodel.DictionaryViewModel
import com.koreandictionary.app.ui.viewmodel.NotepadViewModel
import com.koreandictionary.app.ui.viewmodel.SettingsViewModel

private enum class TopLevelTab(
    val route: String,
    val label: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    SEARCH("search", "Search", "Korean Dictionary", Icons.Filled.Search, Icons.Outlined.Search),
    FAVORITES("favorites", "Saved", "Saved Words", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    NOTEPAD("notepad", "Notepad", "Notepad", Icons.Filled.Description, Icons.Outlined.Description),
    MORE("more", "More", "More", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz),
}

private const val ROUTE_WORD_DETAIL = "word/{wordId}"
private const val ROUTE_NOTE_EDITOR = "note/{noteId}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KoreanDictionaryAppRoot(
    dictionaryViewModel: DictionaryViewModel,
    notepadViewModel: NotepadViewModel,
    settingsViewModel: SettingsViewModel,
    isTtsReady: Boolean,
    canRequestAds: Boolean,
    isPrivacyOptionsRequired: Boolean,
    onSpeakKorean: (String) -> Boolean,
    onOpenPrivacyOptions: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val currentTopLevelTab = TopLevelTab.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    val dictionaryUiState by dictionaryViewModel.uiState.collectAsStateWithLifecycle()
    val favorites by dictionaryViewModel.favorites.collectAsStateWithLifecycle()
    val selectedEntry by dictionaryViewModel.selectedEntry.collectAsStateWithLifecycle()
    val notes by notepadViewModel.notes.collectAsStateWithLifecycle()
    val preferences by settingsViewModel.preferences.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (currentTopLevelTab != null) {
                TopAppBar(title = { Text(currentTopLevelTab.title) })
            }
        },
        bottomBar = {
            if (currentTopLevelTab != null) {
                Column {
                    if (canRequestAds) {
                        AdBanner()
                    }
                    NavigationBar {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentTopLevelTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelTab.SEARCH.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelTab.SEARCH.route) {
                DictionaryScreen(
                    uiState = dictionaryUiState,
                    onQueryChange = dictionaryViewModel::onQueryChange,
                    onClearQuery = dictionaryViewModel::clearQuery,
                    onEntryClick = { entry ->
                        navController.navigate("word/${entry.id}")
                    },
                    onToggleFavorite = dictionaryViewModel::toggleFavorite,
                    onRecentSearchClick = dictionaryViewModel::onQueryChange,
                    onRemoveRecentSearch = dictionaryViewModel::removeRecentSearch,
                    onClearRecentSearches = dictionaryViewModel::clearRecentSearches,
                    onSubmitSearch = dictionaryViewModel::recordSearch,
                )
            }

            composable(TopLevelTab.FAVORITES.route) {
                FavoritesScreen(
                    favorites = favorites,
                    isTtsReady = isTtsReady,
                    onItemClick = { wordId -> navController.navigate("word/$wordId") },
                    onRemoveFavorite = dictionaryViewModel::removeFavorite,
                    onSpeakKorean = onSpeakKorean,
                )
            }

            composable(TopLevelTab.NOTEPAD.route) {
                NotepadListScreen(
                    notes = notes,
                    onNewNote = { navController.navigate("note/0") },
                    onNoteClick = { noteId -> navController.navigate("note/$noteId") },
                    onDeleteNote = { note -> notepadViewModel.deleteNote(note.id) },
                    onRestoreNote = notepadViewModel::restoreNote,
                )
            }

            composable(TopLevelTab.MORE.route) {
                MoreScreen(
                    preferences = preferences,
                    isPrivacyOptionsRequired = isPrivacyOptionsRequired,
                    onThemeModeChange = settingsViewModel::setThemeMode,
                    onDynamicColorChange = settingsViewModel::setDynamicColor,
                    onOpenPrivacyOptions = onOpenPrivacyOptions,
                )
            }

            composable(
                route = ROUTE_WORD_DETAIL,
                arguments = listOf(navArgument("wordId") { type = NavType.IntType }),
            ) { entry ->
                val wordId = entry.arguments?.getInt("wordId") ?: -1
                LaunchedEffect(wordId) {
                    if (wordId >= 0) {
                        dictionaryViewModel.loadEntry(wordId)
                    }
                }
                WordDetailScreen(
                    entry = selectedEntry?.takeIf { it.id == wordId },
                    isFavorite = dictionaryUiState.favoriteIds.contains(wordId),
                    isTtsReady = isTtsReady,
                    onNavigateBack = { navController.popBackStack() },
                    onToggleFavorite = dictionaryViewModel::toggleFavorite,
                    onSpeakKorean = onSpeakKorean,
                )
            }

            composable(
                route = ROUTE_NOTE_EDITOR,
                arguments = listOf(navArgument("noteId") { type = NavType.LongType }),
            ) { entry ->
                val noteId = entry.arguments?.getLong("noteId") ?: 0L
                NoteEditorScreen(
                    noteId = noteId,
                    loadNote = notepadViewModel::getNoteById,
                    onSaveAndClose = { id, title, body ->
                        notepadViewModel.saveNote(id, title, body)
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}
