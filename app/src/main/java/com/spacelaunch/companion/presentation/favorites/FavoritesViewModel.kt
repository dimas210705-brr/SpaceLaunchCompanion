package com.spacelaunch.companion.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spacelaunch.companion.domain.model.Launch
import com.spacelaunch.companion.domain.repository.LaunchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val favorites: List<Launch> = emptyList(),
    val isEmpty: Boolean = true
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    fun removeFavorite(launchId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(launchId)
        }
    }

    private fun observeFavorites() {
        repository.getFavoriteLaunches().onEach { favorites ->
            _uiState.update {
                it.copy(favorites = favorites, isEmpty = favorites.isEmpty())
            }
        }.launchIn(viewModelScope)
    }
}
