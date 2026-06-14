package com.prytuladanyl.weatheractivities.data.api

import com.prytuladanyl.weatheractivities.data.dto.CityDto
import com.prytuladanyl.weatheractivities.data.dto.ForecastDto

interface WeatherApiDataSource {
    suspend fun searchCities(query: String): List<CityDto>
    suspend fun getForecast(latitude: Double, longitude: Double): ForecastDto
}
