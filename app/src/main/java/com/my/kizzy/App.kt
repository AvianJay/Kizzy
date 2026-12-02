package com.my.kizzy

import android.app.Application
import com.my.kizzy.discord.DiscordSdkLifecycle
import com.my.kizzy.preference.Prefs
import com.google.android.material.color.DynamicColors
import com.my.kizzy.feature_crash_handler.CrashHandlerConfig
import com.my.kizzy.feature_logs.LoggerProvider
import com.my.kizzy.preference.PreferenceConfig
import com.my.kizzy.feature_rpc_base.AppUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: Application() {

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        CrashHandlerConfig.apply()
        PreferenceConfig.apply(this)
        Prefs.removeLegacyDiscordAccount()
        registerActivityLifecycleCallbacks(DiscordSdkLifecycle)
        LoggerProvider.init()
        AppUtils.init(this)
    }
}