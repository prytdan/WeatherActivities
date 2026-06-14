package com.prytuladanyl.weatheractivities.data.dto

data class CityDto(
    val id: Long,
    val name: String,
    val country: String,
    val adminArea: String?,
    val latitude: Double,
    val longitude: Double
)
