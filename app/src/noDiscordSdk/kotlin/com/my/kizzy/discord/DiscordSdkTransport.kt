package com.my.kizzy.discord

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.widget.Toast
import com.my.kizzy.data.rpc.RichPresence
import com.my.kizzy.data.rpc.RichPresenceTransport
import com.my.kizzy.resources.R

internal object DiscordSdkTransport : RichPresenceTransport {
    val isBundled: Boolean = false
    private var context: Context? = null
    private var lastNotice: Long? = null

    fun initialize(activity: Activity) {
        context = activity.applicationContext
    }

    override fun publish(owner: Any, presence: RichPresence): Boolean {
        val now = SystemClock.uptimeMillis()
        if (lastNotice?.let { now - it < 30_000 } != true) {
            context?.let { Toast.makeText(it, R.string.discord_presence_sdk_missing, Toast.LENGTH_LONG).show() }
            lastNotice = now
        }
        return false
    }

    override fun clear(owner: Any) = Unit
}
