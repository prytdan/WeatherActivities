package com.prytuladanyl.weatheractivities.domain.model

data class City(
    val id: Long,
    val name: String,
    val country: String,
    val adminArea: String?,
    val latitude: Double,
    val longitude: Double
) {
    val displayName: String
        get() = listOfNotNull(name, adminArea, country).joinToString(", ")
}
