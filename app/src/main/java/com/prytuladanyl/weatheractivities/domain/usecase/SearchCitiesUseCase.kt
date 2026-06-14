package com.prytuladanyl.weatheractivities.domain.usecase

import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository

class SearchCitiesUseCase(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return Result.success(emptyList())
        return repository.searchCities(normalizedQuery)
    }
}
