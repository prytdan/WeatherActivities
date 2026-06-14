package com.prytuladanyl.weatheractivities.domain.usecase

import com.prytuladanyl.weatheractivities.domain.model.ActivityRecommendation
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository

class GetActivityRankingsUseCase(
    private val repository: WeatherRepository,
    private val recommender: ActivityRecommender
) {
    suspend operator fun invoke(city: City): Result<List<ActivityRecommendation>> {
        return repository.getSevenDayForecast(city).map { forecast ->
            if (forecast.isEmpty()) emptyList() else recommender.rank(forecast)
        }
    }
}
