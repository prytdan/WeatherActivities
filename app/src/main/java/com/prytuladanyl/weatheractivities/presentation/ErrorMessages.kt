package com.prytuladanyl.weatheractivities.presentation

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.userMessage(fallback: String): String = when (this) {
    is UnknownHostException -> "No internet connection. Please check your network and try again."
    is SocketTimeoutException -> "The weather service took too long to respond. Please try again."
    is IOException -> message?.takeIf { it.isNotBlank() } ?: fallback
    else -> fallback
}
