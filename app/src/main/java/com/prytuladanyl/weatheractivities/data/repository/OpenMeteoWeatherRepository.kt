package com.prytuladanyl.weatheractivities.data.repository

import com.prytuladanyl.weatheractivities.data.api.WeatherApiDataSource
import com.prytuladanyl.weatheractivities.data.mapper.toDomain
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository

class OpenMeteoWeatherRepository(
    private val dataSource: WeatherApiDataSource
) : WeatherRepository {
    override suspend fun searchCities(query: String): Result<List<City>> = runCatching {
        dataSource.searchCities(query).map { it.toDomain() }
    }

    override suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>> = runCatching {
        dataSource.getForecast(city.latitude, city.longitude).toDomain().take(7)
    }
}
