package com.dev.gocart

import android.app.Application
import com.dev.gocart.data.DataManager

class GoCartApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicializar o DataManager com contexto
        DataManager.initialize(this)
    }
}

