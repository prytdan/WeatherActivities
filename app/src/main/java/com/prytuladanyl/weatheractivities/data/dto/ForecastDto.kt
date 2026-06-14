package com.prytuladanyl.weatheractivities.data.dto

data class ForecastDto(
    val time: List<String>,
    val weatherCode: List<Int?>,
    val temperatureMax: List<Double?>,
    val temperatureMin: List<Double?>,
    val precipitationProbabilityMax: List<Int?>,
    val precipitationSum: List<Double?>,
    val snowfallSum: List<Double?>,
    val windSpeedMax: List<Double?>
)
