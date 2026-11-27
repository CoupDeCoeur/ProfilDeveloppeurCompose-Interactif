package com.example.profildeveloppeurcompose

import com.example.profildeveloppeurcompose.data.DeveloperProfile
import com.example.profildeveloppeurcompose.data.Project

data class ProfileUiState(
    val profile: DeveloperProfile,
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val visibleProjects: List<Project> = profile.projects
)