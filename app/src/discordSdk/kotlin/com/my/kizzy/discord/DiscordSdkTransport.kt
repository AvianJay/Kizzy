package com.my.kizzy.discord

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.annotation.Keep
import com.discord.socialsdk.DiscordSocialSdkInit
import com.my.kizzy.data.rpc.RichPresence
import com.my.kizzy.data.rpc.RichPresenceTransport
import com.my.kizzy.resources.R
import java.lang.ref.WeakReference

/** The SDK client and its callback pump are confined to the Android main thread. */
internal object DiscordSdkTransport : RichPresenceTransport {
    private const val TAG = "DiscordSocialSdk"
    private val handler = Handler(Looper.getMainLooper())
    private var currentOwner: Any? = null
    private var engineActivity: WeakReference<Activity>? = null
    private var applicationContext: Context? = null
    private var lastFailureAt: Long? = null
    private var pumpUntil = 0L
    private var nativeLoaded = false
    val isBundled: Boolean = true

    private val pump = object : Runnable {
        override fun run() {
            nativeRunCallbacks()
            if (currentOwner != null || SystemClock.uptimeMillis() < pumpUntil) {
                handler.postDelayed(this, 100)
            }
        }
    }

    fun initialize(activity: Activity) {
        applicationContext = activity.applicationContext
        if (engineActivity?.get() === activity) return
        try {
            if (!nativeLoaded) {
                System.loadLibrary("discord_partner_sdk")
                System.loadLibrary("kizzy_discord")
                nativeLoaded = true
            }
            DiscordSocialSdkInit.setEngineActivity(activity)
            engineActivity = WeakReference(activity)
        } catch (error: LinkageError) {
            Log.e(TAG, "Could not initialize the Discord Social SDK", error)
        }
    }

    override fun publish(owner: Any, presence: RichPresence): Boolean {
        if (!nativeLoaded || engineActivity == null) {
            Log.w(TAG, "Discord Social SDK has not initialized")
            reportFailure()
            return false
        }
        currentOwner = owner
        val text = with(presence) {
            listOf(name, details, state, largeImage, largeText, smallImage, smallText) +
                buttons.flatMap { listOf(it.label, it.url) }
        }.map { it?.encodeToByteArray() }.toTypedArray()
        nativePublish(
            presence.applicationId.toLong(), presence.type, text,
            presence.timestamps?.start.toUnixSeconds(), presence.timestamps?.end.toUnixSeconds(),
            presence.party?.first ?: 0, presence.party?.second ?: 0,
        )
        schedulePump()
        return true
    }

    override fun clear(owner: Any) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            handler.post { clear(owner) }
            return
        }
        if (currentOwner !== owner) return
        currentOwner = null
        nativeClear()
        pumpUntil = SystemClock.uptimeMillis() + 2_000
        schedulePump()
    }

    private fun schedulePump() {
        handler.removeCallbacks(pump)
        handler.post(pump)
    }

    @Keep
    private fun onPublishFailed() {
        Log.w(TAG, "Discord did not accept the Rich Presence update")
        reportFailure()
    }

    private fun reportFailure() {
        val now = SystemClock.uptimeMillis()
        if (lastFailureAt?.let { now - it < 30_000 } == true) return
        lastFailureAt = now
        applicationContext?.let { context ->
            Toast.makeText(context, R.string.discord_presence_failed, Toast.LENGTH_LONG).show()
        }
    }

    private fun Long?.toUnixSeconds(): Long = this?.takeIf { it > 0 }?.div(1_000) ?: 0

    private external fun nativePublish(
        applicationId: Long, type: Int, text: Array<ByteArray?>,
        start: Long, end: Long, partyCurrent: Int, partyMax: Int,
    )
    private external fun nativeClear()
    private external fun nativeRunCallbacks()
}
