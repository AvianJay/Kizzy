package com.my.kizzy.data.utils

import java.net.URI
import java.net.URLEncoder

private const val DISCORD_ATTACHMENT_REFRESH = "https://dccdngen.avianjay.sbs/"
private val discordCdnHosts = setOf("cdn.discordapp.com", "media.discordapp.net")

/** Resolve gateway attachment paths, external URLs and registered application asset keys. */
fun String.toPresenceImage(): String? {
    val value = trim().removePrefix("mp:").trimStart('/')
    val imageUrl = when {
        value.startsWith("https://", ignoreCase = true) ||
            value.startsWith("http://", ignoreCase = true) -> value
        value.startsWith("attachments/") || value.startsWith("ephemeral-attachments/") ->
            "https://cdn.discordapp.com/$value"
        value.matches(Regex("[a-zA-Z0-9_]{1,64}")) -> return value
        else -> return null
    }

    // The refresh service reads and decodes the entire outer path, not its query.
    // Only ordinary attachments need refreshing: leave avatars, application assets,
    // ephemeral attachments, other CDNs and already-wrapped URLs unchanged.
    val uri = runCatching { URI(imageUrl) }.getOrNull() ?: return imageUrl
    if (uri.host?.lowercase() !in discordCdnHosts ||
        uri.rawUserInfo != null || uri.port != -1 ||
        uri.rawPath?.startsWith("/attachments/") != true
    ) return imageUrl

    val encoded = URLEncoder.encode(imageUrl, "UTF-8").replace("+", "%20")
    return DISCORD_ATTACHMENT_REFRESH + encoded
}
