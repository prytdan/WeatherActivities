package com.prytuladanyl.weatheractivities.data.api

import com.prytuladanyl.weatheractivities.data.dto.CityDto
import com.prytuladanyl.weatheractivities.data.dto.ForecastDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class OpenMeteoRemoteDataSource(
    private val httpClient: WeatherHttpClient
) : WeatherApiDataSource {
    override suspend fun searchCities(query: String): List<CityDto> = withContext(Dispatchers.IO) {
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedQuery&count=10&language=en&format=json"
        val json = JSONObject(getOrThrow(url))
        val results = json.optJSONArray("results") ?: return@withContext emptyList()

        buildList {
            for (index in 0 until results.length()) {
                val item = results.getJSONObject(index)
                add(
                    CityDto(
                        id = item.optLong("id"),
                        name = item.optString("name"),
                        country = item.optString("country"),
                        adminArea = item.optStringOrNull("admin1"),
                        latitude = item.getDouble("latitude"),
                        longitude = item.getDouble("longitude")
                    )
                )
            }
        }
    }

    override suspend fun getForecast(latitude: Double, longitude: Double): ForecastDto = withContext(Dispatchers.IO) {
        val dailyFields = listOf(
            "weather_code",
            "temperature_2m_max",
            "temperature_2m_min",
            "precipitation_probability_max",
            "precipitation_sum",
            "snowfall_sum",
            "wind_speed_10m_max"
        ).joinToString(",")
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&daily=$dailyFields&forecast_days=7&timezone=auto"
        val daily = JSONObject(getOrThrow(url)).getJSONObject("daily")

        ForecastDto(
            time = daily.getStringList("time"),
            weatherCode = daily.getNullableIntList("weather_code"),
            temperatureMax = daily.getNullableDoubleList("temperature_2m_max"),
            temperatureMin = daily.getNullableDoubleList("temperature_2m_min"),
            precipitationProbabilityMax = daily.getNullableIntList("precipitation_probability_max"),
            precipitationSum = daily.getNullableDoubleList("precipitation_sum"),
            snowfallSum = daily.getNullableDoubleList("snowfall_sum"),
            windSpeedMax = daily.getNullableDoubleList("wind_speed_10m_max")
        )
    }

    private suspend fun getOrThrow(url: String): String {
        val response = httpClient.get(url)
        if (response.statusCode in 200..299) return response.body

        val reason = response.body.openMeteoReason()
        throw IOException(reason ?: "Open-Meteo request failed with HTTP ${response.statusCode}")
    }
}

private fun JSONObject.optStringOrNull(name: String): String? =
    optString(name).takeUnless { it.isBlank() || it == "null" }

private fun JSONObject.getStringList(name: String): List<String> {
    val array = getJSONArray(name)
    return List(array.length()) { index -> array.getString(index) }
}

private fun String.openMeteoReason(): String? = try {
    JSONObject(this).optString("reason").takeIf { it.isNotBlank() }
} catch (_: JSONException) {
    null
}

private fun JSONObject.getNullableIntList(name: String): List<Int?> {
    val array = getJSONArray(name)
    return List(array.length()) { index -> if (array.isNull(index)) null else array.getInt(index) }
}

private fun JSONObject.getNullableDoubleList(name: String): List<Double?> {
    val array = getJSONArray(name)
    return List(array.length()) { index -> if (array.isNull(index)) null else array.getDouble(index) }
}
