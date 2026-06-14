package com.prytuladanyl.weatheractivities.data.api

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class HttpResponse(
    val statusCode: Int,
    val body: String
)

interface WeatherHttpClient {
    suspend fun get(url: String): HttpResponse
}

class HttpWeatherHttpClient : WeatherHttpClient {
    override suspend fun get(url: String): HttpResponse {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
        }

        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            HttpResponse(statusCode = code, body = body)
        } catch (exception: IOException) {
            throw exception
        } finally {
            connection.disconnect()
        }
    }
}
