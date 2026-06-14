package com.prytuladanyl.weatheractivities.domain.model

enum class ActivityType(val displayName: String) {
    Skiing("Skiing"),
    Surfing("Surfing"),
    OutdoorSightseeing("Outdoor sightseeing"),
    IndoorSightseeing("Indoor sightseeing")
}

data class ActivityRecommendation(
    val activity: ActivityType,
    val score: Int,
    val explanation: String
)
