package com.prytuladanyl.weatheractivities.domain.model

data class DailyForecast(
    val date: String,
    val maxTemperatureC: Double,
    val minTemperatureC: Double,
    val precipitationProbabilityMax: Int,
    val precipitationSumMm: Double,
    val snowfallSumCm: Double,
    val windSpeedMaxKmh: Double,
    val weatherCode: Int
) {
    val averageTemperatureC: Double = (maxTemperatureC + minTemperatureC) / 2.0
}
