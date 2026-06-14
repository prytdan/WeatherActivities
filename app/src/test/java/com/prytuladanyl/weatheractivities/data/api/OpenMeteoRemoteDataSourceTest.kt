package com.prytuladanyl.weatheractivities.data.api

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OpenMeteoRemoteDataSourceTest {
    @Test
    fun `non 2xx response surfaces Open-Meteo reason`() = runTest {
        val dataSource = OpenMeteoRemoteDataSource(
            FakeHttpClient(HttpResponse(400, """{"error":true,"reason":"Invalid latitude"}"""))
        )

        val result = runCatching { dataSource.getForecast(999.0, 0.0) }

        assertTrue(result.isFailure)
        assertEquals("Invalid latitude", result.exceptionOrNull()?.message)
    }

    @Test
    fun `non 2xx response without reason falls back to status message`() = runTest {
        val dataSource = OpenMeteoRemoteDataSource(
            FakeHttpClient(HttpResponse(503, "temporarily unavailable"))
        )

        val result = runCatching { dataSource.searchCities("Berlin") }

        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals("Open-Meteo request failed with HTTP 503", result.exceptionOrNull()?.message)
    }

    @Test
    fun `forecast parser preserves null numeric values`() = runTest {
        val body = """
            {
              "daily": {
                "time": ["2026-06-13"],
                "weather_code": [1],
                "temperature_2m_max": [null],
                "temperature_2m_min": [12.0],
                "precipitation_probability_max": [10],
                "precipitation_sum": [0.0],
                "snowfall_sum": [0.0],
                "wind_speed_10m_max": [14.0]
              }
            }
        """.trimIndent()
        val dataSource = OpenMeteoRemoteDataSource(FakeHttpClient(HttpResponse(200, body)))

        val forecast = dataSource.getForecast(52.52, 13.41)

        assertEquals(null, forecast.temperatureMax.single())
    }
}

private class FakeHttpClient(
    private val response: HttpResponse
) : WeatherHttpClient {
    override suspend fun get(url: String): HttpResponse = response
}
