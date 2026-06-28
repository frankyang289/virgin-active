package com.virginactive

import android.app.Application
import android.content.pm.ApplicationInfo
import android.os.StrictMode
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import com.virginactive.core.network.di.AuthenticatedOkHttpClient
import okhttp3.OkHttpClient
import javax.inject.Inject

@HiltAndroidApp
class VirginActiveApplication : Application() {

    @Inject
    @AuthenticatedOkHttpClient
    lateinit var okHttpClient: dagger.Lazy<OkHttpClient>

    override fun onCreate() {
        super.onCreate()

        setStrictMode()

        MainScope().launch(Dispatchers.IO) {
            okHttpClient.get()
        }
    }

    private fun isDebuggable(): Boolean {
        return 0 != applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE
    }

    private fun setStrictMode() {
        if (isDebuggable()) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
    }
}