package com.prytuladanyl.weatheractivities.ui.citysearch

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.prytuladanyl.weatheractivities.R
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.presentation.UiState
import com.prytuladanyl.weatheractivities.ui.components.StateMessage

@Composable
fun CitySearchContent(
    query: String,
    state: UiState<List<City>>,
    selectedCity: City?,
    showResults: Boolean,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onRetrySearch: () -> Unit,
    onCitySelected: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.animateContentSize(animationSpec = tween(durationMillis = 560)),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SearchPill(
            query = query,
            enabled = state !is UiState.Loading,
            onQueryChanged = onQueryChanged,
            onSearch = onSearch
        )

        AnimatedContent(
            targetState = showResults,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(animationSpec = tween(420)) + slideInVertically(animationSpec = tween(520)) { -it / 7 })
                        .togetherWith(fadeOut(animationSpec = tween(320)) + slideOutVertically(animationSpec = tween(440)) { it / 10 })
                } else {
                    (fadeIn(animationSpec = tween(460)) + slideInVertically(animationSpec = tween(560)) { it / 6 })
                        .togetherWith(fadeOut(animationSpec = tween(340)) + slideOutVertically(animationSpec = tween(460)) { -it / 10 })
                }.using(SizeTransform(clip = false, sizeAnimationSpec = { _, _ -> tween(durationMillis = 560) }))
            },
            label = "search-results-to-selected-city"
        ) { resultsVisible ->
            if (resultsVisible) {
                when (state) {
                    UiState.Idle -> StateMessage(
                        title = "Find a city to discover the best activities for the week.",
                        modifier = Modifier.fillMaxWidth()
                    )
                    UiState.Loading -> StateMessage(
                        title = "Searching places...",
                        isLoading = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    is UiState.Empty -> StateMessage(
                        title = state.message,
                        modifier = Modifier.fillMaxWidth()
                    )
                    is UiState.Error -> StateMessage(
                        title = state.message,
                        actionLabel = "Retry search",
                        onAction = onRetrySearch,
                        modifier = Modifier.fillMaxWidth()
                    )
                    is UiState.Loaded -> CityList(
                        cities = state.data,
                        selectedCity = selectedCity,
                        onCitySelected = onCitySelected,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                selectedCity?.let { city ->
                    SelectedCityCard(city = city)
                } ?: Spacer(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SearchPill(
    query: String,
    enabled: Boolean,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            placeholder = { Text("City or place") },
            leadingIcon = {
                Image(
                    painter = painterResource(R.mipmap.magnifying_glass),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .size(18.dp)
                )
            },
            trailingIcon = {
                SearchAction(
                    enabled = enabled && query.trim().length >= 2,
                    onSearch = onSearch
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() })
        )
    }
}

@Composable
private fun SearchAction(
    enabled: Boolean,
    onSearch: () -> Unit
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .clickable(enabled = enabled, onClick = onSearch)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}

@Composable
private fun CityList(
    cities: List<City>,
    selectedCity: City?,
    onCitySelected: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cities, key = { it.id }) { city ->
                CityResultCard(
                    city = city,
                    selected = selectedCity?.id == city.id,
                    onClick = { onCitySelected(city) }
                )
            }
        }
    }
}

@Composable
private fun CityResultCard(
    city: City,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = city.name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = listOfNotNull(city.adminArea, city.country).joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${city.latitude}, ${city.longitude}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun SelectedCityCard(city: City) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.62f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = city.name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = listOfNotNull(city.adminArea, city.country).joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Selected for this week",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
