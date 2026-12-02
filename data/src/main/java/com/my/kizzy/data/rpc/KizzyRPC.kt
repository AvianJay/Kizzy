/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * KizzyRPC.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.kizzy.data.rpc

import com.my.kizzy.domain.repository.KizzyRepository
import com.my.kizzy.preference.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

class KizzyRPC(
    private val repository: KizzyRepository,
    private val transport: RichPresenceTransport,
) {
    private var activity = CommonRpc()
    private val owner = Any()
    private val revision = AtomicLong()
    @Volatile private var running = false
    private var button1: String? = null
    private var button2: String? = null
    private var button1Url: String? = null
    private var button2Url: String? = null

    fun closeRPC() {
        revision.incrementAndGet()
        running = false
        transport.clear(owner)
    }

    fun isRpcRunning(): Boolean = running

    fun setName(value: String?) = apply { activity = activity.copy(name = value.orEmpty()) }
    fun setDetails(value: String?) = apply { activity = activity.copy(details = value) }
    fun setState(value: String?) = apply { activity = activity.copy(state = value) }
    fun setType(value: Int) = apply { activity = activity.copy(type = value) }
    fun setPartySize(current: Int?, max: Int?) = apply {
        activity = activity.copy(partyCurrentSize = current, partyMaxSize = max)
    }
    fun setLargeImage(image: RpcImage?, text: String? = null) = apply {
        activity = activity.copy(largeImage = image, largeText = text)
    }
    fun setSmallImage(image: RpcImage?, text: String? = null) = apply {
        activity = activity.copy(smallImage = image, smallText = text)
    }
    fun setStartTimestamps(value: Long?) = apply {
        activity = activity.copy(time = Timestamps(start = value, end = activity.time?.end))
    }
    fun setStopTimestamps(value: Long?) = apply {
        activity = activity.copy(time = Timestamps(start = activity.time?.start, end = value))
    }
    fun setButton1(value: String?) = apply { button1 = value }
    fun setButton2(value: String?) = apply { button2 = value }
    fun setButton1URL(value: String?) = apply { button1Url = value }
    fun setButton2URL(value: String?) = apply { button2Url = value }

    suspend fun build() = publish(activity)

    suspend fun updateRPC(commonRpc: CommonRpc, enableTimestamps: Boolean? = true) {
        if (!running) return
        publish(commonRpc.copy(time = (commonRpc.time ?: activity.time).takeIf { enableTimestamps == true }))
    }

    private suspend fun publish(rpc: CommonRpc) {
        val request = revision.incrementAndGet()
        val applicationId = Prefs[Prefs.CUSTOM_ACTIVITY_APPLICATION_ID, Constants.APPLICATION_ID]
            .toULongOrNull()?.takeIf { it > 0u } ?: Constants.APPLICATION_ID.toULong()
        val party = rpc.partyCurrentSize?.let { current ->
            rpc.partyMaxSize?.takeIf { current >= 0 && it >= current && it > 0 }?.let { current to it }
        }
        val buttons = listOfNotNull(button(button1, button1Url), button(button2, button2Url))
        val presence = RichPresence(
            applicationId = applicationId,
            name = rpc.name.presenceText(),
            details = rpc.details.presenceText(),
            state = rpc.state.presenceText(),
            type = (rpc.type ?: Prefs[Prefs.CUSTOM_ACTIVITY_TYPE, 0]).takeIf { it in Constants.ACTIVITY_TYPE.values } ?: 0,
            largeImage = rpc.largeImage?.resolveImage(repository),
            largeText = rpc.largeText.presenceText(),
            smallImage = rpc.smallImage?.resolveImage(repository),
            smallText = rpc.smallText.presenceText(),
            timestamps = rpc.time,
            party = party,
            buttons = buttons,
        )
        withContext(Dispatchers.Main.immediate) {
            if (request == revision.get()) running = transport.publish(owner, presence)
        }
    }

    private fun button(label: String?, url: String?): PresenceButton? {
        if (label.isNullOrBlank() || url.isNullOrBlank()) return null
        return if (url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)) {
            PresenceButton(label.take(32), url)
        } else null
    }

    private fun String?.presenceText() = this?.takeIf { it.isNotBlank() }?.take(128)
}
