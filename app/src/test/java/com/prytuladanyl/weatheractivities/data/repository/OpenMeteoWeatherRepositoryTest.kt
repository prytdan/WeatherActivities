package com.prytuladanyl.weatheractivities.data.repository

import com.prytuladanyl.weatheractivities.data.api.WeatherApiDataSource
import com.prytuladanyl.weatheractivities.data.dto.CityDto
import com.prytuladanyl.weatheractivities.data.dto.ForecastDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OpenMeteoWeatherRepositoryTest {
    @Test
    fun `search maps dto cities to domain cities`() = runTest {
        val repository = OpenMeteoWeatherRepository(
            FakeWeatherApiDataSource(
                cities = listOf(
                    CityDto(
                        id = 1L,
                        name = "Berlin",
                        country = "Germany",
                        adminArea = "Berlin",
                        latitude = 52.52,
                        longitude = 13.41
                    )
                )
            )
        )

        val result = repository.searchCities("Berlin")

        assertTrue(result.isSuccess)
        assertEquals("Berlin, Berlin, Germany", result.getOrThrow().first().displayName)
    }

    @Test
    fun `api failure is exposed as failed result`() = runTest {
        val repository = OpenMeteoWeatherRepository(
            FakeWeatherApiDataSource(error = IOException("HTTP 500"))
        )

        val result = repository.searchCities("Berlin")

        assertTrue(result.isFailure)
        assertEquals("HTTP 500", result.exceptionOrNull()?.message)
    }

    @Test
    fun `forecast maps dto days to domain forecast`() = runTest {
        val repository = OpenMeteoWeatherRepository(
            FakeWeatherApiDataSource(forecast = forecastDto())
        )

        val result = repository.getSevenDayForecast(
            com.prytuladanyl.weatheractivities.domain.model.City(
                id = 1L,
                name = "Berlin",
                country = "Germany",
                adminArea = null,
                latitude = 52.52,
                longitude = 13.41
            )
        )

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrThrow().size)
        assertEquals(21.0, result.getOrThrow().first().maxTemperatureC, 0.0)
    }
}

private class FakeWeatherApiDataSource(
    private val cities: List<CityDto> = emptyList(),
    private val forecast: ForecastDto = forecastDto(),
    private val error: Throwable? = null
) : WeatherApiDataSource {
    override suspend fun searchCities(query: String): List<CityDto> {
        error?.let { throw it }
        return cities
    }

    override suspend fun getForecast(latitude: Double, longitude: Double): ForecastDto {
        error?.let { throw it }
        return forecast
    }
}

private fun forecastDto() = ForecastDto(
    time = listOf("2026-06-13", "2026-06-14"),
    weatherCode = listOf(1, 2),
    temperatureMax = listOf(21.0, 22.0),
    temperatureMin = listOf(12.0, 13.0),
    precipitationProbabilityMax = listOf(10, 20),
    precipitationSum = listOf(0.0, 1.2),
    snowfallSum = listOf(0.0, 0.0),
    windSpeedMax = listOf(14.0, 16.0)
)
