package com.spacelaunch.companion.presentation.launches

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

data class LaunchesUiState(
    val launches: List<Launch> = emptyList(),
    val filteredLaunches: List<Launch> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedAgency: String? = null,
    val selectedCountry: String? = null,
    val availableAgencies: List<String> = emptyList(),
    val availableCountries: List<String> = emptyList(),
    val favoriteIds: Set<String> = emptySet()
)

@HiltViewModel
class LaunchesViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LaunchesUiState())
    val uiState: StateFlow<LaunchesUiState> = _uiState.asStateFlow()

    init {
        loadLaunches()
        observeFilters()
        observeFavorites()
    }

    fun loadLaunches() {
        repository.getUpcomingLaunches(
            search = _uiState.value.searchQuery.ifBlank { null }
        ).onEach { resource ->
            when (resource) {
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true, error = null) }
                }
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            launches = resource.data,
                            isLoading = false,
                            error = null
                        )
                    }
                    applyFilters()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = resource.message) }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun loadMore() {
        if (_uiState.value.isLoadingMore) return

        repository.loadMoreLaunches(
            search = _uiState.value.searchQuery.ifBlank { null }
        ).onEach { resource ->
            when (resource) {
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoadingMore = true) }
                }
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            launches = state.launches + resource.data,
                            isLoadingMore = false
                        )
                    }
                    applyFilters()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoadingMore = false) }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            applyFilters()
        }
    }

    fun onSearchSubmit() {
        loadLaunches()
    }

    fun onAgencyFilterSelected(agency: String?) {
        _uiState.update { it.copy(selectedAgency = agency) }
        applyFilters()
    }

    fun onCountryFilterSelected(country: String?) {
        _uiState.update { it.copy(selectedCountry = country) }
        applyFilters()
    }

    fun clearFilters() {
        _uiState.update { it.copy(selectedAgency = null, selectedCountry = null, searchQuery = "") }
        loadLaunches()
    }

    fun toggleFavorite(launchId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(launchId)
        }
    }

    private fun observeFilters() {
        repository.getAvailableAgencies().onEach { agencies ->
            _uiState.update { it.copy(availableAgencies = agencies) }
        }.launchIn(viewModelScope)

        repository.getAvailableCountries().onEach { countries ->
            _uiState.update { it.copy(availableCountries = countries) }
        }.launchIn(viewModelScope)
    }

    private fun observeFavorites() {
        repository.getFavoriteLaunches().onEach { favs ->
            val ids = favs.map { it.id }.toSet()
            _uiState.update { it.copy(favoriteIds = ids) }
            applyFilters()
        }.launchIn(viewModelScope)
    }

    private fun applyFilters() {
        _uiState.update { state ->
            val filtered = state.launches.filter { launch ->
                val matchesAgency = state.selectedAgency == null ||
                    launch.agency?.name == state.selectedAgency
                val matchesCountry = state.selectedCountry == null ||
                    launch.pad?.locationCountryCode == state.selectedCountry
                matchesAgency && matchesCountry
            }.map { launch ->
                launch.copy(isFavorite = launch.id in state.favoriteIds)
            }
            state.copy(filteredLaunches = filtered)
        }
    }
}
