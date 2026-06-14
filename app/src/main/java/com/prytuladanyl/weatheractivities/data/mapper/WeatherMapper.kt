package com.prytuladanyl.weatheractivities.data.mapper

import com.prytuladanyl.weatheractivities.data.dto.CityDto
import com.prytuladanyl.weatheractivities.data.dto.ForecastDto
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast

fun CityDto.toDomain(): City = City(
    id = id,
    name = name,
    country = country,
    adminArea = adminArea,
    latitude = latitude,
    longitude = longitude
)

fun ForecastDto.toDomain(): List<DailyForecast> {
    val count = listOf(
        time.size,
        weatherCode.size,
        temperatureMax.size,
        temperatureMin.size,
        precipitationProbabilityMax.size,
        precipitationSum.size,
        snowfallSum.size,
        windSpeedMax.size
    ).minOrNull() ?: 0

    return (0 until count).mapNotNull { index ->
        val weatherCode = weatherCode[index] ?: return@mapNotNull null
        val temperatureMax = temperatureMax[index] ?: return@mapNotNull null
        val temperatureMin = temperatureMin[index] ?: return@mapNotNull null
        val precipitationProbabilityMax = precipitationProbabilityMax[index] ?: return@mapNotNull null
        val precipitationSum = precipitationSum[index] ?: return@mapNotNull null
        val snowfallSum = snowfallSum[index] ?: return@mapNotNull null
        val windSpeedMax = windSpeedMax[index] ?: return@mapNotNull null

        DailyForecast(
            date = time[index],
            maxTemperatureC = temperatureMax,
            minTemperatureC = temperatureMin,
            precipitationProbabilityMax = precipitationProbabilityMax,
            precipitationSumMm = precipitationSum,
            snowfallSumCm = snowfallSum,
            windSpeedMaxKmh = windSpeedMax,
            weatherCode = weatherCode
        )
    }
}
