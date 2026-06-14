package com.prytuladanyl.weatheractivities.ui.ranking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prytuladanyl.weatheractivities.domain.model.ActivityRecommendation
import com.prytuladanyl.weatheractivities.domain.model.ActivityType
import com.prytuladanyl.weatheractivities.domain.model.City
import com.prytuladanyl.weatheractivities.presentation.UiState
import com.prytuladanyl.weatheractivities.ui.components.StateMessage

@Composable
fun ActivityRankingContent(
    city: City?,
    state: UiState<List<ActivityRecommendation>>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Best this week",
                style = MaterialTheme.typography.titleLarge
            )
            if (city != null) {
                Text(
                    text = city.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (state) {
            UiState.Idle -> StateMessage("Choose a city to rank activities for the next 7 days.")
            UiState.Loading -> LoadingRankingCards()
            is UiState.Empty -> StateMessage(state.message)
            is UiState.Error -> StateMessage(
                title = state.message,
                actionLabel = "Retry forecast",
                onAction = if (city != null) onRetry else null
            )
            is UiState.Loaded -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.data.forEachIndexed { index, recommendation ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically()
                    ) {
                        RecommendationCard(
                            rank = index + 1,
                            recommendation = recommendation
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    rank: Int,
    recommendation: ActivityRecommendation
) {
    val accent = recommendation.activity.accentColor()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 1.dp, vertical = 3.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RankIcon(rank = rank, activity = recommendation.activity, accent = accent)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = recommendation.activity.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = recommendation.activity.subtitle(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ScoreBadge(score = recommendation.score, accent = accent)
            }
            ScoreTrack(score = recommendation.score, accent = accent)
            Text(
                text = recommendation.humanExplanation(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            InsightChips(recommendation = recommendation)
        }
    }
}

@Composable
private fun RankIcon(rank: Int, activity: ActivityType, accent: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.12f),
            contentColor = accent,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = activity.symbol(),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScoreBadge(score: Int, accent: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        contentColor = accent
    ) {
        Text(
            text = "$score/100",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun ScoreTrack(score: Int, accent: Color) {
    val animatedScore by animateFloatAsState(
        targetValue = score / 100f,
        label = "score-fill"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedScore.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accent.copy(alpha = 0.72f), accent)
                    )
                )
        )
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun InsightChips(recommendation: ActivityRecommendation) {
    val chips = recommendation.insightChips()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chip ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Text(
                    text = chip,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun LoadingRankingCards() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 1.dp, vertical = 3.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }
}

private fun ActivityType.symbol(): String = when (this) {
    ActivityType.Skiing -> "△"
    ActivityType.Surfing -> "≋"
    ActivityType.OutdoorSightseeing -> "☼"
    ActivityType.IndoorSightseeing -> "▦"
}

private fun ActivityType.subtitle(): String = when (this) {
    ActivityType.Skiing -> "Snow and cold fit"
    ActivityType.Surfing -> "Warmth and wind fit"
    ActivityType.OutdoorSightseeing -> "Comfortable outdoor fit"
    ActivityType.IndoorSightseeing -> "Weather-safe indoor fit"
}

private fun ActivityType.accentColor(): Color = when (this) {
    ActivityType.Skiing -> Color(0xFF5B8DEF)
    ActivityType.Surfing -> Color(0xFF14A3B8)
    ActivityType.OutdoorSightseeing -> Color(0xFF28A261)
    ActivityType.IndoorSightseeing -> Color(0xFF8B6FED)
}

private fun ActivityRecommendation.humanExplanation(): String = when (activity) {
    ActivityType.Skiing -> if (score >= 70) {
        "Cold, snowy conditions make this a strong week for time on the slopes."
    } else {
        "The forecast is not especially supportive for skiing this week."
    }
    ActivityType.Surfing -> if (score >= 70) {
        "Warmth and manageable wind make this a reasonable weather-only surf proxy."
    } else {
        "Surf conditions look limited from the available weather signals."
    }
    ActivityType.OutdoorSightseeing -> if (score >= 70) {
        "Pleasant temperatures and manageable rain risk make outdoor exploration a strong option."
    } else {
        "Outdoor plans may need flexibility around comfort, wind, or rain."
    }
    ActivityType.IndoorSightseeing -> if (score >= 70) {
        "Indoor plans are a smart fit when the week looks wet, windy, or uncomfortable."
    } else {
        "Indoor plans are available, but the forecast does not strongly push you inside."
    }
}

private fun ActivityRecommendation.insightChips(): List<String> {
    val temp = Regex("""(-?\d+(?:\.\d+)?) C""").find(explanation)?.groupValues?.getOrNull(1)
    val rain = Regex("""(\d+(?:\.\d+)?)%""").find(explanation)?.groupValues?.getOrNull(1)
    val wind = Regex("""(\d+(?:\.\d+)?) km/h""").find(explanation)?.groupValues?.getOrNull(1)
    return buildList {
        temp?.let { add("${it}°C") }
        rain?.let { add("Rain ${rainLevel(it.toDoubleOrNull())}") }
        wind?.let { add("Wind ${it} km/h") }
        add(matchLabel(score))
    }.take(4)
}

private fun rainLevel(value: Double?): String = when {
    value == null -> "Unknown"
    value < 25.0 -> "Low"
    value < 60.0 -> "Medium"
    else -> "High"
}

private fun matchLabel(score: Int): String = when {
    score >= 80 -> "Excellent fit"
    score >= 65 -> "Strong fit"
    score >= 45 -> "Possible"
    else -> "Low fit"
}
