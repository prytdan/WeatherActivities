package com.prytuladanyl.weatheractivities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prytuladanyl.weatheractivities.ui.WeatherActivitiesApp
import com.prytuladanyl.weatheractivities.ui.theme.WeatherActivitiesTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherActivitiesTheme {
                WeatherActivitiesApp(
                    citySearchViewModel = koinViewModel(),
                    activityRankingViewModel = koinViewModel()
                )
            }
        }
    }
}
