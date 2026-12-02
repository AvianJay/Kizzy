package com.my.kizzy.data.rpc

/** Process-wide transport; a stopped service must not clear a newer service's activity. */
interface RichPresenceTransport {
    fun publish(owner: Any, presence: RichPresence): Boolean
    fun clear(owner: Any)
}

data class RichPresence(
    val applicationId: ULong,
    val name: String?,
    val details: String?,
    val state: String?,
    val type: Int,
    val largeImage: String?,
    val largeText: String?,
    val smallImage: String?,
    val smallText: String?,
    val timestamps: Timestamps?,
    val party: Pair<Int, Int>?,
    val buttons: List<PresenceButton>,
)

data class PresenceButton(val label: String, val url: String)
