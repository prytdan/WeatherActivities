package com.prytuladanyl.weatheractivities.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prytuladanyl.weatheractivities.domain.model.ActivityRecommendation
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.usecase.GetActivityRankingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ActivityRankingViewModel(
    private val getActivityRankings: GetActivityRankingsUseCase
) : ViewModel() {
    private var rankingJob: Job? = null

    private val _selectedCity = MutableStateFlow<City?>(null)
    val selectedCity: StateFlow<City?> = _selectedCity.asStateFlow()

    private val _uiState = MutableStateFlow<UiState<List<ActivityRecommendation>>>(UiState.Idle)
    val uiState: StateFlow<UiState<List<ActivityRecommendation>>> = _uiState.asStateFlow()

    fun loadForCity(city: City) {
        rankingJob?.cancel()
        _selectedCity.value = city
        rankingJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            getActivityRankings(city)
                .onSuccess { recommendations ->
                    if (_selectedCity.value?.id != city.id) return@onSuccess
                    _uiState.value = if (recommendations.isEmpty()) {
                        UiState.Empty("No forecast data was available for ${city.name}.")
                    } else {
                        UiState.Loaded(recommendations)
                    }
                }
                .onFailure { throwable ->
                    if (_selectedCity.value?.id != city.id) return@onFailure
                    _uiState.value = UiState.Error(throwable.userMessage("Could not load the 7-day forecast."))
                }
        }
    }
}
