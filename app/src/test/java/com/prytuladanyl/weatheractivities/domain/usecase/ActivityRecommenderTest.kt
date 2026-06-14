package com.prytuladanyl.weatheractivities.domain.usecase

import com.prytuladanyl.weatheractivities.domain.model.ActivityType
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRecommenderTest {
    private val recommender = ActivityRecommender()

    @Test
    fun `snowy cold forecast ranks skiing first`() {
        val forecast = List(7) { day ->
            DailyForecast(
                date = "2026-01-${10 + day}",
                maxTemperatureC = -2.0,
                minTemperatureC = -10.0,
                precipitationProbabilityMax = 65,
                precipitationSumMm = 4.0,
                snowfallSumCm = 8.0,
                windSpeedMaxKmh = 18.0,
                weatherCode = 75
            )
        }

        val ranking = recommender.rank(forecast)

        assertEquals(ActivityType.Skiing, ranking.first().activity)
        assertTrue(ranking.first().score > 80)
    }

    @Test
    fun `mild dry forecast ranks outdoor sightseeing first`() {
        val forecast = List(7) { day ->
            DailyForecast(
                date = "2026-06-${10 + day}",
                maxTemperatureC = 24.0,
                minTemperatureC = 16.0,
                precipitationProbabilityMax = 10,
                precipitationSumMm = 0.0,
                snowfallSumCm = 0.0,
                windSpeedMaxKmh = 12.0,
                weatherCode = 1
            )
        }

        val ranking = recommender.rank(forecast)

        assertEquals(ActivityType.OutdoorSightseeing, ranking.first().activity)
    }

    @Test
    fun `stormy wet forecast ranks indoor sightseeing first`() {
        val forecast = List(7) { day ->
            DailyForecast(
                date = "2026-11-${10 + day}",
                maxTemperatureC = 9.0,
                minTemperatureC = 4.0,
                precipitationProbabilityMax = 90,
                precipitationSumMm = 14.0,
                snowfallSumCm = 0.0,
                windSpeedMaxKmh = 52.0,
                weatherCode = 96
            )
        }

        val ranking = recommender.rank(forecast)

        assertEquals(ActivityType.IndoorSightseeing, ranking.first().activity)
        assertTrue(ranking.first().score >= 80)
    }
}
