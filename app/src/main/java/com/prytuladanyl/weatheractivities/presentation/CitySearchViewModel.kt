package com.prytuladanyl.weatheractivities.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class CitySearchViewModel(
    private val searchCities: SearchCitiesUseCase
) : ViewModel() {
    private var searchJob: Job? = null

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<List<City>>>(UiState.Idle)
    val uiState: StateFlow<UiState<List<City>>> = _uiState.asStateFlow()

    fun onQueryChanged(query: String) {
        _query.value = query
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.value = UiState.Idle
        }
    }

    fun search() {
        val currentQuery = query.value.trim()
        searchJob?.cancel()
        if (currentQuery.length < 2) {
            _uiState.value = UiState.Empty("Enter at least 2 characters to search for a city.")
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            searchCities(currentQuery)
                .onSuccess { cities ->
                    if (currentQuery != query.value.trim()) return@onSuccess
                    _uiState.value = if (cities.isEmpty()) {
                        UiState.Empty("No matching cities found.")
                    } else {
                        UiState.Loaded(cities)
                    }
                }
                .onFailure { throwable ->
                    if (currentQuery != query.value.trim()) return@onFailure
                    _uiState.value = UiState.Error(throwable.userMessage("Could not search cities."))
                }
        }
    }
}
