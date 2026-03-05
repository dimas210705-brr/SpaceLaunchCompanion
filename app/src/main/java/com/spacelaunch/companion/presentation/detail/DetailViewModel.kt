package com.spacelaunch.companion.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spacelaunch.companion.domain.model.Launch
import com.spacelaunch.companion.domain.model.Resource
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

data class DetailUiState(
    val launch: Launch? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isFavorite: Boolean = false
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LaunchRepository
) : ViewModel() {

    private val launchId: String = checkNotNull(savedStateHandle["launchId"])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadDetails()
        observeFavorite()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getLaunchDetails(launchId)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            launch = result.data,
                            isLoading = false,
                            isFavorite = result.data.isFavorite
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            repository.toggleFavorite(launchId)
        }
    }

    private fun observeFavorite() {
        repository.isFavorite(launchId).onEach { isFav ->
            _uiState.update { it.copy(isFavorite = isFav) }
        }.launchIn(viewModelScope)
    }
}
