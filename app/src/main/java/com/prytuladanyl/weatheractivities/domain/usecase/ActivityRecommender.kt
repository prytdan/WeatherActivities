package com.prytuladanyl.weatheractivities.domain.usecase

import com.prytuladanyl.weatheractivities.domain.model.ActivityRecommendation
import com.prytuladanyl.weatheractivities.domain.model.ActivityType
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast
import kotlin.math.roundToInt

class ActivityRecommender {
    fun rank(forecast: List<DailyForecast>): List<ActivityRecommendation> {
        if (forecast.isEmpty()) {
            return listOf(
                ActivityRecommendation(ActivityType.IndoorSightseeing, 50, "No forecast was available, so indoor plans are the safest fallback."),
                ActivityRecommendation(ActivityType.OutdoorSightseeing, 40, "No forecast was available to confirm outdoor conditions."),
                ActivityRecommendation(ActivityType.Surfing, 20, "No forecast was available to estimate warmth or wind."),
                ActivityRecommendation(ActivityType.Skiing, 20, "No forecast was available to estimate cold or snow.")
            )
        }

        val averageTemperature = forecast.averageOfDouble { it.averageTemperatureC }
        val averagePrecipitationProbability = forecast.averageOfDouble { it.precipitationProbabilityMax.toDouble() }
        val totalPrecipitation = forecast.sumOf { it.precipitationSumMm }
        val totalSnowfall = forecast.sumOf { it.snowfallSumCm }
        val averageWind = forecast.averageOfDouble { it.windSpeedMaxKmh }
        val severeWeatherDays = forecast.count { it.weatherCode >= 95 || it.windSpeedMaxKmh >= 45.0 }

        val skiing = 20 +
            coldScore(averageTemperature) * 0.35 +
            clamp(totalSnowfall * 8.0, 0.0, 35.0) +
            clamp(totalPrecipitation * 0.7, 0.0, 10.0) -
            warmPenalty(averageTemperature) * 0.5 -
            clamp((averageWind - 35.0) * 0.5, 0.0, 10.0)

        val surfing = 25 +
            warmthScore(averageTemperature) * 0.35 +
            moderateWindScore(averageWind) * 0.25 -
            clamp((averagePrecipitationProbability - 55.0) * 0.25, 0.0, 15.0) -
            clamp((totalSnowfall) * 8.0, 0.0, 20.0)

        val outdoorSightseeing = 30 +
            mildTemperatureScore(averageTemperature) * 0.35 +
            (100.0 - averagePrecipitationProbability) * 0.25 +
            clamp(35.0 - averageWind, 0.0, 35.0) * 0.25 -
            severeWeatherDays * 5.0

        val indoorSightseeing = 20 +
            averagePrecipitationProbability * 0.20 +
            clamp(totalPrecipitation * 0.7, 0.0, 15.0) +
            clamp(totalSnowfall * 0.3, 0.0, 8.0) +
            extremeTemperatureScore(averageTemperature) * 0.15 +
            clamp((averageWind - 30.0) * 0.7, 0.0, 20.0) +
            severeWeatherDays * 6.0

        return listOf(
            ActivityRecommendation(ActivityType.Skiing, skiing.toScore(), skiingExplanation(averageTemperature, totalSnowfall, averageWind)),
            ActivityRecommendation(ActivityType.Surfing, surfing.toScore(), surfingExplanation(averageTemperature, averageWind, averagePrecipitationProbability)),
            ActivityRecommendation(ActivityType.OutdoorSightseeing, outdoorSightseeing.toScore(), outdoorExplanation(averageTemperature, averagePrecipitationProbability, averageWind)),
            ActivityRecommendation(ActivityType.IndoorSightseeing, indoorSightseeing.toScore(), indoorExplanation(averageTemperature, averagePrecipitationProbability, totalSnowfall, averageWind))
        ).sortedWith(compareByDescending<ActivityRecommendation> { it.score }.thenBy { it.activity.displayName })
    }

    private fun coldScore(tempC: Double): Double = clamp(10.0 - tempC, 0.0, 30.0) / 30.0 * 100.0

    private fun warmPenalty(tempC: Double): Double = clamp(tempC - 6.0, 0.0, 24.0) / 24.0 * 100.0

    private fun warmthScore(tempC: Double): Double = clamp(tempC - 8.0, 0.0, 22.0) / 22.0 * 100.0

    private fun moderateWindScore(windKmh: Double): Double {
        val distanceFromIdeal = kotlin.math.abs(windKmh - 22.0)
        return clamp(24.0 - distanceFromIdeal, 0.0, 24.0) / 24.0 * 100.0
    }

    private fun mildTemperatureScore(tempC: Double): Double {
        val distanceFromIdeal = kotlin.math.abs(tempC - 20.0)
        return clamp(20.0 - distanceFromIdeal, 0.0, 20.0) / 20.0 * 100.0
    }

    private fun extremeTemperatureScore(tempC: Double): Double {
        val cold = clamp(5.0 - tempC, 0.0, 25.0)
        val hot = clamp(tempC - 30.0, 0.0, 20.0)
        return clamp((cold + hot) * 4.0, 0.0, 100.0)
    }

    private fun Double.toScore(): Int = clamp(this, 0.0, 100.0).roundToInt()

    private fun clamp(value: Double, min: Double, max: Double): Double = value.coerceIn(min, max)

    private fun skiingExplanation(temp: Double, snow: Double, wind: Double): String =
        "Cold average temperatures (${temp.rounded()} C), ${snow.rounded()} cm expected snow, and ${wind.rounded()} km/h average peak wind."

    private fun surfingExplanation(temp: Double, wind: Double, precipitation: Double): String =
        "Warmth (${temp.rounded()} C) and wind (${wind.rounded()} km/h) are used as a weather-only proxy; wave data is not available."

    private fun outdoorExplanation(temp: Double, precipitation: Double, wind: Double): String =
        "Mild temperatures (${temp.rounded()} C), ${precipitation.rounded()}% precipitation risk, and ${wind.rounded()} km/h average peak wind."

    private fun indoorExplanation(temp: Double, precipitation: Double, snow: Double, wind: Double): String =
        "Indoor plans improve with ${precipitation.rounded()}% precipitation risk, ${snow.rounded()} cm snow, ${wind.rounded()} km/h wind, or uncomfortable temperatures (${temp.rounded()} C)."

    private fun Double.rounded(): String = ((this * 10).roundToInt() / 10.0).toString()

    private fun List<DailyForecast>.averageOfDouble(selector: (DailyForecast) -> Double): Double =
        sumOf(selector) / size.toDouble()
}
