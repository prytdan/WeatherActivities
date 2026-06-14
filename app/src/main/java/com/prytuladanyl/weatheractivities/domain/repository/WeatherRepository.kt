package com.prytuladanyl.weatheractivities.domain.repository

import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast

interface WeatherRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>>
}
