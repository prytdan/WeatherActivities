package com.prytuladanyl.weatheractivities.di

import com.prytuladanyl.weatheractivities.data.api.HttpWeatherHttpClient
import com.prytuladanyl.weatheractivities.data.api.OpenMeteoRemoteDataSource
import com.prytuladanyl.weatheractivities.data.api.WeatherApiDataSource
import com.prytuladanyl.weatheractivities.data.api.WeatherHttpClient
import com.prytuladanyl.weatheractivities.data.repository.OpenMeteoWeatherRepository
import com.prytuladanyl.weatheractivities.domain.repository.WeatherRepository
import com.prytuladanyl.weatheractivities.domain.usecase.ActivityRecommender
import com.prytuladanyl.weatheractivities.domain.usecase.GetActivityRankingsUseCase
import com.prytuladanyl.weatheractivities.domain.usecase.SearchCitiesUseCase
import com.prytuladanyl.weatheractivities.presentation.ActivityRankingViewModel
import com.prytuladanyl.weatheractivities.presentation.CitySearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<WeatherHttpClient> { HttpWeatherHttpClient() }
    single<WeatherApiDataSource> { OpenMeteoRemoteDataSource(get()) }
    single<WeatherRepository> { OpenMeteoWeatherRepository(get()) }
    single { ActivityRecommender() }
    factory { SearchCitiesUseCase(get()) }
    factory { GetActivityRankingsUseCase(repository = get(), recommender = get()) }
    viewModel { CitySearchViewModel(get()) }
    viewModel { ActivityRankingViewModel(get()) }
}
