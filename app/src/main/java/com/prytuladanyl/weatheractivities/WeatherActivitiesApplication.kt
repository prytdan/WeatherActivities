package com.prytuladanyl.weatheractivities

import android.app.Application
import com.prytuladanyl.weatheractivities.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class WeatherActivitiesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WeatherActivitiesApplication)
            modules(appModule)
        }
    }
}
