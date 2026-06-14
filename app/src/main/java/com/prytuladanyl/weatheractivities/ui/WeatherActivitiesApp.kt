package com.prytuladanyl.weatheractivities.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prytuladanyl.weatheractivities.presentation.ActivityRankingViewModel
import com.prytuladanyl.weatheractivities.presentation.CitySearchViewModel
import com.prytuladanyl.weatheractivities.ui.citysearch.CitySearchContent
import com.prytuladanyl.weatheractivities.ui.ranking.ActivityRankingContent

@Composable
fun WeatherActivitiesApp(
    citySearchViewModel: CitySearchViewModel,
    activityRankingViewModel: ActivityRankingViewModel
) {
    val query by citySearchViewModel.query.collectAsState()
    val citySearchState by citySearchViewModel.uiState.collectAsState()
    val rankingState by activityRankingViewModel.uiState.collectAsState()
    val selectedCity by activityRankingViewModel.selectedCity.collectAsState()
    var showSearchResults by remember { mutableStateOf(true) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Weather Activities",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Choose a city and get a calm, weather-aware plan for the week ahead.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CitySearchContent(
                    query = query,
                    state = citySearchState,
                    selectedCity = selectedCity,
                    showResults = showSearchResults,
                    onQueryChanged = citySearchViewModel::onQueryChanged,
                    onSearch = {
                        showSearchResults = true
                        citySearchViewModel.search()
                    },
                    onRetrySearch = {
                        showSearchResults = true
                        citySearchViewModel.search()
                    },
                    onCitySelected = { city ->
                        showSearchResults = false
                        activityRankingViewModel.loadForCity(city)
                    },
                    modifier = if (showSearchResults) {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                )
                AnimatedVisibility(
                    visible = selectedCity != null && !showSearchResults,
                    enter = fadeIn(animationSpec = tween(520)) +
                        slideInVertically(animationSpec = tween(560)) { it / 8 } +
                        expandVertically(animationSpec = tween(560)),
                    exit = fadeOut(animationSpec = tween(220)) +
                        slideOutVertically(animationSpec = tween(280)) { it / 12 }
                ) {
                    ActivityRankingContent(
                        city = selectedCity,
                        state = rankingState,
                        onRetry = { selectedCity?.let(activityRankingViewModel::loadForCity) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
