package com.my.kizzy.discord

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.my.kizzy.data.rpc.RichPresenceTransport
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DiscordSdkModule {
    @Provides
    fun presenceTransport(): RichPresenceTransport = DiscordSdkTransport
}

// Covers the main UI as well as the activities used by shortcuts and the Quick Settings tile.
internal object DiscordSdkLifecycle : Application.ActivityLifecycleCallbacks {
    override fun onActivityCreated(activity: Activity, state: Bundle?) = DiscordSdkTransport.initialize(activity)
    override fun onActivityResumed(activity: Activity) = DiscordSdkTransport.initialize(activity)
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
