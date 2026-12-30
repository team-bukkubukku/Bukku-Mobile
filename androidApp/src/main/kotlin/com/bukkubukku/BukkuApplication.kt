package com.bukkubukku

import android.app.Application
import com.bukkubukku.di.AndroidAppGraph
import com.bukkubukku.di.createAndroidAppGraph

class BukkuApplication : Application() {
    val appGraph: AndroidAppGraph by lazy {
        createAndroidAppGraph(isDebug = BuildConfig.DEBUG, context = applicationContext)
    }
}
