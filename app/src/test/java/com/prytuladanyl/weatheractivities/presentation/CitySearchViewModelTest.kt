package com.prytuladanyl.weatheractivities.presentation

import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.domain.model.DailyForecast
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository
import com.prytuladanyl.weatheractivities.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CitySearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `blank query moves to empty without calling repository`() = runTest {
        val viewModel = CitySearchViewModel(SearchCitiesUseCase(FakeWeatherRepository()))

        viewModel.onQueryChanged(" ")
        viewModel.search()

        assertTrue(viewModel.uiState.value is UiState.Empty)
    }

    @Test
    fun `successful search emits loaded cities`() = runTest {
        val city = sampleCity()
        val viewModel = CitySearchViewModel(
            SearchCitiesUseCase(FakeWeatherRepository(searchResult = Result.success(listOf(city))))
        )

        viewModel.onQueryChanged("Warsaw")
        viewModel.search()

        assertEquals(UiState.Loaded(listOf(city)), viewModel.uiState.value)
    }

    @Test
    fun `failed search emits error state`() = runTest {
        val viewModel = CitySearchViewModel(
            SearchCitiesUseCase(FakeWeatherRepository(searchResult = Result.failure(IOException("Service unavailable"))))
        )

        viewModel.onQueryChanged("Warsaw")
        viewModel.search()

        assertEquals(UiState.Error("Service unavailable"), viewModel.uiState.value)
    }

    @Test
    fun `newer search cancels older in-flight search`() = runTest {
        val warsaw = sampleCity()
        val london = sampleCity(id = 2L, name = "London", country = "United Kingdom")
        val repository = DeferredSearchRepository(
            responses = mapOf(
                "Warsaw" to CompletableDeferred(),
                "London" to CompletableDeferred(Result.success(listOf(london)))
            )
        )
        val viewModel = CitySearchViewModel(SearchCitiesUseCase(repository))

        viewModel.onQueryChanged("Warsaw")
        viewModel.search()
        viewModel.onQueryChanged("London")
        viewModel.search()
        repository.complete("Warsaw", Result.success(listOf(warsaw)))

        assertEquals(UiState.Loaded(listOf(london)), viewModel.uiState.value)
    }
}

private class FakeWeatherRepository(
    private val searchResult: Result<List<City>> = Result.success(emptyList())
) : WeatherRepository {
    override suspend fun searchCities(query: String): Result<List<City>> = searchResult

    override suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>> =
        error("Not used")
}

private class DeferredSearchRepository(
    private val responses: Map<String, CompletableDeferred<Result<List<City>>>>
) : WeatherRepository {
    override suspend fun searchCities(query: String): Result<List<City>> =
        responses.getValue(query).await()

    override suspend fun getSevenDayForecast(city: City): Result<List<DailyForecast>> =
        error("Not used")

    fun complete(query: String, result: Result<List<City>>) {
        responses.getValue(query).complete(result)
    }
}

private fun sampleCity(
    id: Long = 1L,
    name: String = "Warsaw",
    country: String = "Poland"
) = City(
    id = id,
    name = name,
    country = country,
    adminArea = "Masovian Voivodeship",
    latitude = 52.23,
    longitude = 21.01
)
