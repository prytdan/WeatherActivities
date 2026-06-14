package com.prytuladanyl.weatheractivities.data.mapper

import com.prytuladanyl.weatheractivities.data.dto.ForecastDto
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherMapperTest {
    @Test
    fun `partial arrays map only complete overlapping days`() {
        val forecast = ForecastDto(
            time = listOf("2026-06-13", "2026-06-14", "2026-06-15"),
            weatherCode = listOf(1, 2),
            temperatureMax = listOf(20.0, 21.0, 22.0),
            temperatureMin = listOf(10.0, 11.0, 12.0),
            precipitationProbabilityMax = listOf(5, 10, 15),
            precipitationSum = listOf(0.0, 0.2, 0.4),
            snowfallSum = listOf(0.0, 0.0, 0.0),
            windSpeedMax = listOf(12.0, 13.0, 14.0)
        )

        val mapped = forecast.toDomain()

        assertEquals(2, mapped.size)
        assertEquals("2026-06-14", mapped.last().date)
    }

    @Test
    fun `null weather values skip incomplete days instead of becoming zero`() {
        val forecast = ForecastDto(
            time = listOf("2026-06-13", "2026-06-14"),
            weatherCode = listOf(1, 2),
            temperatureMax = listOf(null, 24.0),
            temperatureMin = listOf(10.0, 14.0),
            precipitationProbabilityMax = listOf(5, 10),
            precipitationSum = listOf(0.0, 0.2),
            snowfallSum = listOf(0.0, 0.0),
            windSpeedMax = listOf(12.0, 13.0)
        )

        val mapped = forecast.toDomain()

        assertEquals(1, mapped.size)
        assertEquals("2026-06-14", mapped.single().date)
        assertEquals(24.0, mapped.single().maxTemperatureC, 0.0)
    }
}
