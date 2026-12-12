package uz.turgunboyevjurabek.muslimapp.core

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {
    @javax.inject.Inject internal lateinit var reminders: uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerReminders

    override fun onCreate() {
        super.onCreate()
        reminders.start()
    }
}
