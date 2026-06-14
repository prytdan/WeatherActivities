package com.prytuladanyl.weatheractivities.presentation

import com.prytuladanyl.weatheractivities.domain.model.ActivityType
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository
import com.prytuladanyl.weatheractivities.domain.usecase.ActivityRecommender
import com.prytuladanyl.weatheractivities.domain.usecase.GetActivityRankingsUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ActivityRankingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `selecting city loads ranked recommendations`() = runTest {
        val city = testCity()
        val viewModel = ActivityRankingViewModel(
            GetActivityRankingsUseCase(
                repository = RankingRepository(Result.success(mildForecast())),
                recommender = ActivityRecommender()
            )
        )

        viewModel.loadForCity(city)

        assertEquals(city, viewModel.selectedCity.value)
        val state = viewModel.uiState.value
        assertTrue(state is UiState.Loaded)
        assertEquals(ActivityType.OutdoorSightseeing, (state as UiState.Loaded).data.first().activity)
    }

    @Test
    fun `forecast failure emits error state`() = runTest {
        val viewModel = ActivityRankingViewModel(
            GetActivityRankingsUseCase(
                repository = RankingRepository(Result.failure(IOException("Forecast unavailable"))),
                recommender = ActivityRecommender()
            )
        )

        viewModel.loadForCity(testCity())

        assertEquals(UiState.Error("Forecast unavailable"), viewModel.uiState.value)
    }

    @Test
    fun `empty forecast emits empty state`() = runTest {
        val viewModel = ActivityRankingViewModel(
            GetActivityRankingsUseCase(
                repository = RankingRepository(Result.success(emptyList())),
                recommender = ActivityRecommender()
            )
        )

        viewModel.loadForCity(testCity())

        assertEquals(UiState.Empty("No forecast data was available for Lisbon."), viewModel.uiState.value)
    }

    @Test
    fun `newer city selection cancels older in-flight forecast load`() = runTest {
        val lisbon = testCity()
        val oslo = testCity(id = 3L, name = "Oslo", country = "Norway")
        val repository = DeferredForecastRepository(
            responses = mapOf(
                lisbon.id to CompletableDeferred(),
                oslo.id to CompletableDeferred(Result.success(snowForecast()))
            )
        )
        val viewModel = ActivityRankingViewModel(
            GetActivityRankingsUseCase(repository, ActivityRecommender())
        )

        viewModel.loadForCity(lisbon)
        viewModel.loadForCity(oslo)
        repository.complete(lisbon.id, Result.success(mildForecast()))

        val state = viewModel.uiState.value
        assertEquals(oslo, viewModel.selectedCity.value)
        assertTrue(state is UiState.Loaded)
        assertEquals(ActivityType.Skiing, (state as UiState.Loaded).data.first().activity)
    }
}

private class RankingRepository(
    private val forecastResult: Result<List<DailyForecast>>
) : WeatherRepository {
    override suspend fun searchCities(query: String): Result<List<City>> =
        error("Not used")

    override suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>> =
        forecastResult
}

private class DeferredForecastRepository(
    private val responses: Map<Long, CompletableDeferred<Result<List<DailyForecast>>>>
) : WeatherRepository {
    override suspend fun searchCities(query: String): Result<List<City>> =
        error("Not used")

    override suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>> =
        responses.getValue(city.id).await()

    fun complete(cityId: Long, result: Result<List<DailyForecast>>) {
        responses.getValue(cityId).complete(result)
    }
}

private fun testCity(
    id: Long = 2L,
    name: String = "Lisbon",
    country: String = "Portugal"
) = City(
    id = id,
    name = name,
    country = country,
    adminArea = null,
    latitude = 38.72,
    longitude = -9.13
)

private fun mildForecast() = List(7) { day ->
    DailyForecast(
        date = "2026-06-${10 + day}",
        maxTemperatureC = 25.0,
        minTemperatureC = 17.0,
        precipitationProbabilityMax = 5,
        precipitationSumMm = 0.0,
        snowfallSumCm = 0.0,
        windSpeedMaxKmh = 14.0,
        weatherCode = 1
    )
}

private fun snowForecast() = List(7) { day ->
    DailyForecast(
        date = "2026-01-${10 + day}",
        maxTemperatureC = -3.0,
        minTemperatureC = -11.0,
        precipitationProbabilityMax = 70,
        precipitationSumMm = 5.0,
        snowfallSumCm = 9.0,
        windSpeedMaxKmh = 18.0,
        weatherCode = 75
    )
}
