package com.agrosoft.app

import android.app.Application
import com.agrosoft.app.core.di.AppContainer

class AgrosoftApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
