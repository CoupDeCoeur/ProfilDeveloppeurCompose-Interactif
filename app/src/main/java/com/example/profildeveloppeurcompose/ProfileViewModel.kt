package com.example.profildeveloppeurcompose

import androidx.lifecycle.ViewModel
import com.example.profildeveloppeurcompose.data.Project
import com.example.profildeveloppeurcompose.data.sampleAndroidJuniorProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(profile = sampleAndroidJuniorProfile())
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            updateVisibleProjects(state.copy(searchQuery = query))
        }
    }

    fun onToggleFavoriteFilter() {
        _uiState.update { state ->
            updateVisibleProjects(state.copy(showOnlyFavorites = !state.showOnlyFavorites))
        }
    }

    fun onFavoriteClick(projectId: Int) {
        _uiState.update { state ->
            val newFavorites = if (projectId in state.favoriteProjectIds) {
                state.favoriteProjectIds - projectId
            } else {
                state.favoriteProjectIds + projectId
            }
            updateVisibleProjects(state.copy(favoriteProjectIds = newFavorites))
        }
    }

    private fun updateVisibleProjects(state: ProfileUiState): ProfileUiState {
        return state.copy(
            visibleProjects = filterProjects(
                projects = state.profile.projects,
                searchQuery = state.searchQuery,
                showOnlyFavorites = state.showOnlyFavorites,
                favoriteProjectIds = state.favoriteProjectIds
            )
        )
    }
}

fun filterProjects(
    projects: List<Project>,
    searchQuery: String,
    showOnlyFavorites: Boolean,
    favoriteProjectIds: Set<Int>
): List<Project> {
    val query = searchQuery.trim()
    return projects.filter { project ->
        val matchesSearch = query.isEmpty() ||
                project.title.contains(query, ignoreCase = true) ||
                project.description.contains(query, ignoreCase = true) ||
                project.technologies.any { technology -> technology.contains(query, ignoreCase = true) }
        val matchesFavorites = !showOnlyFavorites || project.id in favoriteProjectIds
        matchesSearch && matchesFavorites
    }
}