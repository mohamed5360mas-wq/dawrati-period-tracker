package com.dawrati.app

import android.app.Application
import com.dawrati.app.data.CycleRepository
import com.dawrati.app.notifications.NotificationHelper

class DawratiApp : Application() {
    lateinit var repository: CycleRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = CycleRepository(this)
        NotificationHelper.createChannels(this)
    }
}
